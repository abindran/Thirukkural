package org.uyil.thirukkural.viewmodels

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.uyil.thirukkural.kurals.Kural
import org.uyil.thirukkural.kurals.Meaning
import org.uyil.thirukkural.reading.Bookmark
import org.uyil.thirukkural.reading.Storage
import org.uyil.thirukkural.reading.getEpochDay

/** Holds the state of the screen with a couplet, and saves the place and the meaning of the reader in [storage]. [getToday] returns the date on the device. */
public class KuralViewModel(storage: Storage, private val getToday: () -> Int = ::getEpochDay) : ViewModel() {
    private val bookmark = Bookmark(storage)
    private val mutableState = MutableStateFlow(KuralState(bookmark.kural, bookmark.meaning))

    /** What the screen shows now. */
    public val state: StateFlow<KuralState> = mutableState.asStateFlow()

    /** Goes to the next couplet, if there is one. */
    public fun showNext() {
        state.value.next?.let(::moveTo)
    }

    /** Goes to the previous couplet, if there is one. */
    public fun showPrevious() {
        state.value.previous?.let(::moveTo)
    }

    /** Shows [meaning] for this and every other couplet. */
    public fun showMeaning(meaning: Meaning) {
        bookmark.meaning = meaning
        mutableState.update { it.copy(meaning = meaning) }
    }

    /** Opens the couplet of the day and keeps the place of the reader. */
    public fun openKuralOfTheDay() {
        mutableState.update { it.copy(epochDay = getToday()) }
    }

    /** Returns from the couplet of the day to the place where the reader stopped. */
    public fun closeKuralOfTheDay() {
        mutableState.update { it.copy(epochDay = null) }
    }

    /** Replaces an open couplet of the day after a new day began. Call it when the reader returns to the app. */
    public fun updateKuralOfTheDay() {
        if (state.value.epochDay != null) openKuralOfTheDay()
    }

    private fun moveTo(kural: Kural) {
        bookmark.kural = kural
        mutableState.update { it.copy(place = kural) }
    }
}
