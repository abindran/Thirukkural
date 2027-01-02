package org.uyil.thirukkural

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.uyil.thirukkural.i18n.getDictionary
import org.uyil.thirukkural.reading.createStorage
import org.uyil.thirukkural.viewmodels.KuralViewModel

fun main() {
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = getDictionary().appName,
        ) {
            val viewModel = viewModel { KuralViewModel(createStorage()) }

            KuralMenuBar(viewModel)
            App(viewModel)
        }
    }
}

@Composable
private fun FrameWindowScope.KuralMenuBar(viewModel: KuralViewModel) {
    val dictionary = getDictionary()
    val state by viewModel.state.collectAsStateWithLifecycle()

    MenuBar {
        Menu(dictionary.kuralMenu) {
            Item(text = dictionary.kuralNext, enabled = state.next != null, shortcut = KeyShortcut(Key.DirectionRight), onClick = viewModel::showNext)
            Item(text = dictionary.kuralPrevious, enabled = state.previous != null, shortcut = KeyShortcut(Key.DirectionLeft), onClick = viewModel::showPrevious)
            Separator()
            Item(text = dictionary.kuralOfTheDayButton, enabled = state.epochDay == null, onClick = viewModel::openKuralOfTheDay)
            Item(text = dictionary.kuralOfTheDayBack, enabled = state.epochDay != null, onClick = viewModel::closeKuralOfTheDay)
        }
    }
}
