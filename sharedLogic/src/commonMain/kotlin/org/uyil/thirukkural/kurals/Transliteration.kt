package org.uyil.thirukkural.kurals

import kotlin.js.JsExport

/** Returns this couplet in English letters, spelled the way it is spoken, for people who cannot read Tamil letters. It has the same words on the same two lines. */
@JsExport
public fun Kural.getTransliteration(): String = transliterations.subList(fromIndex = (number - 1) * 2, toIndex = number * 2).joinToString("\n")
