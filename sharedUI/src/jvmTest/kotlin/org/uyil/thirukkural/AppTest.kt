package org.uyil.thirukkural

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import org.uyil.thirukkural.colors.ColorRole
import org.uyil.thirukkural.colors.getColor
import org.uyil.thirukkural.i18n.getDictionary
import org.uyil.thirukkural.kurals.getFirstKural
import org.uyil.thirukkural.theme.ThirukkuralTheme
import org.uyil.thirukkural.theme.toComposeColor
import org.uyil.thirukkural.typography.TextRole
import thirukkural.sharedui.generated.resources.Res
import thirukkural.sharedui.generated.resources.tiro_tamil_regular
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AppTest {
    private val kural = getFirstKural()
    private val button = getDictionary().greetingButton
    private val greeting = getDictionary().greetingFromCompose(Greeting().greet())

    @Test
    fun showsTheFirstCouplet() = runComposeUiTest {
        setContent { App() }

        onNodeWithText(kural.chapter).assertIsDisplayed()
        onNodeWithText(kural.firstLine).assertIsDisplayed()
        onNodeWithText(kural.secondLine).assertIsDisplayed()
    }

    @Test
    fun marksTheCoupletAsTamil() = runComposeUiTest {
        setContent { App() }

        listOf(kural.chapter, kural.firstLine, kural.secondLine).forEach { text ->
            val languages = onNodeWithText(text).fetchSemanticsNode().config[SemanticsProperties.Text].flatMap { it.spanStyles }.map { it.item.localeList }

            assertEquals(listOf<LocaleList?>(LocaleList("ta")), languages)
        }
    }

    @Test
    fun drawsTheCoupletInTiroTamil() = runComposeUiTest {
        setContent {
            Column {
                ThirukkuralTheme { Couplet(kural) }
                Text(kural.firstLine, fontFamily = FontFamily(Font(Res.font.tiro_tamil_regular)), fontSize = TextRole.Couplet.fontSize.sp)
            }
        }

        val (couplet, sample) = onAllNodesWithText(kural.firstLine).fetchSemanticsNodes().map { it.size.width }

        assertEquals(sample, couplet)
    }

    @Test
    fun hidesTheGreetingAtFirst() = runComposeUiTest {
        setContent { App() }

        onNodeWithText(button).assertIsDisplayed()
        onNodeWithText(greeting).assertDoesNotExist()
    }

    @Test
    fun showsTheGreetingAfterAClick() = runComposeUiTest {
        setContent { App() }

        onNodeWithText(button).performClick()
        onNodeWithText(greeting).assertIsDisplayed()
    }

    @Test
    fun hidesItAfterASecondClick() = runComposeUiTest {
        setContent { App() }

        onNodeWithText(button).performClick()
        onNodeWithText(greeting).assertIsDisplayed()
        onNodeWithText(button).performClick()
        onNodeWithText(greeting).assertDoesNotExist()
    }

    @Test
    fun usesTheColorsOfTheDevice() = runComposeUiTest {
        var isDark = false
        setContent {
            isDark = isSystemInDarkTheme()
            App()
        }

        assertColors(isDark)
    }

    @Test
    fun usesTheLightColors() = runComposeUiTest {
        setContent { ThirukkuralTheme(isDark = false) { GreetingScreen() } }

        assertColors(isDark = false)
    }

    @Test
    fun usesTheDarkColors() = runComposeUiTest {
        setContent { ThirukkuralTheme(isDark = true) { GreetingScreen() } }

        assertColors(isDark = true)
    }

    private fun ComposeUiTest.assertColors(isDark: Boolean) {
        val screen = onRoot().captureToImage().toPixelMap()
        val buttonPixels = onNodeWithText(button).captureToImage().toPixelMap()

        assertEquals(expected = getColor(ColorRole.Background, isDark).toComposeColor(), actual = screen[0, 0])
        assertEquals(expected = getColor(ColorRole.Primary, isDark).toComposeColor(), actual = buttonPixels[buttonPixels.width / 2, 2])
    }
}
