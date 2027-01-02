package org.uyil.thirukkural.reading

import kotlin.test.Test
import kotlin.test.assertEquals

class EpochDayTest {
    @Test
    fun countsTheDaysOfTheReader() {
        val lastSecondOfFirstDay = 86_399L
        val india = 19_800
        val newYork = -18_000

        assertEquals(0, toEpochDay(lastSecondOfFirstDay, utcOffset = 0))
        assertEquals(1, toEpochDay(lastSecondOfFirstDay + 1, utcOffset = 0))
        assertEquals(1, toEpochDay(lastSecondOfFirstDay, india))
        assertEquals(-1, toEpochDay(epochSeconds = 0, newYork))
    }
}
