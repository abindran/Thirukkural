package org.uyil.thirukkural.reading

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.TimeZone
import java.util.prefs.Preferences
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JvmReadingTest {
    private val node = Preferences.userRoot().node("org/uyil/thirukkural-test")

    @AfterTest
    fun removeTheNode() {
        node.removeNode()
    }

    @Test
    fun savesAValue() {
        assertNull(PreferencesStorage(node).read("kural"))
        PreferencesStorage(node).write("kural", "7")

        assertEquals("7", PreferencesStorage(node).read("kural"))
    }

    @Test
    fun countsTheDayOfTheComputer() {
        val before = LocalDate.now().toEpochDay()
        val day = getEpochDay().toLong()

        assertTrue(day in before..LocalDate.now().toEpochDay())
    }

    @Test
    fun followsTheTimeZone() {
        val timeZone = TimeZone.getDefault()
        try {
            listOf("Asia/Kolkata", "America/New_York").forEach { id ->
                TimeZone.setDefault(TimeZone.getTimeZone(id))

                assertEquals(ZoneId.of(id).rules.getOffset(Instant.EPOCH).totalSeconds, getUtcOffset(epochSeconds = 0))
            }
        } finally {
            TimeZone.setDefault(timeZone)
        }
    }
}
