package org.uyil.thirukkural.i18n

import kotlin.js.JsExport

/** Every text that users see, which each language has in its JSON file. */
@JsExport
public interface Dictionary :
    KuralDictionary,
    MeaningDictionary {
    /** The name of the app. */
    public val appName: String

    /** The button that shows and hides the greeting. */
    public val greetingButton: String

    /** Takes the place of the browser name in [greetingHello] when the browser is not recognized. */
    public val browserUnknown: String

    /** Greets [name], which is the name of a platform or browser. */
    public fun greetingHello(name: String): String

    /** Shows a [greeting] in the app built with React. */
    public fun greetingFromReact(greeting: String): String
}

private val dictionaries = Language.entries.associateWith { TextDictionary(translations.getValue(it.code)) }

/** Returns the texts of [language]. */
@JsExport
public fun getDictionary(language: Language = Language.English): Dictionary = dictionaries.getValue(language)
