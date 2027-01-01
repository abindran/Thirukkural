package org.uyil.thirukkural.i18n

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DictionaryTest {

    @Test
    fun everyLanguageHasItsOwnCode() {
        val codes = Language.entries.map { it.code }

        assertEquals(codes.distinct(), codes)
    }

    @Test
    fun everyLanguageFillsInEveryText() {
        Language.entries.map { getDictionary(it) }.forEach { dictionary ->
            assertTrue(dictionary.appName.isNotBlank())
            assertTrue(dictionary.greetingButton.isNotBlank())
            assertTrue(dictionary.browserUnknown.isNotBlank())
            assertContains(dictionary.greetingHello("Kotlin"), "Kotlin")
            assertContains(dictionary.greetingFromCompose("Hi"), "Hi")
            assertContains(dictionary.greetingFromReact("Hi"), "Hi")
        }
    }

    @Test
    fun usesEnglishByDefault() {
        assertEquals(getDictionary(Language.English), getDictionary())
    }
}
