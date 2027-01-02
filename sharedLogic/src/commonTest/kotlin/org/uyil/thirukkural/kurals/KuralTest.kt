package org.uyil.thirukkural.kurals

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class KuralTest {
    @Test
    fun beginsWithTheFirstKural() {
        assertEquals(1, getFirstKural().number)
    }

    @Test
    fun refusesOtherNumbersOfWords() {
        val valid = getFirstKural()

        listOf("one two three", "one two three four five", "one two  four", "one two three\nfour", "").forEach { line ->
            assertFailsWith<IllegalArgumentException>(line) { valid.copy(firstLine = line) }
        }
        listOf("one two", "one two three four", "one two ", "").forEach { line ->
            assertFailsWith<IllegalArgumentException>(line) { valid.copy(secondLine = line) }
        }
    }
}
