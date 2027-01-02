package org.uyil.thirukkural.i18n

import org.uyil.thirukkural.kurals.Meaning
import kotlin.js.JsExport

/** The texts around the meanings of a couplet. */
@JsExport
public interface MeaningDictionary {
    /** The title above the switch between the meanings of a couplet. */
    public val meaningsTitle: String

    /** The short name of [meaning] in the switch between the meanings of a couplet. */
    public fun meaningName(meaning: Meaning): String

    /** The full names of the people who wrote [meaning], below its text. */
    public fun meaningAuthors(meaning: Meaning): String
}
