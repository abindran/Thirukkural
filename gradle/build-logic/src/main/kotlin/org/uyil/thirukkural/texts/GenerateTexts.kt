package org.uyil.thirukkural.texts

import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File

private const val KURALS = 1330
private const val KURALS_IN_CHAPTER = 10

/** Turns each JSON file with the couplets or texts about them into a Kotlin list, so that the apps read no files. */
@CacheableTask
abstract class GenerateTexts : DefaultTask() {
    /** The JSON files. `couplets.json` has the parts with their sections and chapters, and every other file has one text, or two lines, for each couplet. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val texts: ConfigurableFileCollection

    /** The folder for the Kotlin files. The task empties it first. */
    @get:OutputDirectory
    abstract val output: DirectoryProperty

    /** Writes the Kotlin files, or fails if a file does not have exactly one text for each couplet. */
    @TaskAction
    fun generate() {
        val folder = output.get().asFile

        folder.emptyFolder()
        texts.forEach { file -> File(folder, "${file.nameWithoutExtension}.kt").writeText(toCode(file)) }
    }

    private fun toCode(file: File): String {
        val content = JsonSlurper().parse(file, "UTF-8")
        val list = if (content is List<*>) readChapters(file.name, content) else readTexts(file.name, content, 1..KURALS).flatMapIndexed { index, text -> if (text is List<*>) readLines(file.name, text, index + 1) else listOf("$text") }

        return buildString {
            appendLine("package org.uyil.thirukkural.kurals")
            appendLine()
            appendLine("internal val ${file.nameWithoutExtension}: List<String> = listOf(")
            list.forEach { text -> appendLine("    ${text.toKotlin()},") }
            appendLine(")")
        }
    }

    private fun readChapters(name: String, parts: List<*>): List<String> {
        val chapters = parts.maps().flatMap { part -> part["sections"].maps().flatMap { section -> section["chapters"].maps().map { chapter -> part + section + chapter } } }
        val count = KURALS / KURALS_IN_CHAPTER
        val lines = List(count) { index ->
            val chapter = chapters.getOrNull(index)
            val first = index * KURALS_IN_CHAPTER + 1
            val couplets = readTexts(name, chapter?.get("couplets"), first until first + KURALS_IN_CHAPTER)

            listOf("part", "section", "chapter").map { key -> checkNotNull(chapter?.get(key)?.toString()) { "$name has no $key for couplet $first." } } + couplets.flatMapIndexed { place, couplet -> readLines(name, couplet, first + place) }
        }

        check(chapters.size == count) { "$name has a text for a couplet that does not exist." }

        return lines.flatten()
    }

    private fun readLines(name: String, couplet: Any, number: Int): List<String> {
        val lines = (couplet as? List<*>).orEmpty().map { "$it" }

        check(lines.size == 2) { "$name does not have two lines for couplet $number." }

        return lines
    }

    private fun readTexts(name: String, content: Any?, numbers: IntRange): List<Any> {
        val texts = (content as? Map<*, *>).orEmpty()
        val list = numbers.map { number -> checkNotNull(texts["$number"]?.takeUnless { "$it".isBlank() }) { "$name has no text for couplet $number." } }

        check(texts.size == list.size) { "$name has a text for a couplet that does not exist." }

        return list
    }
}

private fun Any?.maps(): List<Map<*, *>> = (this as? List<*>).orEmpty().filterIsInstance<Map<*, *>>()
