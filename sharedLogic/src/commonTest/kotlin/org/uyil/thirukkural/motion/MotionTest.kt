package org.uyil.thirukkural.motion

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val LONGEST_DURATION = 300

class MotionTest {
    @Test
    fun nothingKeepsTheUserWaiting() {
        Motion.entries.forEach { assertTrue(it.duration <= LONGEST_DURATION, "$it is too slow") }
    }

    @Test
    fun leavesFasterThanItAppears() {
        assertTrue(Motion.Exit.duration < Motion.Enter.duration)
    }

    @Test
    fun namesTokensAfterTheirUse() {
        assertEquals(listOf("state-change", "enter", "exit"), Motion.entries.map { it.tokenName })
    }
}
