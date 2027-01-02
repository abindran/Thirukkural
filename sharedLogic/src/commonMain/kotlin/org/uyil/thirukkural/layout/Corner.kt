package org.uyil.thirukkural.layout

import org.uyil.thirukkural.toTokenName
import kotlin.js.JsExport

/** How round the corners of an element are. [radius] is in `dp`, points, or CSS pixels. */
@JsExport
public enum class Corner(public val radius: Int) {
    Sm(radius = 4),
    Md(radius = 6),
    Lg(radius = 8),
    ;

    /** The name in the design file and in CSS, such as `md`. */
    public val tokenName: String = toTokenName()
}
