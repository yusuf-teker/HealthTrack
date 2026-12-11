package com.yusufteker.healthtrack.feature.body.presentation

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
fun BodyScreenRoot(
    onClose: () -> Unit,
    viewModel: BodyViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    @Suppress("DEPRECATION")
    BackHandler(enabled = true) {
        viewModel.onIntent(BodyIntent.OnBackPressed)
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                BodyEffect.Close -> onClose()
            }
        }
    }

    BodyScreen(
        state = state,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}
