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

private val values = Regex("""\{\w+\}""")

/** Turns the JSON file of each language into Kotlin, and checks that every language has the same texts as English. */
@CacheableTask
abstract class GenerateTranslations : DefaultTask() {
    /** The JSON files, each named after the BCP 47 code of its language. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val translations: ConfigurableFileCollection

    /** The folder for the Kotlin file. The task empties it first. */
    @get:OutputDirectory
    abstract val output: DirectoryProperty

    /** Writes the Kotlin file, or fails if a language misses a text or has other values in it than English. */
    @TaskAction
    fun generate() {
        val languages = translations.sortedBy { it.name }.associate { it.name to flatten("", JsonSlurper().parse(it, "UTF-8") as Map<*, *>) }
        val english = languages.getValue("en.json")
        val folder = output.get().asFile

        languages.forEach { (name, texts) -> compare(name, texts, english) }
        folder.emptyFolder()
        File(folder, "Translations.kt").writeText(toCode(languages))
    }

    private fun flatten(prefix: String, texts: Map<*, *>): Map<String, String> = texts.entries.flatMap { (key, text) -> if (text is Map<*, *>) flatten("$prefix$key.", text).toList() else listOf("$prefix$key" to "$text") }.toMap()

    private fun compare(name: String, texts: Map<String, String>, english: Map<String, String>) {
        english.forEach { (key, text) ->
            val translation = texts[key].orEmpty()

            check(translation.isNotBlank()) { "$name has no text for $key." }
            check(findValues(translation) == findValues(text)) { "$name does not use the same values as en.json in $key." }
        }
        check(english.keys.containsAll(texts.keys)) { "$name has a text that en.json does not have: ${(texts.keys - english.keys).joinToString()}." }
    }

    private fun findValues(text: String): Set<String> = values.findAll(text).map { it.value }.toSet()

    private fun toCode(languages: Map<String, Map<String, String>>): String = buildString {
        appendLine("package org.uyil.thirukkural.i18n")
        appendLine()
        appendLine("internal val translations: Map<String, Map<String, String>> = mapOf(")
        languages.forEach { (name, texts) ->
            appendLine("    ${name.removeSuffix(".json").toKotlin()} to mapOf(")
            texts.forEach { (key, text) -> appendLine("        ${key.toKotlin()} to ${text.toKotlin()},") }
            appendLine("    ),")
        }
        appendLine(")")
    }
}
