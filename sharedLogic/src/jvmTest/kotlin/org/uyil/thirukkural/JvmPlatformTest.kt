package org.uyil.thirukkural

import kotlin.test.Test
import kotlin.test.assertTrue

class JvmPlatformTest {
    @Test
    fun namesTheJavaVersion() {
        val name = getPlatform().name

        assertTrue(actual = name.startsWith("Java ${Runtime.version().feature()}"), message = name)
    }
}
