package org.uyil.thirukkural

import org.uyil.thirukkural.i18n.getDictionary
import kotlin.js.JsExport

/** Greets users with the name of their platform or browser. */
@JsExport
public class Greeting {
    private val platform = getPlatform()

    /** Returns the greeting in the language of the app. */
    public fun greet(): String = getDictionary().greetingHello(platform.name)
}
