package org.uyil.thirukkural.layout

import kotlin.test.Test
import kotlin.test.assertEquals

class CornerTest {
    @Test
    fun largerElementsAreRounder() {
        assertEquals(Corner.entries.sortedBy { it.radius }, Corner.entries.toList())
    }

    @Test
    fun namesTokensAfterTheirSize() {
        assertEquals(listOf("sm", "md", "lg"), Corner.entries.map { it.tokenName })
    }
}
