package org.uyil.thirukkural.kurals

import kotlin.js.JsExport

/** A text that explains every couplet, named after its authors. Every app offers them in this order. The first is in English, and the others are in Tamil. */
@JsExport
public enum class Meaning {
    DrewAndLazarus,
    Karunanidhi,
    Pappaiah,
}

private val meanings = mapOf(
    Meaning.DrewAndLazarus to drewAndLazarusMeanings,
    Meaning.Karunanidhi to karunanidhiMeanings,
    Meaning.Pappaiah to pappaiahMeanings,
)

/** Returns what this couplet means, in the words of [meaning]. */
@JsExport
public fun Kural.getMeaning(meaning: Meaning): String = meanings.getValue(meaning)[number - 1]
