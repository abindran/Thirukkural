package org.uyil.thirukkural.colors

import kotlin.js.JsExport

private const val ERROR_SEED = "#ff4d4f"

private fun createColors(isDark: Boolean, theme: ColorTheme): Map<ColorRole, String> {
    val neutrals = getNeutrals(isDark)
    val primary = Accent(theme.seed, isDark)
    val success = Accent(ColorTheme.Green.seed, isDark)
    val warning = Accent(ColorTheme.Orange.seed, isDark)
    val error = Accent(ERROR_SEED, isDark)
    val info = Accent(ColorTheme.Blue.seed, isDark)

    return mapOf(
        ColorRole.Background to neutrals.background,
        ColorRole.Surface to neutrals.surface,
        ColorRole.Text to neutrals.text,
        ColorRole.TextSecondary to neutrals.textSecondary,
        ColorRole.Border to neutrals.border,
        ColorRole.Primary to primary.main,
        ColorRole.OnPrimary to primary.label,
        ColorRole.PrimaryBackground to primary.softBackground,
        ColorRole.Success to success.main,
        ColorRole.OnSuccess to success.label,
        ColorRole.SuccessText to success.text,
        ColorRole.SuccessBackground to success.softBackground,
        ColorRole.Warning to warning.main,
        ColorRole.OnWarning to warning.label,
        ColorRole.WarningText to warning.text,
        ColorRole.WarningBackground to warning.softBackground,
        ColorRole.Error to error.main,
        ColorRole.OnError to error.label,
        ColorRole.ErrorText to error.text,
        ColorRole.ErrorBackground to error.softBackground,
        ColorRole.Info to info.main,
        ColorRole.OnInfo to info.label,
        ColorRole.InfoText to info.text,
        ColorRole.InfoBackground to info.softBackground,
    )
}

/** Returns the hex color, such as `#874d00`, that [theme] uses for [role] in the light or dark mode. */
@JsExport
public fun getColor(role: ColorRole, isDark: Boolean, theme: ColorTheme = ColorTheme.Gold): String = createColors(isDark, theme).getValue(role)
