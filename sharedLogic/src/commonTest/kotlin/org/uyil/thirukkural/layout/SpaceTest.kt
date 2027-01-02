package org.uyil.thirukkural.layout

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val SMALLEST_TOUCH_TARGET = 48

class SpaceTest {
    @Test
    fun everyStepIsClearlyLarger() {
        listOf(Space.Xs, Space.Sm, Space.Md, Space.Lg, Space.Xl, Space.Xxl).zipWithNext().forEach { (smaller, larger) -> assertTrue(larger.size * 2 >= smaller.size * 3, "$larger is too close to $smaller") }
    }

    @Test
    fun controlsAreLargeEnoughToTouch() {
        assertTrue(Space.Control.size >= SMALLEST_TOUCH_TARGET)
    }

    @Test
    fun namesTokensAfterTheirUse() {
        assertEquals(listOf("xs", "sm", "md", "lg", "xl", "xxl", "control", "wide-window", "content-width", "focus-outline"), Space.entries.map { it.tokenName })
    }
}
