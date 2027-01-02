package org.uyil.thirukkural.viewmodels

import org.uyil.thirukkural.kurals.Kural
import org.uyil.thirukkural.kurals.Meaning
import org.uyil.thirukkural.kurals.getKural
import org.uyil.thirukkural.kurals.getKuralOfTheDay

/** What the screen with a couplet shows. [place] is the couplet where the reader stopped, and [meaning] the one that they chose. [epochDay] is the date of the couplet of the day while it is open, and otherwise `null`. */
public data class KuralState(public val place: Kural, public val meaning: Meaning, public val epochDay: Int? = null) {
    /** The couplet on the screen. */
    public val kural: Kural
        get() = epochDay?.let(::getKuralOfTheDay) ?: place

    /** The couplet after this one, or `null` after the last and for the couplet of the day. */
    public val next: Kural?
        get() = if (epochDay == null) getKural(place.number + 1) else null

    /** The couplet before this one, or `null` before the first and for the couplet of the day. */
    public val previous: Kural?
        get() = if (epochDay == null) getKural(place.number - 1) else null
}
