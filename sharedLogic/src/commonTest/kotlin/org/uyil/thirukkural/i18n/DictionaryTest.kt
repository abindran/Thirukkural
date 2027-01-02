package org.uyil.thirukkural.i18n

import org.uyil.thirukkural.kurals.Meaning
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DictionaryTest {
    @Test
    fun everyLanguageHasItsOwnCode() {
        val codes = Language.entries.map { it.code }

        assertEquals(codes.distinct(), codes)
    }

    @Test
    fun everyLanguageFillsInEveryText() {
        Language.entries.map { getDictionary(it) }.forEach { dictionary ->
            assertTrue(dictionary.appName.isNotBlank())
            assertTrue(dictionary.greetingButton.isNotBlank())
            assertTrue(dictionary.browserUnknown.isNotBlank())
            assertContains(dictionary.greetingHello("Kotlin"), "Kotlin")
            assertContains(dictionary.greetingFromReact("Hi"), "Hi")
            assertTrue(listOf(dictionary.kuralNext, dictionary.kuralPrevious, dictionary.kuralMenu, dictionary.kuralOfTheDayButton, dictionary.kuralOfTheDayBack).all { it.isNotBlank() })
            assertContains(dictionary.kuralNumber(7), "7")
            assertContains(dictionary.kuralNumber(7), "1330")
            assertTrue(Meaning.entries.all { dictionary.meaningName(it).isNotBlank() && dictionary.meaningAuthors(it).isNotBlank() })
        }
    }

    @Test
    fun putsTheValuesIntoTheTexts() {
        val dictionary = getDictionary(Language.English)

        assertEquals("Hello, Kotlin!", dictionary.greetingHello("Kotlin"))
        assertEquals("React: Hi", dictionary.greetingFromReact("Hi"))
        assertEquals("Couplet 7 of 1330", dictionary.kuralNumber(7))
        assertEquals(listOf("English", "Mu. Karunanidhi", "Solomon Pappaiah", "Mu. Varadarajan"), Meaning.entries.map { dictionary.meaningName(it) })
        assertEquals(listOf("W. H. Drew and John Lazarus", "Mu. Karunanidhi", "Solomon Pappaiah", "Mu. Varadarajan"), Meaning.entries.map { dictionary.meaningAuthors(it) })
    }

    @Test
    fun knowsEveryMonth() {
        Language.entries.map { getDictionary(it) }.forEach { dictionary ->
            assertEquals(12, (0..364).map { dictionary.kuralOfTheDayTitle(it).filterNot { letter -> letter.isDigit() } }.distinct().size)
        }
    }

    @Test
    fun namesTheDateOfTheDay() {
        val dictionary = getDictionary(Language.English)

        assertEquals("Couplet of the day, 1 January", dictionary.kuralOfTheDayTitle(0))
        assertEquals("Couplet of the day, 29 February", dictionary.kuralOfTheDayTitle(789))
        assertEquals("Couplet of the day, 2 January", dictionary.kuralOfTheDayTitle(20_820))
    }

    @Test
    fun usesEnglishByDefault() {
        assertEquals(getDictionary(Language.English), getDictionary())
    }
}
