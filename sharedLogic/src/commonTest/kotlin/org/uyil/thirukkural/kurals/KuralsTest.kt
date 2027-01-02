package org.uyil.thirukkural.kurals

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val KURALS = 1330
private const val KURALS_IN_CHAPTER = 10
private val brokenTamil = Regex("[\u0BBE-\u0BCD\u0BD7]{2}|(^|[^\u0B95-\u0BB9])[\u0BBE-\u0BCD\u0BD7]|[^\u0B82-\u0B83\u0B85-\u0B8A\u0B8E-\u0B90\u0B92-\u0B95\u0B99\u0B9A\u0B9C\u0B9E\u0B9F\u0BA3\u0BA4\u0BA8-\u0BAA\u0BAE-\u0BB9\u0BBE-\u0BC2\u0BC6-\u0BC8\u0BCA-\u0BCD ]")
private val dotInWord = Regex("[\u0B80-\u0BFF]\\.[\u0B80-\u0BFF]")

class KuralsTest {
    private val kurals = (1..KURALS).map { number -> checkNotNull(getKural(number)) }

    @Test
    fun kural1KnowsNumberAndChapter() {
        assertEquals((1..KURALS).toList(), kurals.map { it.number })
        assertEquals(Kural(number = 1, part = "அறத்துப்பால்", section = "பாயிரவியல்", chapter = "கடவுள் வாழ்த்து", firstLine = "அகர முதல எழுத்தெல்லாம் ஆதி", secondLine = "பகவன் முதற்றே உலகு"), kurals.first())
        assertEquals(Kural(number = KURALS, part = "இன்பத்துப்பால்", section = "கற்பியல்", chapter = "ஊடலுவகை", firstLine = "ஊடுதல் காமத்திற்கு இன்பம் அதற்கின்பம்", secondLine = "கூடி முயங்கப் பெறின்"), kurals.last())
    }

    @Test
    fun kural1KeepsChaptersTogether() {
        val chapters = kurals.chunked(KURALS_IN_CHAPTER).map { chapter -> chapter.map { it.chapter }.distinct().single() }

        chapters.zipWithNext().forEach { (chapter, next) -> assertNotEquals(chapter, next) }
    }

    @Test
    fun kural1CountsInTheChapter() {
        assertEquals(List(KURALS) { it % KURALS_IN_CHAPTER + 1 }, kurals.map { it.numberInChapter })
    }

    @Test
    fun kural22GroupsTheChapters() {
        val sections = listOf(
            Triple("அறத்துப்பால்", "பாயிரவியல்", 1..4),
            Triple("அறத்துப்பால்", "இல்லறவியல்", 5..24),
            Triple("அறத்துப்பால்", "துறவறவியல்", 25..37),
            Triple("அறத்துப்பால்", "ஊழியல்", 38..38),
            Triple("பொருட்பால்", "அரசியல்", 39..63),
            Triple("பொருட்பால்", "அங்கவியல்", 64..95),
            Triple("பொருட்பால்", "ஒழிபியல்", 96..108),
            Triple("இன்பத்துப்பால்", "களவியல்", 109..115),
            Triple("இன்பத்துப்பால்", "கற்பியல்", 116..133),
        )

        assertEquals(sections.flatMap { (part, section, chapters) -> List(chapters.count() * KURALS_IN_CHAPTER) { part to section } }, kurals.map { it.part to it.section })
    }

    @Test
    fun hasNoDamagedLetters() {
        kurals.forEach { kural ->
            listOf(kural.part, kural.section, kural.chapter, kural.firstLine, kural.secondLine).forEach { text -> assertFalse(brokenTamil.containsMatchIn(text), "${kural.number}: $text") }
        }
    }

    @Test
    fun followsThePrintedCouplets() {
        mapOf(51 to "மனைத்தக்க மாண்புடையள் ஆகித்தற் கொண்டான்", 86 to "நல்விருந்து வானத் தவர்க்கு", 1147 to "ஊரவர் கௌவை எருவாக அன்னைசொல்", 1267 to "கண்அன்ன கேளிர் வரின்").forEach { (number, line) ->
            val kural = kurals[number - 1]

            assertTrue(line == kural.firstLine || line == kural.secondLine, "$number: $line")
        }
    }

