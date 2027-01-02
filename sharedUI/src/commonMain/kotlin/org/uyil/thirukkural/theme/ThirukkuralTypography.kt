package org.uyil.thirukkural.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.uyil.thirukkural.typography.TextRole

/** The style of each line of a couplet in a narrow window. */
public val Typography.couplet: TextStyle
    get() = displaySmall

/** The style of each line of a couplet in a window that is at least as wide as `Space.WideWindow`. */
public val Typography.coupletLarge: TextStyle
    get() = displayMedium

internal fun createTypography(tiroTamil: FontFamily, hasTamilSystemFont: Boolean): Typography {
    fun TextStyle.withRole(role: TextRole): TextStyle = copy(
        fontFamily = if (role.fontFamily == null && hasTamilSystemFont) fontFamily else tiroTamil,
        fontSize = role.fontSize.sp,
        fontSynthesis = FontSynthesis.None,
        lineHeight = role.lineHeight.em,
    )

    val defaults = Typography()

    return defaults.copy(
        displayMedium = defaults.displayMedium.withRole(TextRole.CoupletLarge),
        displaySmall = defaults.displaySmall.withRole(TextRole.Couplet),
        headlineSmall = defaults.headlineSmall.withRole(TextRole.Title),
        bodyLarge = defaults.bodyLarge.withRole(TextRole.Body),
        bodyMedium = defaults.bodyMedium.withRole(TextRole.Caption),
    )
}
