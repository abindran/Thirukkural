package org.uyil.thirukkural.i18n

import org.uyil.thirukkural.kurals.Meaning
import kotlin.js.JsExport

/** The texts of the screen that shows a couplet. */
@JsExport
public interface KuralDictionary {
    /** The button that goes to the next couplet. */
    public val kuralNext: String

    /** The button that goes back to the previous couplet. */
    public val kuralPrevious: String

    /** The menu of the desktop app with the actions for a couplet. */
    public val kuralMenu: String

    /** The button that opens the couplet of the day. */
    public val kuralOfTheDayButton: String

    /** The button that leaves the couplet of the day and returns to the place where the reader stopped. */
    public val kuralOfTheDayBack: String

    /** Says which couplet of the whole work is shown. [number] counts from 1. */
    public fun kuralNumber(number: Int): String

    /** The heading above the couplet of the day, with its date without the year. [epochDay] counts the days from 1 January 1970. */
    public fun kuralOfTheDayTitle(epochDay: Int): String

    /** The short name of [meaning] in the switch between the meanings of a couplet. */
    public fun meaningName(meaning: Meaning): String

    /** The full names of the people who wrote [meaning], below its text. */
    public fun meaningAuthors(meaning: Meaning): String
}
