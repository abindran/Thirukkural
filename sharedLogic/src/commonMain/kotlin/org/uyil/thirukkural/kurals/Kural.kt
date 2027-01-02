package org.uyil.thirukkural.kurals

import kotlin.js.JsExport

private const val FIRST_LINE_WORDS = 4
private const val SECOND_LINE_WORDS = 3

/** A couplet of the Thirukkural, in Tamil. [number] counts from 1 through the whole work, [part], [section], and [chapter] are the names of the groups it belongs to, from the widest to the narrowest, and [firstLine] and [secondLine] are its text. Every couplet has four words in the first line and three in the second, and any other text is refused. */
@JsExport
public data class Kural(public val number: Int, public val part: String, public val section: String, public val chapter: String, public val firstLine: String, public val secondLine: String) {
    /** The number of this couplet in its chapter, which counts from 1. */
    public val numberInChapter: Int
        get() = (number - 1) % KURALS_IN_CHAPTER + 1

    init {
        require(firstLine.hasWords(FIRST_LINE_WORDS) && secondLine.hasWords(SECOND_LINE_WORDS)) { "Couplet $number does not have four words in the first line and three in the second" } // No I18N
    }
}

private fun String.hasWords(count: Int): Boolean = split(" ").let { words -> words.size == count && words.none { it.isBlank() } }
