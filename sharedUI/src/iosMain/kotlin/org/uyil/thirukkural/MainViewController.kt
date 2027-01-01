package org.uyil.thirukkural

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Creates the view controller that shows [App] in the iOS app. */
public fun mainViewController(): UIViewController = ComposeUIViewController { App() }
