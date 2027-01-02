package org.uyil.thirukkural.i18n

import org.uyil.thirukkural.kurals.KURALS_IN_CHAPTER
import org.uyil.thirukkural.kurals.KURAL_COUNT
import org.uyil.thirukkural.kurals.Meaning
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

internal class TextDictionary(private val texts: Map<String, String>) : Dictionary {
    override val appName: String by texts
    override val greetingButton: String by texts
    override val browserUnknown: String by texts
    override val kuralNext: String by texts
    override val kuralPrevious: String by texts
    override val kuralMenu: String by texts
    override val kuralOfTheDayButton: String by texts
    override val kuralOfTheDayBack: String by texts
    override val meaningsTitle: String by texts

    override fun greetingHello(name: String): String = fill("greetingHello", "name" to name) // No I18N

    override fun greetingFromReact(greeting: String): String = fill("greetingFromReact", "greeting" to greeting) // No I18N

    override fun kuralNumber(number: Int): String = fill("kuralNumber", "number" to number, "count" to KURAL_COUNT) // No I18N

    override fun kuralNumberInChapter(number: Int): String = fill("kuralNumberInChapter", "number" to number, "count" to KURALS_IN_CHAPTER) // No I18N

    override fun kuralOfTheDayTitle(epochDay: Int): String {
        val (_, month, day) = Instant.fromEpochSeconds(epochDay.days.inWholeSeconds).toString().substringBefore('T').split('-').map { it.toInt() }

        return fill("kuralOfTheDayTitle", "day" to day, "month" to texts.getValue("month.$month")) // No I18N
    }

    override fun meaningName(meaning: Meaning): String = texts.getValue("meaningName.${meaning.name}") // No I18N

    override fun meaningAuthors(meaning: Meaning): String = texts.getValue("meaningAuthors.${meaning.name}") // No I18N

    private fun fill(key: String, vararg values: Pair<String, Any>): String = values.fold(texts.getValue(key)) { text, (name, value) -> text.replace(oldValue = "{$name}", newValue = value.toString()) }
}
