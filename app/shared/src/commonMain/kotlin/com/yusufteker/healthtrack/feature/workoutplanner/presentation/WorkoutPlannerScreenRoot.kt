package com.yusufteker.healthtrack.feature.workoutplanner.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun WorkoutPlannerScreenRoot(
    onClose: () -> Unit,
    onShowToast: (String) -> Unit = {},
    viewModel: WorkoutPlannerViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    @Suppress("DEPRECATION")
    BackHandler(enabled = true) {
        viewModel.onIntent(WorkoutPlannerIntent.OnBackPressed)
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                WorkoutPlannerEffect.ClosePlanner -> onClose()
                is WorkoutPlannerEffect.ShowToast -> onShowToast(effect.message)
            }
        }
    }

    WorkoutPlannerScreen(
        state = state,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}
