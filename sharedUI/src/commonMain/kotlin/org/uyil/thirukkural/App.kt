package org.uyil.thirukkural

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import org.uyil.thirukkural.i18n.getDictionary
import org.uyil.thirukkural.kurals.getFirstKural
import org.uyil.thirukkural.theme.ThirukkuralTheme
import thirukkural.sharedui.generated.resources.Res
import thirukkural.sharedui.generated.resources.compose_multiplatform

/** The screen that the Android, iOS, and desktop apps show. */
@Composable
public fun App(modifier: Modifier = Modifier) {
    ThirukkuralTheme {
        GreetingScreen(modifier = modifier)
    }
}

@Composable
internal fun GreetingScreen(modifier: Modifier = Modifier) {
    val dictionary = getDictionary()
    var isGreetingShown by remember { mutableStateOf(false) }
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.safeContentPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Couplet(getFirstKural())
            Button(onClick = { isGreetingShown = !isGreetingShown }) {
                Text(dictionary.greetingButton)
            }
            AnimatedVisibility(isGreetingShown) {
                val greeting = remember { Greeting().greet() }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(painterResource(Res.drawable.compose_multiplatform), null)
                    Text(dictionary.greetingFromCompose(greeting))
                }
            }
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    App()
}
