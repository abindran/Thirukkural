package org.uyil.thirukkural.colors

import kotlin.math.roundToInt

private const val DEGREES = 360
private const val DEGREES_PER_SECTOR = 60
private const val GREEN_SECTOR = 2
private const val BLUE_SECTOR = 4
private const val YELLOW_TO_GREEN = 1
private const val GREEN_TO_CYAN = 2
private const val CYAN_TO_BLUE = 3
private const val BLUE_TO_MAGENTA = 4

internal data class Hsv(val hue: Int, val saturation: Double, val value: Double)

internal fun Rgb.toHsv(): Hsv {
    val channels = listOf(red, green, blue)
    val highest = channels.max()
    val range = (highest - channels.min()).toDouble()
    val sector = when (highest) {
        red -> (green - blue) / range
        green -> (blue - red) / range + GREEN_SECTOR
        else -> (red - green) / range + BLUE_SECTOR
    }

    return Hsv(hue = (sector * DEGREES_PER_SECTOR).roundToInt().mod(DEGREES), saturation = range / highest, value = highest.toDouble() / MAX_CHANNEL)
}

internal fun Hsv.toRgb(): Rgb {
    val wrappedHue = hue.mod(DEGREES)
    val sector = wrappedHue / DEGREES_PER_SECTOR
    val position = (wrappedHue % DEGREES_PER_SECTOR).toDouble() / DEGREES_PER_SECTOR
    val highest = toChannel(value)
    val lowest = toChannel(value * (1 - saturation))
    val falling = toChannel(value * (1 - saturation * position))
    val rising = toChannel(value * (1 - saturation * (1 - position)))

    return when (sector) {
        0 -> Rgb(red = highest, green = rising, blue = lowest)
        YELLOW_TO_GREEN -> Rgb(red = falling, green = highest, blue = lowest)
        GREEN_TO_CYAN -> Rgb(red = lowest, green = highest, blue = rising)
        CYAN_TO_BLUE -> Rgb(red = lowest, green = falling, blue = highest)
        BLUE_TO_MAGENTA -> Rgb(red = rising, green = lowest, blue = highest)
        else -> Rgb(red = highest, green = lowest, blue = falling)
    }
}

private fun toChannel(fraction: Double): Int = (fraction * MAX_CHANNEL).roundToInt()
