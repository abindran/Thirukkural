package org.uyil.thirukkural.kurals

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val englishLetters = Regex("[A-Z][a-z]*(-[a-z]+)*( [a-z]+(-[a-z]+)*)*")

class TransliterationTest {
    private val kurals = (1..KURAL_COUNT).map { number -> checkNotNull(getKural(number)) }

    @Test
    fun kural20KeepsTheWordsAndLines() {
        kurals.forEach { kural ->
            val lines = kural.getTransliteration().lines()

            assertEquals(listOf(4, 3), lines.map { it.split(" ").size }, "${kural.number}")
            assertTrue(lines.all { englishLetters.matches(it) }, "${kural.number}: $lines")
        }
    }

    @Test
    fun kural21SpellsWordsAsSpoken() {
        mapOf(
            1 to "Agara mudhala ezhuththellaam aadhi\nBagavan mudhatre ulagu",
            2 to "Katradhanaal aaya payanengol vaalarivan\nNatraal thozhaa-ar enin",
            391 to "Karka kasadarak karpavai katrabin\nNirka adharkuth thaga",
            1330 to "Oodudhal kaamaththirku inbam adharkinbam\nKoodi muyangap perin",
        ).forEach { (number, text) -> assertEquals(text, kurals[number - 1].getTransliteration()) }
    }

    @Test
    fun kural21SpellsAWordTheSameWay() {
        val spellings = kurals.flatMap { kural ->
            listOf(kural.firstLine, kural.secondLine).zip(kural.getTransliteration().lines()).flatMap { (line, letters) ->
                val words = line.split(" ")

                words.indices.map { index -> Triple(words.getOrNull(index - 1)?.takeLast(2), words[index], words.getOrNull(index + 1)?.first()) to letters.split(" ")[index].lowercase() }
            }
        }

        spellings.groupBy({ it.first }, { it.second }).forEach { (word, letters) -> assertEquals(1, letters.distinct().size, "$word: $letters") }
    }
}
