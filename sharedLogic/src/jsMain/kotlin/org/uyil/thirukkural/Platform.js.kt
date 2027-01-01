package org.uyil.thirukkural

import org.uyil.thirukkural.i18n.getDictionary
import web.navigator.navigator

private class JsPlatform : Platform {
    private val userAgent = navigator.userAgent
    private val browserList = listOf("Chrome", "Firefox", "Safari", "Edge") // No I18N

    override val name: String = userAgent.findAnyOf(browserList, ignoreCase = true)
        ?.let { (startIndex) -> userAgent.substring(startIndex).substringBefore(" ") }
        ?: getDictionary().browserUnknown
}

public actual fun getPlatform(): Platform = JsPlatform()
