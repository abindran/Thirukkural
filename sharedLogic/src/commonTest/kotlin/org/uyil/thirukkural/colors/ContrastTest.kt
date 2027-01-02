package org.uyil.thirukkural.colors

import kotlin.test.Test
import kotlin.test.assertEquals

class ContrastTest {
    @Test
    fun comparesTwoColorsInAnyOrder() {
        assertEquals(21.0, contrastRatio("#000000", "#ffffff"), absoluteTolerance = 0.001)
        assertEquals(21.0, contrastRatio("#ffffff", "#000000"), absoluteTolerance = 0.001)
        assertEquals(1.0, contrastRatio("#874d00", "#874d00"), absoluteTolerance = 0.001)
        assertEquals(4.48, contrastRatio("#777777", "#ffffff"), absoluteTolerance = 0.01)
    }
}
