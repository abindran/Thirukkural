package org.uyil.thirukkural.typography

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val MINIMUM_LINE_HEIGHT = 1.4

class TextRoleTest {
    @Test
    fun everyLineHasRoomForTamil() {
        TextRole.entries.forEach { assertTrue(it.lineHeight >= MINIMUM_LINE_HEIGHT, "$it is too tight") }
    }

    @Test
    fun onlySomeTextHasItsOwnFont() {
        assertEquals(listOf(TextRole.Couplet, TextRole.CoupletLarge, TextRole.Title), TextRole.entries.filter { it.fontFamily != null })
    }

    @Test
    fun namesTokensAfterTheirRole() {
        assertEquals(listOf("couplet", "couplet-large", "title", "body", "caption"), TextRole.entries.map { it.tokenName })
    }
}
