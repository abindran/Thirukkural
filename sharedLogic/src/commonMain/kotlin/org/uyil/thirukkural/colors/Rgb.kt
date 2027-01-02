package org.uyil.thirukkural.colors

import kotlin.math.roundToInt

internal const val MAX_CHANNEL = 255
private const val HEX_DIGITS_PER_CHANNEL = 2
private const val PERCENT = 100.0

internal data class Rgb(val red: Int, val green: Int, val blue: Int)

internal fun parseHex(hex: String): Rgb {
    val (red, green, blue) = hex.removePrefix("#").chunked(HEX_DIGITS_PER_CHANNEL).map { it.hexToInt() }

    return Rgb(red, green, blue)
}

internal fun Rgb.toHex(): String = listOf(red, green, blue).joinToString(separator = "", prefix = "#") { it.toUByte().toHexString() }

internal fun Rgb.mixedWith(other: Rgb, percent: Int): Rgb {
    fun mix(from: Int, to: Int): Int = ((to - from) * (percent / PERCENT) + from).roundToInt()

    return Rgb(red = mix(from = red, to = other.red), green = mix(from = green, to = other.green), blue = mix(from = blue, to = other.blue))
}
