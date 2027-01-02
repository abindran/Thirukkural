package org.uyil.thirukkural.texts

import groovy.json.JsonOutput
import org.gradle.testfixtures.ProjectBuilder
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private const val KURALS = 1330
private const val CHAPTERS = 133

internal class GenerateTextsTest {
    private val folder = createTempDirectory().toFile()
    private val meanings = (1..KURALS).associate { "$it" to "text $it" }
    private val chapters = List(CHAPTERS) { index -> mapOf("chapter" to "chapter $index", "couplets" to (1..10).associate { "${index * 10 + it}" to listOf("first", "second") }) }
    private val parts = listOf(mapOf("part" to "part 1", "sections" to listOf(toSection(1, chapters.take(1)), toSection(2, chapters.drop(1)))))

    @AfterTest
    fun removeTheFolder() {
        assertTrue(folder.deleteRecursively())
    }

    @Test
    fun ordersTextsByNumber() {
        assertEquals(List(KURALS) { """    "text ${it + 1}",""" }, generate("meanings", meanings.toList().reversed().toMap()).texts())
    }

    @Test
    fun keepsSpecialCharacters() {
        assertContains(generate("meanings", meanings + ("477" to """a "b" ${'$'}c \d""")), """    "a \"b\" \${'$'}c \\d",""")
    }

    @Test
    fun putsTheNamesFirst() {
        val lines = generate("couplets", parts).texts()

        assertEquals(CHAPTERS * 23, lines.size)
        assertEquals(listOf("""    "part 1",""", """    "section 1",""", """    "chapter 0",""", """    "first","""), lines.take(4))
        assertEquals(listOf("""    "part 1",""", """    "section 2",""", """    "chapter 1",""", """    "first",""", """    "second","""), lines.subList(23, 28))
    }

    @Test
    fun keepsBothLinesOfEachCouplet() {
        val lines = generate("letters", (1..KURALS).associate { "$it" to listOf("first $it", "second $it") }).texts()

        assertEquals(KURALS * 2, lines.size)
        assertEquals(listOf("""    "first 2",""", """    "second 2","""), lines.subList(2, 4))
    }

    @Test
    fun namesTheMissingText() {
        assertEquals("meanings.json has no text for couplet 477.", refuse("meanings", meanings - "477"))
        assertEquals("meanings.json has no text for couplet 477.", refuse("meanings", meanings + ("477" to " ")))
        assertEquals("couplets.json has no text for couplet 1321.", refuse("couplets", toParts(chapters.dropLast(1))))
    }

    @Test
    fun namesTheMissingName() {
        assertEquals("couplets.json has no chapter for couplet 1.", refuse("couplets", toParts(listOf(chapters.first() - "chapter") + chapters.drop(1))))
        assertEquals("couplets.json has no section for couplet 1.", refuse("couplets", listOf(mapOf("part" to "part 1", "sections" to listOf(mapOf("chapters" to chapters))))))
        assertEquals("couplets.json has no part for couplet 1.", refuse("couplets", listOf(mapOf("sections" to listOf(toSection(1, chapters))))))
    }

    @Test
    fun refusesATextTooMany() {
        assertEquals("meanings.json has a text for a couplet that does not exist.", refuse("meanings", meanings + ("1331" to "text")))
        assertEquals("couplets.json has a text for a couplet that does not exist.", refuse("couplets", toParts(chapters + chapters.first())))
    }

    @Test
    fun refusesACoupletWithOneLine() {
        val broken = mapOf("chapter" to "chapter", "couplets" to (1..10).associate { "$it" to listOf("first") })

        assertEquals("couplets.json does not have two lines for couplet 1.", refuse("couplets", toParts(listOf(broken) + chapters.drop(1))))
    }

    @Test
    fun removesTheCodeOfARemovedText() {
        assertTrue(generate("old", meanings).isNotEmpty())
        assertTrue(generate("new", meanings).isNotEmpty())
        assertEquals(listOf("new.kt"), File(folder, "code").list()?.toList())
    }

    private fun toSection(number: Int, chapters: List<Any>): Map<String, Any> = mapOf("section" to "section $number", "chapters" to chapters)

    private fun toParts(chapters: List<Any>): List<Any> = listOf(mapOf("part" to "part 1", "sections" to listOf(toSection(1, chapters))))

    private fun refuse(name: String, content: Any): String? = assertFailsWith<IllegalStateException> { generate(name, content) }.message

    private fun generate(name: String, content: Any): String {
        val text = File(folder, "$name.json").apply { writeText(JsonOutput.toJson(content)) }
        val task = ProjectBuilder.builder().withProjectDir(folder).build().tasks.register("generateTexts", GenerateTexts::class.java) {
            texts.from(text)
            output.set(File(folder, "code"))
        }

        task.get().generate()

        return File(folder, "code/$name.kt").readText()
    }
}

private fun String.texts(): List<String> = lines().filter { it.startsWith("    ") }
