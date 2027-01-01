package org.uyil.thirukkural

private class JVMPlatform : Platform {
    override val name: String = "Java ${System.getProperty("java.version")}" // No I18N
}

public actual fun getPlatform(): Platform = JVMPlatform()
