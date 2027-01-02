package org.uyil.thirukkural

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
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
import org.uyil.thirukkural.kurals.getFirstKural
import org.uyil.thirukkural.layout.Space
import org.uyil.thirukkural.theme.ThirukkuralTheme
import org.uyil.thirukkural.theme.couplet
import org.uyil.thirukkural.theme.dp
import org.uyil.thirukkural.theme.toComposeColor
import org.uyil.thirukkural.typography.TextRole
import thirukkural.sharedui.generated.resources.Res
import thirukkural.sharedui.generated.resources.tiro_tamil_regular
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AppTest {
    private val kural = getFirstKural()
    private val couplet = "${kural.firstLine}\n${kural.secondLine}"
    private val button = getDictionary().greetingButton
    private val greeting = getDictionary().greetingFromCompose(Greeting().greet())

    @Test
    fun showsTheFirstCouplet() = runComposeUiTest {
        setContent { App() }

        onNodeWithText(kural.chapter).assertIsDisplayed()
        onNodeWithText(couplet).assertIsDisplayed()
    }

    @Test
    fun marksTheCoupletAsTamil() = runComposeUiTest {
        setContent { App() }

        listOf(kural.chapter, couplet).forEach { text ->
            val languages = onNodeWithText(text).fetchSemanticsNode().config[SemanticsProperties.Text].flatMap { it.spanStyles }.map { it.item.localeList }

            assertEquals(listOf<LocaleList?>(LocaleList("ta")), languages)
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
        setContent { ThirukkuralTheme { GreetingScreen(modifier = Modifier.requiredWidth(width)) } }

        assertEquals(TextRole.Couplet.fontSize.sp, readCoupletLayout().layoutInput.style.fontSize)
        width = 840.dp
        assertEquals(TextRole.CoupletLarge.fontSize.sp, readCoupletLayout().layoutInput.style.fontSize)
    }

    @Test
    fun keepsTheCoupletOffEdges() = runComposeUiTest {
        setContent { ThirukkuralTheme { GreetingScreen(modifier = Modifier.width(200.dp)) } }

        val line = onNodeWithText(couplet).getUnclippedBoundsInRoot()

        assertTrue(line.left >= Space.Lg.dp && line.right <= 200.dp - Space.Lg.dp, "$line is too close to an edge")
    }

    @Test
    fun keepsTheCoupletOnTwoLines() = runComposeUiTest {
        var width by mutableStateOf(200.dp)
        var fontScale by mutableFloatStateOf(1f)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = fontScale)) {
                ThirukkuralTheme { GreetingScreen(modifier = Modifier.requiredWidth(width)) }
            }
        }

        listOf(200.dp, 320.dp, 840.dp, 1000.dp).forEach { newWidth ->
            listOf(1f, 2f).forEach { newFontScale ->
                width = newWidth
                fontScale = newFontScale
                val layout = readCoupletLayout()

                assertEquals(listOf(kural.firstLine, kural.secondLine), List(layout.lineCount) { couplet.substring(layout.getLineStart(it), layout.getLineEnd(it, visibleEnd = true)) })
                assertFalse(layout.hasVisualOverflow, "The couplet is cut off at $width with text size $fontScale")
            }
        }
    }

    @Test
    fun scrollsInAShortWindow() = runComposeUiTest {
        setContent { ThirukkuralTheme { GreetingScreen(modifier = Modifier.height(100.dp)) } }

        onNodeWithText(button).assertIsNotDisplayed()
        onNodeWithText(button).performScrollTo().assertIsDisplayed()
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
        onNodeWithText(greeting).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun hidesItAfterASecondClick() = runComposeUiTest {
        setContent { App() }

        onNodeWithText(button).performClick()
        onNodeWithText(greeting).performScrollTo().assertIsDisplayed()
        onNodeWithText(button).performScrollTo().performClick()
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

    private fun ComposeUiTest.readCoupletLayout(): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()

        assertEquals(true, onNodeWithText(couplet).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts))

        return layouts.single()
    }

    private fun ComposeUiTest.assertColors(isDark: Boolean) {
        val screen = onRoot().captureToImage().toPixelMap()
        val buttonPixels = onNodeWithText(button).captureToImage().toPixelMap()

        assertEquals(expected = getColor(ColorRole.Background, isDark).toComposeColor(), actual = screen[0, 0])
        assertEquals(expected = getColor(ColorRole.Primary, isDark).toComposeColor(), actual = buttonPixels[buttonPixels.width / 2, 2])
    }
}
