package org.uyil.thirukkural.theme

import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.FontStyle

private const val TAMIL_LETTER = 'அ'

internal actual fun hasTamilSystemFont(): Boolean = FontMgr.default.hasTamilFont()

internal fun FontMgr.hasTamilFont(): Boolean = matchFamilyStyleCharacter(familyName = null, style = FontStyle.NORMAL, bcp47 = arrayOf("ta"), character = TAMIL_LETTER.code)?.use { true } ?: false // No I18N
