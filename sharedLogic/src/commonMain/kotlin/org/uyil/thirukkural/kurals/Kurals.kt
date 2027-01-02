package org.uyil.thirukkural.kurals

import kotlin.js.JsExport

internal const val KURAL_COUNT = 1330
internal const val KURALS_IN_CHAPTER = 10

private const val DAY_STEP = 617
private const val NAMES = 3

private val kurals = couplets.chunked(NAMES + KURALS_IN_CHAPTER * 2).flatMapIndexed { chapterIndex, lines ->
    val (part, section, chapter) = lines

    List(KURALS_IN_CHAPTER) { index ->
        Kural(number = chapterIndex * KURALS_IN_CHAPTER + index + 1, part = part, section = section, chapter = chapter, firstLine = lines[NAMES + index * 2], secondLine = lines[NAMES + index * 2 + 1])
    }
}

/** Returns the couplet that the Thirukkural begins with. */
@JsExport
public fun getFirstKural(): Kural = kurals.first()

/** Returns the couplet with this [number], or `null` if there is none, such as before the first and after the last. */
@JsExport
public fun getKural(number: Int): Kural? = kurals.getOrNull(number - 1)

/** Returns the couplet of a day, which is the same in every app. [epochDay] counts the days from 1 January 1970 to the date on the reader's device. Each couplet has its turn before any comes again, because the step between two days shares no divisor with the number of couplets. */
@JsExport
public fun getKuralOfTheDay(epochDay: Int): Kural = kurals[(epochDay.toLong() * DAY_STEP).mod(kurals.size)]
