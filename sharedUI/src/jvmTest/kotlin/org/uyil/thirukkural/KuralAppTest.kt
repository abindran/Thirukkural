package org.uyil.thirukkural

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.uyil.thirukkural.i18n.getDictionary
import org.uyil.thirukkural.kurals.Kural
import org.uyil.thirukkural.kurals.Meaning
import org.uyil.thirukkural.kurals.getFirstKural
import org.uyil.thirukkural.kurals.getKural
import org.uyil.thirukkural.kurals.getKuralOfTheDay
import org.uyil.thirukkural.kurals.getMeaning
import org.uyil.thirukkural.kurals.getTransliteration
import org.uyil.thirukkural.reading.Bookmark
import org.uyil.thirukkural.reading.Storage
import org.uyil.thirukkural.viewmodels.KuralViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

private const val TODAY = 20_820

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTestApi::class)
class KuralAppTest {
    private val dictionary = getDictionary()

    @BeforeTest
    fun setMainThread() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun resetMainThread() {
        Dispatchers.resetMain()
    }

    @Test
    fun kural1ShowsBothNumbers() = runComposeUiTest {
        openApp(storageAt(11))

        onNodeWithText("குறள் 11 / 1330").assertIsDisplayed()
        onNodeWithText("அதிகாரத்தில் 1 / 10").performScrollTo().assertIsDisplayed()
        assertShows(find(11))
    }

    @Test
    fun kural2WorksWithoutInternet() = runComposeUiTest {
        var number by mutableIntStateOf(1)
        setContent { key(number) { App(KuralViewModel(storageAt(number))) } }

        listOf(1, 665, 1330).forEach { newNumber ->
            number = newNumber
            assertShows(find(newNumber))
            onNodeWithText(find(newNumber).getTransliteration()).assertIsDisplayed()
            Meaning.entries.forEach { meaning ->
                choose(meaning)
                assertExplains(find(newNumber), meaning)
            }
        }
    }

    @Test
    fun kural3ShowsOneMeaningAtATime() = runComposeUiTest {
        openApp()

        Meaning.entries.forEach { chosen ->
            choose(chosen)
            assertExplains(getFirstKural(), chosen)
            (Meaning.entries - chosen).forEach { other ->
                onNodeWithText(getFirstKural().getMeaning(other)).assertDoesNotExist()
                onNode(isSwitchFor(other)).assertIsNotSelected()
            }
        }
    }

