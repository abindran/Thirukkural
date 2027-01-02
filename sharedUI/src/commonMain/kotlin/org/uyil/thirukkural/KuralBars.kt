package org.uyil.thirukkural

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.uyil.thirukkural.i18n.getDictionary
import org.uyil.thirukkural.layout.Space
import org.uyil.thirukkural.theme.dp
import thirukkural.sharedui.generated.resources.Res
import thirukkural.sharedui.generated.resources.chevron_left_24px
import thirukkural.sharedui.generated.resources.chevron_right_24px

@Composable
internal fun OpenKuralOfTheDay(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
        TextButton(onClick = onClick) { Text(getDictionary().kuralOfTheDayButton.inLanguage(TAMIL)) }
    }
}

@Composable
internal fun CloseKuralOfTheDay(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopStart) {
        TextButton(onClick = onClick) {
            ButtonIcon(Res.drawable.chevron_left_24px)
            Text(getDictionary().kuralOfTheDayBack, modifier = Modifier.padding(start = Space.Sm.dp))
        }
    }
}

/** Says whether the actions at the top stay in place while the screen scrolls. On a phone they scroll too, because the couplet needs the space. */
internal expect fun hasFixedTopBar(): Boolean

/** Keeps [actions] at the top of the window while the content below scrolls. */
@Composable
internal fun FixedTopBar(actions: @Composable () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.background) {
        Column {
            Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)).padding(horizontal = Space.Lg.dp, vertical = Space.Sm.dp)) { actions() }
            HorizontalDivider()
        }
    }
}

/** The buttons at the bottom of the window. A button is missing when its function is `null`. */
@Composable
internal fun KuralNavigation(onPrevious: (() -> Unit)?, onNext: (() -> Unit)?, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.background) {
        Box(contentAlignment = Alignment.TopCenter) {
            HorizontalDivider()
            Row(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                    .padding(horizontal = Space.Lg.dp, vertical = Space.Sm.dp)
                    .widthIn(max = Space.ContentWidth.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Space.Sm.dp),
            ) {
                onPrevious?.let { PreviousButton(it) }
                Spacer(Modifier.weight(1f))
                onNext?.let { NextButton(it) }
            }
        }
    }
}

@Composable
private fun PreviousButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick = onClick, modifier = modifier) {
        ButtonIcon(Res.drawable.chevron_left_24px)
        Text(getDictionary().kuralPrevious, modifier = Modifier.padding(start = Space.Sm.dp))
    }
}

@Composable
private fun NextButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick = onClick, modifier = modifier) {
        Text(getDictionary().kuralNext, modifier = Modifier.padding(end = Space.Sm.dp))
        ButtonIcon(Res.drawable.chevron_right_24px)
    }
}

@Composable
private fun ButtonIcon(icon: DrawableResource, modifier: Modifier = Modifier) {
    Icon(painterResource(icon), null, modifier = modifier.size(ButtonDefaults.IconSize))
}
