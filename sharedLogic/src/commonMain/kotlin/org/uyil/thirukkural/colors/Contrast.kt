package org.uyil.thirukkural.colors

import kotlin.math.pow

private const val LINEAR_LIMIT = 0.04045
private const val LINEAR_DIVISOR = 12.92
private const val GAMMA_OFFSET = 0.055
private const val GAMMA = 2.4
private const val RED_WEIGHT = 0.2126
private const val GREEN_WEIGHT = 0.7152
private const val BLUE_WEIGHT = 0.0722
private const val FLARE = 0.05

private fun linearize(channel: Int): Double {
    val value = channel.toDouble() / MAX_CHANNEL

    return if (value <= LINEAR_LIMIT) value / LINEAR_DIVISOR else ((value + GAMMA_OFFSET) / (1 + GAMMA_OFFSET)).pow(GAMMA)
}

private fun luminance(hex: String): Double {
    val (red, green, blue) = parseHex(hex)

    return RED_WEIGHT * linearize(red) + GREEN_WEIGHT * linearize(green) + BLUE_WEIGHT * linearize(blue)
}

internal fun contrastRatio(first: String, second: String): Double {
    val luminances = listOf(luminance(first), luminance(second))

    return (luminances.max() + FLARE) / (luminances.min() + FLARE)
}
