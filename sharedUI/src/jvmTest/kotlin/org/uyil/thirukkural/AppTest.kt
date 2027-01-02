package org.uyil.thirukkural

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import org.uyil.thirukkural.colors.ColorRole
import org.uyil.thirukkural.colors.getColor
import org.uyil.thirukkural.i18n.getDictionary
import org.uyil.thirukkural.theme.ThirukkuralTheme
import org.uyil.thirukkural.theme.toComposeColor
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AppTest {
    private val button = getDictionary().greetingButton
    private val greeting = getDictionary().greetingFromCompose(Greeting().greet())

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
