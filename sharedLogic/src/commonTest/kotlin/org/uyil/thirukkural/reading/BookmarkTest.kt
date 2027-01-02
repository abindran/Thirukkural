package org.uyil.thirukkural.reading

import org.uyil.thirukkural.kurals.Meaning
import org.uyil.thirukkural.kurals.getFirstKural
import org.uyil.thirukkural.kurals.getKural
import kotlin.test.Test
import kotlin.test.assertEquals

class BookmarkTest {
    @Test
    fun startsAtTheFirstCouplet() {
        assertEquals(getFirstKural(), Bookmark(FakeStorage()).kural)
    }

    @Test
    fun startsWithTheFirstMeaning() {
        assertEquals(Meaning.DrewAndLazarus, Bookmark(FakeStorage()).meaning)
    }

    @Test
    fun remembersTheLastCouplet() {
        val storage = FakeStorage()
        Bookmark(storage).kural = checkNotNull(getKural(1330))

        assertEquals(1330, Bookmark(storage).kural.number)
    }

    @Test
    fun remembersTheLastMeaning() {
        val storage = FakeStorage()
        Bookmark(storage).meaning = Meaning.Pappaiah

        assertEquals(Meaning.Pappaiah, Bookmark(storage).meaning)
    }

    @Test
    fun ignoresDamagedValues() {
        listOf("", "0", "1331", "-1", "couplet").forEach { text ->
            val bookmark = Bookmark(FakeStorage(mutableMapOf("kural" to text, "meaning" to text)))

            assertEquals(getFirstKural(), bookmark.kural)
            assertEquals(Meaning.DrewAndLazarus, bookmark.meaning)
        }
    }
}
