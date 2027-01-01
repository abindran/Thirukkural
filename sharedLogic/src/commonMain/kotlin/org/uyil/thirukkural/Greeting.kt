package org.uyil.thirukkural

import org.uyil.thirukkural.i18n.getDictionary
import kotlin.js.JsExport

@JsExport
class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return getDictionary().greetingHello(platform.name)
    }
}
