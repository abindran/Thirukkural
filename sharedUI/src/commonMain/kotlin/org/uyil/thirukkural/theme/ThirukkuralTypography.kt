package org.uyil.thirukkural.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.uyil.thirukkural.typography.TextRole

private val wrappedLineIndent = TextIndent(restLine = 1.5.em)

/** The style of each line of a couplet. The rest of a line that wraps is indented. */
public val Typography.couplet: TextStyle
    get() = displaySmall

internal fun createTypography(tiroTamil: FontFamily, hasTamilSystemFont: Boolean): Typography {
    fun TextStyle.withRole(role: TextRole): TextStyle = copy(
        fontFamily = if (role.fontFamily == null && hasTamilSystemFont) fontFamily else tiroTamil,
        fontSize = role.fontSize.sp,
        fontSynthesis = FontSynthesis.None,
        lineHeight = role.lineHeight.em,
    )

    val defaults = Typography()

    return defaults.copy(
        displaySmall = defaults.displaySmall.withRole(TextRole.Couplet).copy(textIndent = wrappedLineIndent),
        headlineSmall = defaults.headlineSmall.withRole(TextRole.Title),
        bodyLarge = defaults.bodyLarge.withRole(TextRole.Body),
        bodyMedium = defaults.bodyMedium.withRole(TextRole.Caption),
    )
}
