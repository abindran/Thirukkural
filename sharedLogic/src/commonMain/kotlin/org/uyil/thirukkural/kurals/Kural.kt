package org.uyil.thirukkural.kurals

import kotlin.js.JsExport

private const val FIRST_LINE_WORDS = 4
private const val SECOND_LINE_WORDS = 3

/** A couplet of the Thirukkural, in Tamil. [number] counts from 1 through the whole work, [chapter] is the name of its chapter, and [firstLine] and [secondLine] are its text. Every couplet has four words in the first line and three in the second, and any other text is refused. */
@JsExport
public data class Kural(public val number: Int, public val chapter: String, public val firstLine: String, public val secondLine: String) {
    init {
        require(firstLine.hasWords(FIRST_LINE_WORDS) && secondLine.hasWords(SECOND_LINE_WORDS)) { "Couplet $number does not have four words in the first line and three in the second" } // No I18N
    }
}

private fun String.hasWords(count: Int): Boolean = split(" ").let { words -> words.size == count && words.none { it.isBlank() } }

/** Returns the couplet that the Thirukkural begins with. */
@JsExport
public fun getFirstKural(): Kural = Kural(number = 1, chapter = "கடவுள் வாழ்த்து", firstLine = "அகர முதல எழுத்தெல்லாம் ஆதி", secondLine = "பகவன் முதற்றே உலகு") // No I18N
