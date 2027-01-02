package org.uyil.thirukkural

internal fun Enum<*>.toTokenName(): String = name.fold("") { token, letter -> if (letter.isUpperCase() && token.isNotEmpty()) "$token-${letter.lowercase()}" else token + letter.lowercase() }
