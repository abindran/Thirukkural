package org.uyil.thirukkural.theme

import org.jetbrains.skia.paragraph.TypefaceFontProvider
import kotlin.test.Test
import kotlin.test.assertFalse

class JvmTamilFontTest {
    @Test
    fun noticesThatNoFontHasTamil() {
        TypefaceFontProvider().use { assertFalse(it.hasTamilFont()) }
    }
}
