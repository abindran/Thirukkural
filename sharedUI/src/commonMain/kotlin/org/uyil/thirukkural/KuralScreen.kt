package org.uyil.thirukkural

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import org.uyil.thirukkural.i18n.getDictionary
import org.uyil.thirukkural.kurals.Meaning
import org.uyil.thirukkural.kurals.getFirstKural
import org.uyil.thirukkural.layout.Space
import org.uyil.thirukkural.theme.ThirukkuralTheme
import org.uyil.thirukkural.theme.couplet
import org.uyil.thirukkural.theme.coupletLarge
import org.uyil.thirukkural.theme.dp
import org.uyil.thirukkural.viewmodels.KuralState

@Composable
internal fun KuralScreen(state: KuralState, onMeaningChange: (Meaning) -> Unit, topBar: @Composable () -> Unit, bottomBar: @Composable () -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier) {
        val lineStyle = if (maxWidth >= Space.WideWindow.dp) MaterialTheme.typography.coupletLarge else MaterialTheme.typography.couplet
        val scrollState = key(state.kural.number) { rememberScrollState() }

        Scaffold(topBar = { if (hasFixedTopBar()) FixedTopBar(topBar) }, bottomBar = bottomBar, contentWindowInsets = WindowInsets.safeDrawing) { barPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(barPadding)
                    .padding(start = Space.Lg.dp, top = if (hasFixedTopBar()) Space.Lg.dp else Space.Sm.dp, end = Space.Lg.dp, bottom = Space.Xl.dp),
                verticalArrangement = Arrangement.spacedBy(Space.Lg.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!hasFixedTopBar()) topBar()
                KuralContent(state, lineStyle, onMeaningChange)
            }
            StatusBarFade()
        }
    }
}

@Composable
private fun KuralContent(state: KuralState, lineStyle: TextStyle, onMeaningChange: (Meaning) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.widthIn(max = Space.ContentWidth.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.Xl.dp)) {
        state.epochDay?.let { Text(getDictionary().kuralOfTheDayTitle(it).inLanguage(TAMIL), style = MaterialTheme.typography.bodyLarge) }
        KuralPlace(state.kural)
        Couplet(state.kural, lineStyle)
        Meanings(state.kural, state.meaning, onMeaningChange)
    }
}

@Composable
private fun StatusBarFade(modifier: Modifier = Modifier) {
    val page = MaterialTheme.colorScheme.background

    Spacer(modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(Brush.verticalGradient(listOf(page, page, Color.Transparent))))
}

@Preview
@Composable
private fun KuralScreenPreview() {
    ThirukkuralTheme {
        KuralScreen(state = KuralState(getFirstKural(), Meaning.DrewAndLazarus), onMeaningChange = {}, topBar = {}, bottomBar = {})
    }
}
