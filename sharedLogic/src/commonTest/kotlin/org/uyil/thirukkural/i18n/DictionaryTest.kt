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
            assertTrue(listOf(dictionary.kuralNext, dictionary.kuralPrevious, dictionary.kuralMenu, dictionary.kuralOfTheDayButton, dictionary.kuralOfTheDayBack, dictionary.meaningsTitle).all { it.isNotBlank() })
            assertContains(dictionary.kuralNumber(7), "7")
            assertContains(dictionary.kuralNumber(7), "1330")
            assertContains(dictionary.kuralNumberInChapter(7), "7")
            assertContains(dictionary.kuralNumberInChapter(7), "10")
            assertTrue(Meaning.entries.all { dictionary.meaningName(it).isNotBlank() && dictionary.meaningAuthors(it).isNotBlank() })
        }
    }

    @Test
    fun putsTheValuesIntoTheTexts() {
        val dictionary = getDictionary(Language.English)

        assertEquals("Hello, Kotlin!", dictionary.greetingHello("Kotlin"))
        assertEquals("React: Hi", dictionary.greetingFromReact("Hi"))
        assertEquals("குறள் 7 / 1330", dictionary.kuralNumber(7))
        assertEquals("அதிகாரத்தில் 7 / 10", dictionary.kuralNumberInChapter(7))
        assertEquals("இன்றைய குறள்", dictionary.kuralOfTheDayButton)
        assertEquals("உரை", dictionary.meaningsTitle)
        assertEquals("குறள்", dictionary.kuralMenu)
        assertEquals(listOf("English", "Mu. Karunanidhi", "Solomon Pappaiah", "Mu. Varadarajan"), Meaning.entries.map { dictionary.meaningName(it) })
        assertEquals(listOf("W. H. Drew and John Lazarus", "Mu. Karunanidhi", "Solomon Pappaiah", "Mu. Varadarajan"), Meaning.entries.map { dictionary.meaningAuthors(it) })
    }

    @Test
    fun keepsTamilAndEnglishApart() {
        val dictionary = getDictionary(Language.English)
        val months = (0..364).map { dictionary.kuralOfTheDayTitle(it) }
        val labels = months + listOf(dictionary.kuralNext, dictionary.kuralPrevious, dictionary.kuralMenu, dictionary.kuralOfTheDayButton, dictionary.kuralOfTheDayBack, dictionary.kuralNumber(1), dictionary.kuralNumberInChapter(1), dictionary.meaningsTitle)

        labels.forEach { label -> assertTrue(label.none { it in 'A'..'z' } || label.none { it in '\u0B80'..'\u0BFF' }, label) }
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

        assertEquals("இன்றைய குறள், ஜனவரி 1", dictionary.kuralOfTheDayTitle(0))
        assertEquals("இன்றைய குறள், பிப்ரவரி 29", dictionary.kuralOfTheDayTitle(789))
        assertEquals("இன்றைய குறள், ஜனவரி 2", dictionary.kuralOfTheDayTitle(20_820))
    }

    @Test
    fun usesEnglishByDefault() {
        assertEquals(getDictionary(Language.English), getDictionary())
    }
}
