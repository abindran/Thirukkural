package org.uyil.thirukkural

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class GreetingTest {
    @Test
    fun greetsWithTheNameOfAPlatform() {
        val platform = object : Platform {
            override val name = "Test 1"
        }

        assertEquals(expected = "Hello, Test 1!", actual = createGreeting(platform))
    }

    @Test
    fun greetsTheCurrentPlatform() {
        assertContains(charSequence = Greeting().greet(), other = getPlatform().name)
    }
}
