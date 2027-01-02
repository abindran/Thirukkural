package org.uyil.thirukkural.kurals

import kotlin.js.JsExport

/** A couplet of the Thirukkural, in Tamil. [number] counts from 1 through the whole work, [chapter] is the name of its chapter, and [firstLine] and [secondLine] are its text. */
@JsExport
public data class Kural(public val number: Int, public val chapter: String, public val firstLine: String, public val secondLine: String)

/** Returns the couplet that the Thirukkural begins with. */
@JsExport
public fun getFirstKural(): Kural = Kural(number = 1, chapter = "கடவுள் வாழ்த்து", firstLine = "அகர முதல எழுத்தெல்லாம் ஆதி", secondLine = "பகவன் முதற்றே உலகு") // No I18N
