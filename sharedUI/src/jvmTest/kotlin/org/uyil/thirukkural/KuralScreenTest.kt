package org.uyil.thirukkural

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.asAwtTransferable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import org.uyil.thirukkural.colors.ColorRole
import org.uyil.thirukkural.colors.getColor
import org.uyil.thirukkural.i18n.getDictionary
import org.uyil.thirukkural.kurals.Meaning
import org.uyil.thirukkural.kurals.getFirstKural
import org.uyil.thirukkural.kurals.getMeaning
import org.uyil.thirukkural.kurals.getTransliteration
import org.uyil.thirukkural.layout.Space
import org.uyil.thirukkural.theme.ThirukkuralTheme
import org.uyil.thirukkural.theme.couplet
import org.uyil.thirukkural.theme.dp
import org.uyil.thirukkural.theme.toComposeColor
import org.uyil.thirukkural.typography.TextRole
import org.uyil.thirukkural.viewmodels.KuralState
import thirukkural.sharedui.generated.resources.Res
import thirukkural.sharedui.generated.resources.tiro_tamil_regular
import java.awt.datatransfer.DataFlavor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalComposeUiApi::class, ExperimentalTestApi::class)
class KuralScreenTest {
    private val kural = getFirstKural()
    private val couplet = "${kural.firstLine}\n${kural.secondLine}"
    private val letters = kural.getTransliteration()
    private val explanation = kural.getMeaning(Meaning.Karunanidhi)

    @Test
    fun marksTheLanguageOfTamil() = runComposeUiTest {
        setContent { ThirukkuralTheme { Screen() } }

        mapOf("${kural.part} › ${kural.section}" to "ta", kural.chapter to "ta", getDictionary().kuralNumber(1) to "ta", getDictionary().kuralNumberInChapter(1) to "ta", "உரை" to "ta", couplet to "ta", letters to "ta-Latn", explanation to "ta").forEach { (text, language) ->
            val languages = onNodeWithText(text).fetchSemanticsNode().config[SemanticsProperties.Text].flatMap { it.spanStyles }.map { it.item.localeList }

            assertEquals(listOf<LocaleList?>(LocaleList(language)), languages)
        }
    }

    @Test
    fun drawsTheCoupletInTiroTamil() = runComposeUiTest {
        setContent {
            Column {
                ThirukkuralTheme { Couplet(kural, MaterialTheme.typography.couplet) }
                Text(couplet, fontFamily = FontFamily(Font(Res.font.tiro_tamil_regular)), fontSize = TextRole.Couplet.fontSize.sp)
            }
        }

        val (width, sampleWidth) = onAllNodesWithText(couplet).fetchSemanticsNodes().map { it.size.width }

        assertEquals(sampleWidth, width)
    }

    @Test
    fun enlargesTheCoupletWhenWide() = runComposeUiTest {
        var width by mutableStateOf(839.dp)
        setContent { ThirukkuralTheme { Screen(modifier = Modifier.requiredWidth(width)) } }

        assertEquals(TextRole.Couplet.fontSize.sp, readLayout(couplet).layoutInput.style.fontSize)
        width = 840.dp
        assertEquals(TextRole.CoupletLarge.fontSize.sp, readLayout(couplet).layoutInput.style.fontSize)
    }

    @Test
    fun keepsTheCoupletOffEdges() = runComposeUiTest {
        setContent { ThirukkuralTheme { Screen(modifier = Modifier.width(200.dp)) } }

        val line = onNodeWithText(couplet).getUnclippedBoundsInRoot()

        assertTrue(line.left >= Space.Lg.dp && line.right <= 200.dp - Space.Lg.dp, "$line is too close to an edge")
    }

