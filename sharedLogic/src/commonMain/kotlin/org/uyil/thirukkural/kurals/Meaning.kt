package org.uyil.thirukkural.kurals

import kotlin.js.JsExport

/** A text that explains every couplet, named after its authors. Every app offers them in this order. The first is in English, and the others are in Tamil. [language] is the BCP 47 tag of its text. */
@JsExport
public enum class Meaning(public val language: String) {
    DrewAndLazarus("en"), // No I18N
    Karunanidhi("ta"), // No I18N
    Pappaiah("ta"), // No I18N
    Varadarajan("ta"), // No I18N
}

private val meanings = mapOf(
    Meaning.DrewAndLazarus to drewAndLazarusMeanings,
    Meaning.Karunanidhi to karunanidhiMeanings,
    Meaning.Pappaiah to pappaiahMeanings,
    Meaning.Varadarajan to varadarajanMeanings,
)

/** Returns what this couplet means, in the words of [meaning]. */
@JsExport
public fun Kural.getMeaning(meaning: Meaning): String = meanings.getValue(meaning)[number - 1]
