package org.uyil.thirukkural.colors

private const val LABEL_CONTRAST = 4.5
private const val TEXT_CONTRAST = 7.0
private const val BASE_SHADE = 5
private const val WHITE = "#ffffff"
private const val BLACK = "#000000"

internal class Accent(seed: String, isDark: Boolean) {
    private val shades = generateShades(seed, isDark)
    private val pages = getNeutrals(isDark).let { listOf(it.background, it.surface) }

    val softBackground = shades.first()
    val main = findReadableShade(LABEL_CONTRAST, pages)
    val label = if (contrastRatio(first = main, second = WHITE) >= LABEL_CONTRAST) WHITE else BLACK
    val text = findReadableShade(TEXT_CONTRAST, pages + softBackground)

    private fun findReadableShade(minimumContrast: Double, backgrounds: List<String>): String = shades.drop(BASE_SHADE).first { shade -> backgrounds.all { contrastRatio(first = shade, second = it) >= minimumContrast } }
}
