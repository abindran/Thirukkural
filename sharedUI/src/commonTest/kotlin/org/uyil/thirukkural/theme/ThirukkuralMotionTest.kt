package org.uyil.thirukkural.theme

import androidx.compose.animation.core.CubicBezierEasing
import org.uyil.thirukkural.motion.Motion
import kotlin.test.Test
import kotlin.test.assertEquals

class ThirukkuralMotionTest {
    @Test
    fun usesTheSharedMotion() {
        val spec = Motion.Enter.toSpec<Float>()

        assertEquals(300, spec.durationMillis)
        assertEquals(CubicBezierEasing(a = 0.08f, b = 0.82f, c = 0.17f, d = 1f), spec.easing)
    }
}
