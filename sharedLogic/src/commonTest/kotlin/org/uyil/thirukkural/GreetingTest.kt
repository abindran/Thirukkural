package org.uyil.thirukkural

import kotlin.test.Test
import kotlin.test.assertEquals

class GreetingTest {

    @Test
    fun greetsThePlatform() {
        assertEquals("Hello, ${getPlatform().name}!", Greeting().greet())
    }
}
