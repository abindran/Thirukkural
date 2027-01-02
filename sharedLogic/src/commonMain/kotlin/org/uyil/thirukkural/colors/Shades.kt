package org.uyil.thirukkural.colors

import kotlin.math.roundToInt

private const val LIGHTER_SHADES = 5
private const val DARKER_SHADES = 4
private const val HUE_STEP = 2
private const val LIGHTER_SATURATION_STEP = 0.16
private const val DARKER_SATURATION_STEP = 0.05
private const val LIGHTER_VALUE_STEP = 0.05
private const val DARKER_VALUE_STEP = 0.15
private const val MINIMUM_SATURATION = 0.06
private const val PALEST_MAXIMUM_SATURATION = 0.1
private const val HUNDREDTHS = 100.0
private const val DARK_BASE = "#141414"

private val coolHues = 60..240
private val darkMixes = listOf(7 to 15, 6 to 25, 5 to 30, 5 to 45, 5 to 65, 5 to 85, 4 to 90, 3 to 95, 2 to 97, 1 to 98)

private fun roundToHundredths(value: Double): Double = (value * HUNDREDTHS).roundToInt() / HUNDREDTHS

private fun Hsv.lighter(steps: Int): Hsv {
    val maximumSaturation = if (steps == LIGHTER_SHADES) PALEST_MAXIMUM_SATURATION else 1.0

    return Hsv(
        hue = if (hue in coolHues) hue - HUE_STEP * steps else hue + HUE_STEP * steps,
        saturation = roundToHundredths((saturation - LIGHTER_SATURATION_STEP * steps).coerceIn(minimumValue = MINIMUM_SATURATION, maximumValue = maximumSaturation)),
        value = roundToHundredths((value + LIGHTER_VALUE_STEP * steps).coerceAtMost(1.0)),
    )
}

private fun Hsv.darker(steps: Int): Hsv {
    val addedSaturation = if (steps == DARKER_SHADES) LIGHTER_SATURATION_STEP else DARKER_SATURATION_STEP * steps

    return Hsv(
        hue = if (hue in coolHues) hue + HUE_STEP * steps else hue - HUE_STEP * steps,
        saturation = roundToHundredths((saturation + addedSaturation).coerceAtMost(1.0)),
        value = roundToHundredths((value - DARKER_VALUE_STEP * steps).coerceAtLeast(0.0)),
    )
}

internal fun generateShades(seed: String, isDark: Boolean): List<String> {
    val base = parseHex(seed)
    val hsv = base.toHsv()
    val lighter = (LIGHTER_SHADES downTo 1).map { hsv.lighter(it).toRgb() }
    val darker = (1..DARKER_SHADES).map { hsv.darker(it).toRgb() }
    val shades = lighter + base + darker

    return if (isDark) darkMixes.map { (index, percent) -> parseHex(DARK_BASE).mixedWith(shades[index], percent).toHex() } else shades.map { it.toHex() }
}
