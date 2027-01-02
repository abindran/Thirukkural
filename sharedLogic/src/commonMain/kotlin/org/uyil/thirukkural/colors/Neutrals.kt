package org.uyil.thirukkural.colors

internal data class Neutrals(val background: String, val surface: String, val text: String, val textSecondary: String, val border: String)

private val lightNeutrals = Neutrals(background = "#fbf7f0", surface = "#fffdf9", text = "#241c15", textSecondary = "#5f5347", border = "#dcd2c4")
private val darkNeutrals = Neutrals(background = "#14100c", surface = "#1e1915", text = "#ede3d6", textSecondary = "#b5a899", border = "#4a4037")

internal fun getNeutrals(isDark: Boolean): Neutrals = if (isDark) darkNeutrals else lightNeutrals
