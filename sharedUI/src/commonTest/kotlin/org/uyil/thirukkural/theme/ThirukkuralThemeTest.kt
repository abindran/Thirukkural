package org.uyil.thirukkural.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.uyil.thirukkural.colors.ColorRole
import org.uyil.thirukkural.colors.ColorTheme
import org.uyil.thirukkural.colors.getColor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThirukkuralThemeTest {
    @Test
    fun readsHexColors() {
        assertEquals(Color(red = 0x87, green = 0x4d, blue = 0x00), "#874d00".toComposeColor())
    }

    @Test
    fun usesTheSharedColors() {
        ColorTheme.entries.forEach { theme ->
            listOf(false, true).forEach { isDark ->
                val scheme = createColorScheme(theme, isDark)

                assertEquals(getColor(ColorRole.Primary, isDark, theme).toComposeColor(), scheme.primary)
                assertEquals(getColor(ColorRole.OnPrimary, isDark, theme).toComposeColor(), scheme.onPrimary)
                assertEquals(getColor(ColorRole.Background, isDark, theme).toComposeColor(), scheme.background)
                assertEquals(getColor(ColorRole.Text, isDark, theme).toComposeColor(), scheme.onBackground)
            }
        }
    }

    @Test
    fun darkSchemeIsDark() {
        assertTrue(createColorScheme(ColorTheme.Gold, isDark = true).background.luminance() < createColorScheme(ColorTheme.Gold, isDark = false).background.luminance())
    }

    @Test
    fun statusColorsFollowTheMode() {
        listOf(false, true).forEach { isDark ->
            val expected = getColor(ColorRole.Success, isDark).toComposeColor()

            assertEquals(expected, createColorScheme(ColorTheme.Gold, isDark).getStatusColor(ColorRole.Success))
        }
    }
}
