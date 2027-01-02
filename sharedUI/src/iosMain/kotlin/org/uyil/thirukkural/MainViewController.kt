package org.uyil.thirukkural

import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.viewmodel.compose.viewModel
import org.uyil.thirukkural.reading.createStorage
import org.uyil.thirukkural.viewmodels.KuralViewModel
import platform.UIKit.UIViewController

/** Creates the view controller that shows [App] in the iOS app. */
public fun mainViewController(): UIViewController = ComposeUIViewController { App(viewModel { KuralViewModel(createStorage()) }) }
