package org.uyil.thirukkural.i18n

import kotlin.js.JsExport

/** A language the apps are available in. [code] is its BCP 47 tag, such as `en`. */
@JsExport
public enum class Language(public val code: String) {
    English("en"), // No I18N
}
