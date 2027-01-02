package org.uyil.thirukkural.colors

import kotlin.js.JsExport

/** A brand color that the apps can show. [seed] is the hex color that its shades are made from. */
@JsExport
public enum class ColorTheme(internal val seed: String) {
    Red("#f5222d"),
    Volcano("#fa541c"),
    Orange("#fa8c16"),
    Gold("#faad14"),
    Yellow("#fadb14"),
    Lime("#a0d911"),
    Green("#52c41a"),
    Cyan("#13c2c2"),
    Blue("#1677ff"),
    GeekBlue("#2f54eb"),
    Purple("#722ed1"),
    Magenta("#eb2f96"),
}
