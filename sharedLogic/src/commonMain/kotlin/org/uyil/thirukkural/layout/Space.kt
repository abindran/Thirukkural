package org.uyil.thirukkural.layout

import org.uyil.thirukkural.toTokenName
import kotlin.js.JsExport

/** A space between elements, or a size that the layout uses. [size] is in `dp`, points, or sixteenths of a `rem`. */
@JsExport
public enum class Space(public val size: Int) {
    Xs(size = 4),
    Sm(size = 8),
    Md(size = 16),
    Lg(size = 24),
    Xl(size = 40),
    Xxl(size = 64),
    Control(size = 48),
    WideWindow(size = 840),
    ContentWidth(size = 896),
    FocusOutline(size = 3),
    ;

    /** The name in the design file and in CSS, such as `content-width`. */
    public val tokenName: String = toTokenName()
}