    @Test
    fun kural4NamesTheAuthors() = runComposeUiTest {
        openApp()

        onNodeWithText("W. H. Drew and John Lazarus").performScrollTo().assertIsDisplayed()
        choose(Meaning.Karunanidhi)
        onNode(hasOnlyText("Mu. Karunanidhi")).performScrollTo().assertIsDisplayed()
        choose(Meaning.Pappaiah)
        onNode(hasOnlyText("Solomon Pappaiah")).performScrollTo().assertIsDisplayed()
        choose(Meaning.Varadarajan)
        onNode(hasOnlyText("Mu. Varadarajan")).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun kural5GoesToTheNextCouplet() = runComposeUiTest {
        openApp(storageAt(9))

        click(dictionary.kuralNext)
        assertShows(find(10))
        click(dictionary.kuralNext)
        assertShows(find(11))
        onNodeWithText(find(11).chapter).assertIsDisplayed()
    }

    @Test
    fun kural6GoesToThePreviousOne() = runComposeUiTest {
        openApp(storageAt(11))

        click(dictionary.kuralPrevious)
        assertShows(find(10))
        onNodeWithText(find(10).chapter).assertIsDisplayed()
    }

    @Test
    fun kural7HasNothingBeforeTheFirst() = runComposeUiTest {
        openApp()

        onNodeWithText(dictionary.kuralNext).assertIsDisplayed()
        onNodeWithText(dictionary.kuralPrevious).assertDoesNotExist()
    }

    @Test
    fun kural8HasNothingAfterTheLast() = runComposeUiTest {
        openApp(storageAt(1330))

        onNodeWithText(dictionary.kuralPrevious).assertIsDisplayed()
        onNodeWithText(dictionary.kuralNext).assertDoesNotExist()
    }

    @Test
    fun kural9StartsAtTheFirstCouplet() = runComposeUiTest {
        openApp()

        assertShows(getFirstKural())
    }

    @Test
    fun kural10OpensWhereTheyStopped() = runComposeUiTest {
        reopenAfter(FakeStorage()) { click(dictionary.kuralNext) }

        assertShows(find(2))
    }

    @Test
    fun kural11ReadsWithoutStorage() = runComposeUiTest {
        openApp(BrokenStorage)

        assertShows(getFirstKural())
        click(dictionary.kuralNext)
        assertShows(find(2))
        click(dictionary.kuralOfTheDayButton)
        click(dictionary.kuralOfTheDayBack)
        assertShows(find(2))
    }

    @Test
    fun kural12OffersACoupletOfTheDay() = runComposeUiTest {
        openApp()

        click(dictionary.kuralOfTheDayButton)
        onNodeWithText("இன்றைய குறள், ஜனவரி 2").assertIsDisplayed()
        assertShows(getKuralOfTheDay(TODAY))
        onNodeWithText(dictionary.kuralNext).assertDoesNotExist()
        onNodeWithText(dictionary.kuralPrevious).assertDoesNotExist()
    }

    @Test
    fun kural13OffersANewOneEachDay() = runComposeUiTest {
        var today = TODAY
        setContent { App(KuralViewModel(FakeStorage()) { today }) }

        click(dictionary.kuralOfTheDayButton)
        assertShows(getKuralOfTheDay(TODAY))
        click(dictionary.kuralOfTheDayBack)
        today++
        click(dictionary.kuralOfTheDayButton)
        assertNotEquals(getKuralOfTheDay(TODAY), getKuralOfTheDay(today))
        assertShows(getKuralOfTheDay(today))
    }

    @Test
    fun kural15ReturnsToTheReading() = runComposeUiTest {
        openApp(storageAt(7))

        click(dictionary.kuralOfTheDayButton)
        click(dictionary.kuralOfTheDayBack)
        assertShows(find(7))
        onNodeWithText(dictionary.kuralOfTheDayButton).assertIsDisplayed()
    }

    @Test
    fun kural15ReturnsWithBack() = runComposeUiTest {
        val viewModel = KuralViewModel(storageAt(7))
        val back = DirectNavigationEventInput()
        val owner = object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher = NavigationEventDispatcher().apply { addInput(back) }
        }
        setContent { CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) { App(viewModel) } }

