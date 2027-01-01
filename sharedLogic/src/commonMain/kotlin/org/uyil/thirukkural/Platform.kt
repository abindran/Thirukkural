package org.uyil.thirukkural

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
