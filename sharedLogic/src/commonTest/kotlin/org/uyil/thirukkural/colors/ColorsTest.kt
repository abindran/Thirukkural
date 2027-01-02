package org.uyil.thirukkural.colors

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val LABEL_CONTRAST = 4.5
private const val TEXT_CONTRAST = 7.0

class ColorsTest {
    private fun assertContrast(minimum: Double, text: ColorRole, background: ColorRole) {
        ColorTheme.entries.forEach { theme ->
            listOf(false, true).forEach { isDark ->
                val ratio = contrastRatio(getColor(text, isDark, theme), getColor(background, isDark, theme))

                assertTrue(ratio >= minimum, "$text on $background is $ratio in $theme, dark: $isDark")
            }
        }
    }

    @Test
    fun usesGoldByDefault() {
        assertEquals("#874d00", getColor(ColorRole.Primary, isDark = false))
        assertEquals("#ffffff", getColor(ColorRole.OnPrimary, isDark = false))
        assertEquals("#d89614", getColor(ColorRole.Primary, isDark = true))
        assertEquals("#000000", getColor(ColorRole.OnPrimary, isDark = true))
    }

    @Test
    fun namesTokensAfterTheirRole() {
        assertEquals("text", ColorRole.Text.tokenName)
        assertEquals("on-primary", ColorRole.OnPrimary.tokenName)
        assertEquals("success-background", ColorRole.SuccessBackground.tokenName)
    }

    @Test
    fun everyRoleHasAUniqueToken() {
        val names = ColorRole.entries.map { it.tokenName }

        assertEquals(names.distinct(), names)
    }

    @Test
    fun themesChangeOnlyPrimaryColors() {
        val changed = ColorRole.entries.filter { role -> ColorTheme.entries.map { getColor(role, isDark = false, it) }.distinct().size > 1 }

        assertEquals(listOf(ColorRole.Primary, ColorRole.PrimaryBackground), changed)
    }

    @Test
    fun everyThemeHasItsOwnPrimary() {
        listOf(false, true).forEach { isDark ->
            val colors = ColorTheme.entries.map { getColor(ColorRole.Primary, isDark, it) }

            assertEquals(colors.distinct(), colors)
        }
    }

    @Test
    fun readingTextIsEasyToRead() {
        listOf(ColorRole.Background, ColorRole.Surface, ColorRole.PrimaryBackground).forEach { assertContrast(TEXT_CONTRAST, ColorRole.Text, it) }
        assertContrast(TEXT_CONTRAST, ColorRole.SuccessText, ColorRole.SuccessBackground)
        assertContrast(TEXT_CONTRAST, ColorRole.WarningText, ColorRole.WarningBackground)
        assertContrast(TEXT_CONTRAST, ColorRole.ErrorText, ColorRole.ErrorBackground)
        assertContrast(TEXT_CONTRAST, ColorRole.InfoText, ColorRole.InfoBackground)
    }

    @Test
    fun labelsAndControlsAreReadable() {
        listOf(ColorRole.Background, ColorRole.Surface, ColorRole.PrimaryBackground).forEach { assertContrast(LABEL_CONTRAST, ColorRole.TextSecondary, it) }
        mapOf(
            ColorRole.Primary to ColorRole.OnPrimary,
            ColorRole.Success to ColorRole.OnSuccess,
            ColorRole.Warning to ColorRole.OnWarning,
            ColorRole.Error to ColorRole.OnError,
            ColorRole.Info to ColorRole.OnInfo,
        ).forEach { (fill, label) ->
            assertContrast(LABEL_CONTRAST, label, fill)
            assertContrast(LABEL_CONTRAST, fill, ColorRole.Background)
            assertContrast(LABEL_CONTRAST, fill, ColorRole.Surface)
        }
    }
}