        click(dictionary.kuralOfTheDayButton)
        runOnIdle { back.backCompleted() }
        assertShows(find(7))
    }

    @Test
    fun updatesTheDayOnReturn() = runComposeUiTest {
        var today = TODAY
        val viewModel = KuralViewModel(FakeStorage()) { today }
        val owner = TestLifecycleOwner()
        setContent { CompositionLocalProvider(LocalLifecycleOwner provides owner) { App(viewModel) } }

        click(dictionary.kuralOfTheDayButton)
        today++
        runOnIdle { owner.lifecycle.currentState = Lifecycle.State.STARTED }
        runOnIdle { owner.lifecycle.currentState = Lifecycle.State.RESUMED }
        assertShows(getKuralOfTheDay(today))
    }

    @Test
    fun kural16StaysAtTheCouplet() = runComposeUiTest {
        openApp(storageAt(7))

        choose(Meaning.Karunanidhi)
        assertExplains(find(7), Meaning.Karunanidhi)
        assertShows(find(7))
    }

    @Test
    fun kural17KeepsTheChosenMeaning() = runComposeUiTest {
        reopenAfter(FakeStorage()) {
            choose(Meaning.Karunanidhi)
            click(dictionary.kuralNext)
            assertExplains(find(2), Meaning.Karunanidhi)
        }

        assertExplains(find(2), Meaning.Karunanidhi)
    }

    @Test
    fun kural18StartsWithEnglish() = runComposeUiTest {
        openApp(BrokenStorage)

        assertExplains(getFirstKural(), Meaning.DrewAndLazarus)
    }

    @Test
    fun kural19KeepsTheOrder() = runComposeUiTest {
        openApp(storageAt(1000))

        val names = onAllNodes(isSelectable()).fetchSemanticsNodes().sortedWith(compareBy({ it.boundsInRoot.top }, { it.boundsInRoot.left })).map { it.config[SemanticsProperties.Text].joinToString("") }

        assertEquals(listOf("English", "Mu. Karunanidhi", "Solomon Pappaiah", "Mu. Varadarajan"), names)
    }

    @Test
    fun kural20ShowsEnglishLetters() = runComposeUiTest {
        openApp()

        val tamil = onNodeWithText("${getFirstKural().firstLine}\n${getFirstKural().secondLine}").getUnclippedBoundsInRoot()
        val letters = onNodeWithText("Agara mudhala ezhuththellaam aadhi\nBagavan mudhatre ulagu").assertIsDisplayed().getUnclippedBoundsInRoot()

        assertTrue(letters.top >= tamil.bottom)
        click("Next")
        onNodeWithText(find(2).getTransliteration()).assertIsDisplayed()
    }

    @Test
    fun kural21ShowsTheSpokenSpelling() = runComposeUiTest {
        openApp(storageAt(391))

        onNodeWithText("Karka kasadarak karpavai katrabin\nNirka adharkuth thaga").assertIsDisplayed()
    }

    @Test
    fun kural22ShowsWhereItBelongs() = runComposeUiTest {
        openApp()

        val group = onNodeWithText("அறத்துப்பால் › பாயிரவியல்").assertIsDisplayed().getUnclippedBoundsInRoot()
        val chapter = onNodeWithText("கடவுள் வாழ்த்து").assertIsDisplayed().getUnclippedBoundsInRoot()

        assertTrue(chapter.top >= group.bottom)
    }

    @Test
    fun kural23FollowsTheCouplet() = runComposeUiTest {
        openApp(storageAt(380))

        assertBelongs("அறத்துப்பால் › ஊழியல்", "ஊழ்", "குறள் 380 / 1330", "அதிகாரத்தில் 10 / 10")
        click(dictionary.kuralNext)
        assertBelongs("பொருட்பால் › அரசியல்", "இறைமாட்சி", "குறள் 381 / 1330", "அதிகாரத்தில் 1 / 10")
        click(dictionary.kuralOfTheDayButton)
        getKuralOfTheDay(TODAY).let { assertBelongs("${it.part} › ${it.section}", it.chapter, dictionary.kuralNumber(it.number), dictionary.kuralNumberInChapter(it.numberInChapter)) }
    }

    private fun find(number: Int): Kural = checkNotNull(getKural(number))

    private fun storageAt(number: Int): Storage = FakeStorage().also { Bookmark(it).kural = find(number) }

    private fun ComposeUiTest.openApp(storage: Storage = FakeStorage()) {
        val viewModel = KuralViewModel(storage) { TODAY }
        setContent { App(viewModel) }
    }

    private fun ComposeUiTest.reopenAfter(storage: Storage, read: () -> Unit) {
        var start by mutableIntStateOf(1)
        setContent { key(start) { App(remember { KuralViewModel(storage) }) } }
        read()
        start++
        waitForIdle()
    }

    private fun ComposeUiTest.click(label: String) {
        onNodeWithText(label).performClick()
    }

    private fun isSwitchFor(meaning: Meaning) = isSelectable() and hasText(dictionary.meaningName(meaning))

    private fun hasOnlyText(text: String) = hasText(text) and !isSelectable()

    private fun ComposeUiTest.choose(meaning: Meaning) {
        onNode(isSwitchFor(meaning)).performScrollTo().performClick().assertIsSelected()
    }

    private fun ComposeUiTest.assertShows(kural: Kural) {
        onNodeWithText("${kural.firstLine}\n${kural.secondLine}").performScrollTo().assertIsDisplayed()
    }

    private fun ComposeUiTest.assertBelongs(vararg texts: String) {
        texts.forEach { onNodeWithText(it).performScrollTo().assertIsDisplayed() }
    }

    private fun ComposeUiTest.assertExplains(kural: Kural, meaning: Meaning) {
        onNodeWithText(kural.getMeaning(meaning)).performScrollTo().assertIsDisplayed()
        onNode(isSwitchFor(meaning)).assertIsSelected()
    }
}