    @Test
    fun keepsTheCoupletOnTwoLines() = runComposeUiTest {
        var width by mutableStateOf(200.dp)
        var fontScale by mutableFloatStateOf(1f)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = fontScale)) {
                ThirukkuralTheme { Screen(modifier = Modifier.requiredWidth(width)) }
            }
        }

        listOf(200.dp, 320.dp, 840.dp, 1000.dp).forEach { newWidth ->
            listOf(1f, 2f).forEach { newFontScale ->
                width = newWidth
                fontScale = newFontScale

                listOf(couplet, letters).forEach { text ->
                    val layout = readLayout(text)

                    assertEquals(text.lines(), List(layout.lineCount) { text.substring(layout.getLineStart(it), layout.getLineEnd(it, visibleEnd = true)) })
                    assertFalse(layout.hasVisualOverflow, "$text is cut off at $width with text size $fontScale")
                }
            }
        }
    }

    @Test
    fun scrollsInAShortWindow() = runComposeUiTest {
        setContent { ThirukkuralTheme { Screen(modifier = Modifier.height(200.dp)) } }

        onNodeWithText(explanation).assertIsNotDisplayed()
        onNodeWithText(explanation).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun keepsTheTopActionsInPlace() = runComposeUiTest {
        setContent { ThirukkuralTheme { Screen(modifier = Modifier.height(300.dp)) } }

        val top = onNodeWithText("Top").assertIsDisplayed().getUnclippedBoundsInRoot()

        onNodeWithText(explanation).performScrollTo().assertIsDisplayed()
        onNodeWithText(kural.chapter).assertIsNotDisplayed()
        assertEquals(top, onNodeWithText("Top").assertIsDisplayed().getUnclippedBoundsInRoot())
    }

    @Test
    fun namesTheGroups() = runComposeUiTest {
        setContent { ThirukkuralTheme { Screen() } }

        val (chapter, title) = onAllNodes(isHeading()).fetchSemanticsNodes().map { node -> node.config[SemanticsProperties.Text].single().text }
        val (numberBottom, coupletTop, lettersTop, coupletBottom) = listOf(onNodeWithText(getDictionary().kuralNumber(1)).getUnclippedBoundsInRoot().bottom, onNodeWithText(couplet).getUnclippedBoundsInRoot().top, onNodeWithText(letters).getUnclippedBoundsInRoot().top, onNodeWithText(couplet).getUnclippedBoundsInRoot().bottom)

        assertEquals(listOf(kural.chapter, "உரை"), listOf(chapter, title))
        assertTrue(coupletTop - numberBottom > lettersTop - coupletBottom, "The couplet is not apart from its chapter")
    }

    @Test
    fun copiesBothLinesOfACouplet() = runComposeUiTest {
        val clipboard = FakeClipboard()
        setContent { CompositionLocalProvider(LocalClipboard provides clipboard) { ThirukkuralTheme { Screen() } } }

        onNodeWithText(couplet).performMouseInput {
            moveTo(topLeft)
            press()
            moveTo(bottomRight)
            release()
        }
        onNodeWithText(couplet).performKeyInput { withKeyDown(if ("Mac" in System.getProperty("os.name")) Key.MetaLeft else Key.CtrlLeft) { pressKey(Key.C) } }
        waitForIdle()
        assertEquals(couplet, clipboard.entry?.asAwtTransferable?.getTransferData(DataFlavor.stringFlavor))
    }

    @Test
    fun usesTheColorsOfTheDevice() = runComposeUiTest {
        var isDark = false
        setContent {
            isDark = isSystemInDarkTheme()
            ThirukkuralTheme { Screen() }
        }

        assertColors(isDark)
    }

    @Test
    fun usesTheLightColors() = runComposeUiTest {
        setContent { ThirukkuralTheme(isDark = false) { Screen() } }

        assertColors(isDark = false)
    }

    @Test
    fun usesTheDarkColors() = runComposeUiTest {
        setContent { ThirukkuralTheme(isDark = true) { Screen() } }

        assertColors(isDark = true)
    }

    @Composable
    private fun Screen(modifier: Modifier = Modifier) {
        KuralScreen(state = KuralState(kural, Meaning.Karunanidhi), onMeaningChange = {}, topBar = { Text("Top") }, bottomBar = { Text("Bottom") }, modifier = modifier)
    }

    private fun ComposeUiTest.readLayout(text: String): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()

        assertEquals(true, onNodeWithText(text).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts))

        return layouts.single()
    }

    private fun ComposeUiTest.assertColors(isDark: Boolean) {
        val screen = onRoot().captureToImage().toPixelMap()

        assertEquals(expected = getColor(ColorRole.Background, isDark).toComposeColor(), actual = screen[0, 0])
        assertTrue(screen.hasColor(getColor(ColorRole.Text, isDark).toComposeColor()), "No text has the text color")
        assertTrue(screen.hasColor(getColor(ColorRole.PrimaryBackground, isDark).toComposeColor()), "The chosen meaning is not marked")
    }

    private fun PixelMap.hasColor(color: Color): Boolean = (0 until height).any { y -> (0 until width).any { x -> this[x, y] == color } }
}