    @Test
    fun followsThePrintedMeanings() {
        assertTrue("fear" in kurals[500].getMeaning(Meaning.DrewAndLazarus))
        assertTrue("களவு" in kurals[288].getMeaning(Meaning.Karunanidhi))
        assertTrue("செல்லாத" in kurals[1254].getMeaning(Meaning.Karunanidhi))
        assertTrue("சொல்லார்" in kurals[197].getMeaning(Meaning.Pappaiah))
        assertTrue("பொருளைப் போற்றி வாழும் வழியாகும்" in kurals[476].getMeaning(Meaning.Varadarajan))
        assertTrue("சுற்றத்தாரால் சுற்றப்படும்படியாக" in kurals[523].getMeaning(Meaning.Varadarajan))
        assertTrue("சுட வல்லதாகுமோ" in kurals[1158].getMeaning(Meaning.Varadarajan))
    }

    @Test
    fun hasNoDotInsideAWord() {
        kurals.forEach { kural ->
            listOf(Meaning.Karunanidhi, Meaning.Varadarajan).map { kural.getMeaning(it) }.forEach { text -> assertFalse(dotInWord.containsMatchIn(text), "${kural.number}: $text") }
        }
    }

    @Test
    fun hasNoCoupletTwice() {
        assertEquals(KURALS, kurals.distinctBy { it.firstLine + it.secondLine }.size)
    }

    @Test
    fun kural5FindsOneInTheNextChapter() {
        assertEquals("வான்சிறப்பு", getKural(KURALS_IN_CHAPTER + 1)?.chapter)
    }

    @Test
    fun kural6FindsTheOneBefore() {
        assertEquals("கடவுள் வாழ்த்து", getKural(KURALS_IN_CHAPTER)?.chapter)
    }

    @Test
    fun kural7HasNoneBeforeTheFirst() {
        assertNull(getKural(0))
    }

    @Test
    fun kural8HasNoneAfterTheLast() {
        assertNull(getKural(KURALS + 1))
    }

    @Test
    fun kural9BeginsWithTheFirst() {
        assertEquals(kurals.first(), getFirstKural())
    }

    @Test
    fun kural12IsTheSameForADate() {
        assertEquals(getKuralOfTheDay(epochDay = 20_820), getKuralOfTheDay(epochDay = 20_820))
        assertEquals(listOf(1, 618, 1235, 522), (0..3).map { getKuralOfTheDay(epochDay = it).number })
    }

    @Test
    fun kural13ChangesEveryDay() {
        (-KURALS..KURALS).zipWithNext().forEach { (day, next) -> assertNotEquals(getKuralOfTheDay(day), getKuralOfTheDay(next)) }
    }

    @Test
    fun kural14RepeatsAfterAll() {
        listOf(-KURALS / 2, 20_820).forEach { start ->
            assertEquals(KURALS, List(KURALS) { getKuralOfTheDay(start + it) }.distinct().size)
        }
    }

    @Test
    fun kural3HasEveryMeaning() {
        kurals.forEach { kural ->
            Meaning.entries.forEach { meaning -> assertTrue(kural.getMeaning(meaning).endsWithMark(), "${kural.number} $meaning") }
        }
    }

    @Test
    fun kural3KeepsMeaningsInLine() {
        val last = kurals.last()

        assertTrue(kurals.first().getMeaning(Meaning.DrewAndLazarus).startsWith("As the letter A"))
        assertTrue(last.getMeaning(Meaning.DrewAndLazarus).startsWith("Dislike adds delight to love"))
        assertTrue("ஊட" in last.getMeaning(Meaning.Karunanidhi))
        assertTrue("ஊட" in last.getMeaning(Meaning.Pappaiah))
        assertTrue("ஊட" in last.getMeaning(Meaning.Varadarajan))
    }

    @Test
    fun hasNoMeaningTwice() {
        listOf(Meaning.DrewAndLazarus, Meaning.Karunanidhi, Meaning.Varadarajan).forEach { meaning ->
            assertEquals(KURALS, kurals.distinctBy { it.getMeaning(meaning) }.size, meaning.name)
        }
    }

    @Test
    fun kural19OffersEnglishFirst() {
        assertEquals(listOf(Meaning.DrewAndLazarus, Meaning.Karunanidhi, Meaning.Pappaiah, Meaning.Varadarajan), Meaning.entries.toList())
    }
}

private fun String.endsWithMark(): Boolean = trimEnd('"', '\'', '”', '’', ')').lastOrNull() in listOf('.', '?', '!')
