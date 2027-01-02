package org.uyil.thirukkural.motion

import org.uyil.thirukkural.toTokenName
import kotlin.js.JsExport

/** How an element moves. [duration] is in milliseconds, and [x1], [y1], [x2], and [y2] are the two control points of the cubic Bézier curve that sets its speed. */
@JsExport
public enum class Motion(public val duration: Int, public val x1: Double, public val y1: Double, public val x2: Double, public val y2: Double) {
    StateChange(duration = 200, x1 = 0.645, y1 = 0.045, x2 = 0.355, y2 = 1.0),
    Enter(duration = 300, x1 = 0.08, y1 = 0.82, x2 = 0.17, y2 = 1.0),
    Exit(duration = 200, x1 = 0.78, y1 = 0.14, x2 = 0.15, y2 = 0.86),
    ;

    /** The name in the design file and in CSS, such as `state-change`. */
    public val tokenName: String = toTokenName()
}
