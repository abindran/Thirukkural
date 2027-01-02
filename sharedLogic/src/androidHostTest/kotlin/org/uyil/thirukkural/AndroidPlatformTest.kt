package org.uyil.thirukkural

import kotlin.test.Test
import kotlin.test.assertTrue

class AndroidPlatformTest {
    @Test
    fun namesTheAndroidVersion() {
        val name = getPlatform().name

        assertTrue(actual = Regex("""Android \d+""").matches(name), message = name)
    }
}
