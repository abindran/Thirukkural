package org.uyil.thirukkural

import kotlin.test.Test
import kotlin.test.assertTrue

class JsPlatformTest {
    @Test
    fun namesTheBrowserAndItsVersion() {
        val name = getPlatform().name

        assertTrue(actual = Regex("""Chrome/\d+(\.\d+)+""").matches(name), message = name)
    }
}
