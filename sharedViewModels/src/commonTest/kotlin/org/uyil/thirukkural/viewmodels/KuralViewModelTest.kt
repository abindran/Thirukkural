package org.uyil.thirukkural.viewmodels

import org.uyil.thirukkural.kurals.Meaning
import org.uyil.thirukkural.kurals.getKuralOfTheDay
import org.uyil.thirukkural.reading.Storage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class KuralViewModelTest {
    private val storage = object : Storage {
        val values = mutableMapOf<String, String>()

        override fun read(key: String): String? = values[key]

        override fun write(key: String, value: String) {
            values[key] = value
        }
    }
    private var today = 20_820
    private val viewModel = KuralViewModel(storage) { today }

    @Test
    fun movesAndSavesThePlace() {
        viewModel.showNext()
        viewModel.showNext()
        viewModel.showPrevious()

        assertEquals(2, viewModel.state.value.kural.number)
        assertEquals(2, KuralViewModel(storage).state.value.kural.number)
    }

    @Test
    fun staysAtTheEnds() {
        viewModel.showPrevious()
        assertEquals(1, viewModel.state.value.kural.number)

        repeat(1400) { viewModel.showNext() }
        assertEquals(1330, viewModel.state.value.kural.number)
    }

    @Test
    fun savesTheMeaning() {
        viewModel.showMeaning(Meaning.Karunanidhi)

        assertEquals(Meaning.Karunanidhi, viewModel.state.value.meaning)
        assertEquals(Meaning.Karunanidhi, KuralViewModel(storage).state.value.meaning)
    }

    @Test
    fun keepsThePlaceForTheDay() {
        viewModel.showNext()
        viewModel.openKuralOfTheDay()

        assertEquals(getKuralOfTheDay(today), viewModel.state.value.kural)
        assertNull(viewModel.state.value.next)
        assertNull(viewModel.state.value.previous)
        assertEquals(2, KuralViewModel(storage).state.value.kural.number)

        viewModel.closeKuralOfTheDay()
        assertEquals(2, viewModel.state.value.kural.number)
    }

    @Test
    fun followsANewDay() {
        viewModel.openKuralOfTheDay()
        today++
        viewModel.updateKuralOfTheDay()
        assertEquals(getKuralOfTheDay(today), viewModel.state.value.kural)

        viewModel.closeKuralOfTheDay()
        viewModel.updateKuralOfTheDay()
        assertNull(viewModel.state.value.epochDay)
    }
}
