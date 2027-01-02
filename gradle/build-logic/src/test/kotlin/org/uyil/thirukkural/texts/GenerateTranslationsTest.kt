package org.uyil.thirukkural.texts

import groovy.json.JsonOutput
import org.gradle.testfixtures.ProjectBuilder
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

internal class GenerateTranslationsTest {
    private val folder = createTempDirectory().toFile()
    private val english = mapOf("next" to "Next", "hello" to "Hello, {name}!", "months" to mapOf("1" to "January"))

    @AfterTest
    fun removeTheFolder() {
        assertTrue(folder.deleteRecursively())
    }

    @Test
    fun keepsTheTextsOfEachLanguage() {
        val code = generate("en" to english, "ta" to mapOf("next" to """N "x"""", "hello" to "{name}!", "months" to mapOf("1" to "J")))

        assertEquals(
            listOf(""""en" to mapOf(""", """"next" to "Next",""", """"hello" to "Hello, {name}!",""", """"months.1" to "January",""", "),", """"ta" to mapOf(""", """"next" to "N \"x\"",""", """"hello" to "{name}!",""", """"months.1" to "J",""", "),"),
            code.lines().filter { it.startsWith("    ") }.map { it.trim() },
        )
    }

    @Test
    fun namesTheMissingText() {
        assertEquals("ta.json has no text for months.1.", refuse(english - "months"))
        assertEquals("ta.json has no text for next.", refuse(english + ("next" to " ")))
    }

    @Test
    fun refusesATextThatEnglishLacks() {
        assertEquals("ta.json has a text that en.json does not have: back.", refuse(english + ("back" to "Back")))
    }

    @Test
    fun refusesOtherValues() {
        assertEquals("ta.json does not use the same values as en.json in hello.", refuse(english + ("hello" to "Hello, {nam}!")))
    }

    private fun refuse(tamil: Map<String, Any>): String? = assertFailsWith<IllegalStateException> { generate("en" to english, "ta" to tamil) }.message

    private fun generate(vararg languages: Pair<String, Map<String, Any>>): String {
        val files = languages.map { (code, texts) -> File(folder, "$code.json").apply { writeText(JsonOutput.toJson(texts)) } }
        val task = ProjectBuilder.builder().withProjectDir(folder).build().tasks.register("generateTranslations", GenerateTranslations::class.java) {
            translations.from(files)
            output.set(File(folder, "code"))
        }

        task.get().generate()

        return File(folder, "code/Translations.kt").readText()
    }
}
