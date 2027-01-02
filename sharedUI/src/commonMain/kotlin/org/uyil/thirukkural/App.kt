package org.uyil.thirukkural

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import org.uyil.thirukkural.theme.ThirukkuralTheme
import org.uyil.thirukkural.viewmodels.KuralViewModel

/** The screen that the Android, iOS, and desktop apps show. [viewModel] holds its state. */
@Composable
public fun App(viewModel: KuralViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isReading = state.epochDay == null

    LifecycleResumeEffect(viewModel) {
        viewModel.updateKuralOfTheDay()
        onPauseOrDispose {}
    }
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), isBackEnabled = !isReading, onBackCompleted = viewModel::closeKuralOfTheDay)

    ThirukkuralTheme {
        KuralScreen(
            state = state,
            onMeaningChange = viewModel::showMeaning,
            topBar = { if (isReading) OpenKuralOfTheDay(viewModel::openKuralOfTheDay) else CloseKuralOfTheDay(viewModel::closeKuralOfTheDay) },
            bottomBar = { if (isReading) KuralNavigation(onPrevious = state.previous?.let { viewModel::showPrevious }, onNext = state.next?.let { viewModel::showNext }) },
            modifier = modifier,
        )
    }
}
