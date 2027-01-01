package org.uyil.thirukkural

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.uyil.thirukkural.i18n.getDictionary

fun main() {
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = getDictionary().appName,
        ) {
            App()
        }
    }
}
