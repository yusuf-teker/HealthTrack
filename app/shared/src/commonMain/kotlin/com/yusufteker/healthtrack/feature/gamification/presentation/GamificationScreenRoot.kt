package com.yusufteker.healthtrack.feature.gamification.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun GamificationScreenRoot(
    initialSection: GamificationSection = GamificationSection.OVERVIEW,
    onBack: () -> Unit,
    onStartChallenge: ((Int) -> Unit)? = null,
    onShowToast: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: GamificationViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)

    LaunchedEffect(initialSection) {
        viewModel.setInitialSection(initialSection)
    }

    LaunchedEffect(state.infoMessage) {
        state.infoMessage?.let {
            onShowToast(it)
            viewModel.onIntent(GamificationIntent.OnDismissInfoMessage)
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            onShowToast(it)
            viewModel.onIntent(GamificationIntent.OnDismissErrorMessage)
        }
    }

    GamificationScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        onStartChallenge = onStartChallenge,
        modifier = modifier
    )
}

