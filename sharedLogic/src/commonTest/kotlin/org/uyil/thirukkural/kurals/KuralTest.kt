package org.uyil.thirukkural.kurals

import kotlin.test.Test
import kotlin.test.assertEquals

class KuralTest {
    @Test
    fun beginsWithFourWordsThenThree() {
        val kural = getFirstKural()

        assertEquals(1, kural.number)
        assertEquals(listOf(4, 3), listOf(kural.firstLine, kural.secondLine).map { it.split(" ").size })
    }
}
