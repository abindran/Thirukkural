package org.uyil.thirukkural.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import org.jetbrains.compose.resources.Font
import org.uyil.thirukkural.colors.ColorRole
import org.uyil.thirukkural.colors.ColorTheme
import org.uyil.thirukkural.colors.getColor
import thirukkural.sharedui.generated.resources.Res
import thirukkural.sharedui.generated.resources.tiro_tamil_regular

private const val DARK_LUMINANCE = 0.5f

/** Shows [content] in the text styles and shapes of the apps and the colors of [theme], light or dark as the device is set. */
@Composable
public fun ThirukkuralTheme(theme: ColorTheme = ColorTheme.Gold, isDark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val tiroTamil = FontFamily(Font(Res.font.tiro_tamil_regular))

    MaterialTheme(
        colorScheme = remember(theme, isDark) { createColorScheme(theme, isDark) },
        shapes = remember { createShapes() },
        typography = remember(tiroTamil) { createTypography(tiroTamil, hasTamilSystemFont()) },
        content = content,
    )
}

/** Returns the color for a status [role] that Material does not have, such as [ColorRole.Success]. */
public fun ColorScheme.getStatusColor(role: ColorRole): Color = getColor(role, isDark = background.luminance() < DARK_LUMINANCE).toComposeColor()

internal fun String.toComposeColor(): Color = Color(removePrefix("#").hexToInt()).copy(alpha = 1f)

internal fun createColorScheme(theme: ColorTheme, isDark: Boolean): ColorScheme {
    fun color(role: ColorRole): Color = getColor(role, isDark, theme).toComposeColor()

    fun lightColor(role: ColorRole): Color = getColor(role, isDark = false, theme).toComposeColor()

    return ColorScheme(
        primary = color(ColorRole.Primary),
        onPrimary = color(ColorRole.OnPrimary),
        primaryContainer = color(ColorRole.PrimaryBackground),
        onPrimaryContainer = color(ColorRole.Text),
        inversePrimary = getColor(ColorRole.Primary, !isDark, theme).toComposeColor(),
        secondary = color(ColorRole.Primary),
        onSecondary = color(ColorRole.OnPrimary),
        secondaryContainer = color(ColorRole.PrimaryBackground),
        onSecondaryContainer = color(ColorRole.Text),
        tertiary = color(ColorRole.Primary),
        onTertiary = color(ColorRole.OnPrimary),
        tertiaryContainer = color(ColorRole.PrimaryBackground),
        onTertiaryContainer = color(ColorRole.Text),
        background = color(ColorRole.Background),
        onBackground = color(ColorRole.Text),
        surface = color(ColorRole.Surface),
        onSurface = color(ColorRole.Text),
        surfaceVariant = color(ColorRole.Surface),
        onSurfaceVariant = color(ColorRole.TextSecondary),
        surfaceTint = color(ColorRole.Primary),
        inverseSurface = color(ColorRole.Text),
        inverseOnSurface = color(ColorRole.Background),
        error = color(ColorRole.Error),
        onError = color(ColorRole.OnError),
        errorContainer = color(ColorRole.ErrorBackground),
        onErrorContainer = color(ColorRole.ErrorText),
        outline = color(ColorRole.TextSecondary),
        outlineVariant = color(ColorRole.Border),
        scrim = Color.Black,
        surfaceBright = color(ColorRole.Surface),
        surfaceDim = color(ColorRole.Background),
        surfaceContainer = color(ColorRole.Surface),
        surfaceContainerHigh = color(ColorRole.Surface),
        surfaceContainerHighest = color(ColorRole.Surface),
        surfaceContainerLow = color(ColorRole.Surface),
        surfaceContainerLowest = color(ColorRole.Surface),
        primaryFixed = lightColor(ColorRole.PrimaryBackground),
        primaryFixedDim = lightColor(ColorRole.PrimaryBackground),
        onPrimaryFixed = lightColor(ColorRole.Text),
        onPrimaryFixedVariant = lightColor(ColorRole.TextSecondary),
        secondaryFixed = lightColor(ColorRole.PrimaryBackground),
        secondaryFixedDim = lightColor(ColorRole.PrimaryBackground),
        onSecondaryFixed = lightColor(ColorRole.Text),
        onSecondaryFixedVariant = lightColor(ColorRole.TextSecondary),
        tertiaryFixed = lightColor(ColorRole.PrimaryBackground),
        tertiaryFixedDim = lightColor(ColorRole.PrimaryBackground),
        onTertiaryFixed = lightColor(ColorRole.Text),
        onTertiaryFixedVariant = lightColor(ColorRole.TextSecondary),
    )
}
