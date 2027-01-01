package org.uyil.thirukkural.i18n

import kotlin.js.JsExport

/** Every text that users see. Each language implements it, so a missing translation does not compile. */
@JsExport
interface Dictionary {
    /** The name of the app. */
    val appName: String

    /** The button that shows and hides the greeting. */
    val greetingButton: String

    /** Takes the place of the browser name in [greetingHello] when the browser is not recognized. */
    val browserUnknown: String

    /** Greets [name], which is the name of a platform or browser. */
    fun greetingHello(name: String): String

    /** Shows a [greeting] in the apps built with Compose. */
    fun greetingFromCompose(greeting: String): String

    /** Shows a [greeting] in the app built with React. */
    fun greetingFromReact(greeting: String): String
}

/** Returns the texts of [language]. */
@JsExport
fun getDictionary(language: Language = Language.English): Dictionary = when (language) {
    Language.English -> EnglishDictionary
}
