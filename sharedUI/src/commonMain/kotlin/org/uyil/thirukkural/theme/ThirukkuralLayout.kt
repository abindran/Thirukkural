package org.uyil.thirukkural.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.uyil.thirukkural.layout.Corner
import org.uyil.thirukkural.layout.Space

/** The space for paddings, gaps, and sizes. */
public val Space.dp: Dp
    get() = size.dp

internal fun createShapes(): Shapes {
    fun shape(corner: Corner): RoundedCornerShape = RoundedCornerShape(corner.radius.dp)

    return Shapes(
        extraSmall = shape(Corner.Sm),
        small = shape(Corner.Md),
        medium = shape(Corner.Lg),
        large = shape(Corner.Lg),
        extraLarge = shape(Corner.Lg),
    )
}
