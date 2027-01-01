package org.uyil.thirukkural.i18n

import kotlin.js.JsExport

/** A language the apps are available in. [code] is its BCP 47 tag, such as `en`. */
@JsExport
enum class Language(val code: String) {
    English("en"),
}
