package org.uyil.thirukkural.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertEquals

class ThirukkuralTypographyTest {
    private val tiroTamil = FontFamily.Cursive

    @Test
    fun usesTheSharedSizes() {
        val typography = createTypography(tiroTamil, hasTamilSystemFont = true)

        assertEquals(listOf(20.sp, 28.sp, 24.sp, 16.sp, 14.sp), listOf(typography.couplet, typography.coupletLarge, typography.headlineSmall, typography.bodyLarge, typography.bodyMedium).map { it.fontSize })
        assertEquals(1.6.em, typography.couplet.lineHeight)
    }

    @Test
    fun usesTheSystemFontForOtherText() {
        val typography = createTypography(tiroTamil, hasTamilSystemFont = true)

        assertEquals(tiroTamil, typography.couplet.fontFamily)
        assertEquals(tiroTamil, typography.headlineSmall.fontFamily)
        assertEquals(Typography().bodyLarge.fontFamily, typography.bodyLarge.fontFamily)
        assertEquals(Typography().bodyMedium.fontFamily, typography.bodyMedium.fontFamily)
    }

    @Test
    fun replacesAMissingTamilFont() {
        val typography = createTypography(tiroTamil, hasTamilSystemFont = false)

        assertEquals(listOf<FontFamily?>(tiroTamil, tiroTamil), listOf(typography.bodyLarge, typography.bodyMedium).map { it.fontFamily })
    }
}
