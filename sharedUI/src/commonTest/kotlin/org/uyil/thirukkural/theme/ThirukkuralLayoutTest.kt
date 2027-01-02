package org.uyil.thirukkural.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import org.uyil.thirukkural.layout.Space
import kotlin.test.Test
import kotlin.test.assertEquals

class ThirukkuralLayoutTest {
    @Test
    fun usesTheSharedSpaces() {
        assertEquals(24.dp, Space.Lg.dp)
    }

    @Test
    fun usesTheSharedCorners() {
        val shapes = createShapes()

        assertEquals(listOf(4.dp, 6.dp, 8.dp, 8.dp, 8.dp).map { RoundedCornerShape(it) }, listOf(shapes.extraSmall, shapes.small, shapes.medium, shapes.large, shapes.extraLarge))
    }
}
