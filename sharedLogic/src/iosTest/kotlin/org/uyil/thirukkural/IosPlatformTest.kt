package org.uyil.thirukkural

import kotlin.test.Test
import kotlin.test.assertTrue

class IosPlatformTest {
    @Test
    fun namesTheIosVersion() {
        val name = getPlatform().name

        assertTrue(actual = Regex("""iOS \d+(\.\d+)+""").matches(name), message = name)
    }
}
