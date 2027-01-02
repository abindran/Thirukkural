package org.uyil.thirukkural.reading

import platform.Foundation.NSTimeZone
import platform.Foundation.NSUserDefaults
import platform.Foundation.localTimeZone
import platform.Foundation.secondsFromGMT
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Clock

class IosReadingTest {
    private val suite = "thirukkural-test"

    @BeforeTest
    @AfterTest
    fun removeTheValues() {
        NSUserDefaults.standardUserDefaults.removePersistentDomainForName(suite)
    }

    @Test
    fun savesAValue() {
        assertNull(UserDefaultsStorage(NSUserDefaults(suiteName = suite)).read("kural"))
        UserDefaultsStorage(NSUserDefaults(suiteName = suite)).write("kural", "7")

        assertEquals("7", UserDefaultsStorage(NSUserDefaults(suiteName = suite)).read("kural"))
    }

    @Test
    fun readsTheOffsetOfTheDevice() {
        assertEquals(NSTimeZone.localTimeZone.secondsFromGMT.toInt(), getUtcOffset(Clock.System.now().epochSeconds))
    }
}
