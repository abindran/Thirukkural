package org.uyil.thirukkural

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import org.uyil.thirukkural.layout.Space
import org.uyil.thirukkural.theme.ThirukkuralTheme
import org.uyil.thirukkural.theme.couplet
import org.uyil.thirukkural.theme.coupletLarge
import org.uyil.thirukkural.theme.dp
import org.uyil.thirukkural.theme.enterTransition
import org.uyil.thirukkural.theme.exitTransition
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
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(contentAlignment = Alignment.TopCenter) {
            val lineStyle = if (maxWidth >= Space.WideWindow.dp) MaterialTheme.typography.coupletLarge else MaterialTheme.typography.couplet

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .safeDrawingPadding()
                    .padding(horizontal = Space.Lg.dp, vertical = Space.Xl.dp)
                    .widthIn(max = Space.ContentWidth.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Space.Xl.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Couplet(getFirstKural(), lineStyle)
                GreetingButton()
            }
        }
    }
}

@Composable
private fun GreetingButton(modifier: Modifier = Modifier) {
    val dictionary = getDictionary()
    var isGreetingShown by remember { mutableStateOf(false) }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Button(onClick = { isGreetingShown = !isGreetingShown }) {
            Text(dictionary.greetingButton)
        }
        AnimatedVisibility(isGreetingShown, enter = enterTransition, exit = exitTransition) {
            val greeting = remember { Greeting().greet() }
            Column(
                modifier = Modifier.padding(top = Space.Lg.dp),
                verticalArrangement = Arrangement.spacedBy(Space.Md.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(painterResource(Res.drawable.compose_multiplatform), null)
                Text(dictionary.greetingFromCompose(greeting))
            }
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    App()
}
