package org.uyil.thirukkural.typography

import org.uyil.thirukkural.toTokenName
import kotlin.js.JsExport

private const val TIRO_TAMIL = "Tiro Tamil" // No I18N

/** What a text is used for. [fontSize] is in `sp`, points, or sixteenths of a `rem`, [lineHeight] is a multiple of it, and [fontFamily] is `null` for the font of the system. */
@JsExport
public enum class TextRole(public val fontSize: Int, public val lineHeight: Double, public val fontFamily: String?) {
    Couplet(fontSize = 20, lineHeight = 1.6, fontFamily = TIRO_TAMIL),
    CoupletLarge(fontSize = 28, lineHeight = 1.6, fontFamily = TIRO_TAMIL),
    Title(fontSize = 24, lineHeight = 1.5, fontFamily = TIRO_TAMIL),
    Body(fontSize = 16, lineHeight = 1.5, fontFamily = null),
    Caption(fontSize = 14, lineHeight = 1.43, fontFamily = null),
    ;

    /** The name in the design file and in CSS, such as `couplet-large`. */
    public val tokenName: String = toTokenName()
}
