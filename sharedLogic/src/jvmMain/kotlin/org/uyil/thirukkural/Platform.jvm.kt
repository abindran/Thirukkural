package org.uyil.thirukkural

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}" // No I18N
}

actual fun getPlatform(): Platform = JVMPlatform()
