package com.yusufteker.healthtrack.feature.mealplanner.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yusufteker.healthtrack.core.utils.rememberExternalAppLauncher
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MealPlannerScreenRoot(
    onClose: () -> Unit,
    onOpenPremium: ((offerType: String?) -> Unit)? = null,
    onShowToast: (String) -> Unit = {},
    viewModel: MealPlannerViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val appLauncher = rememberExternalAppLauncher()

    @Suppress("DEPRECATION")
    BackHandler(enabled = true) {
        viewModel.onIntent(MealPlannerIntent.OnBackPressed)
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                MealPlannerEffect.ClosePlanner -> onClose()
                is MealPlannerEffect.ShowToast -> onShowToast(effect.message)
                is MealPlannerEffect.OpenPremium -> onOpenPremium?.invoke(effect.offerType)
            }
        }
    }

    MealPlannerScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onSendGroceryToPlanora = {
            viewModel.onIntent(MealPlannerIntent.OnSendGroceryToPlanora(appLauncher))
        },
        onShowToast = onShowToast,
        hasPremiumUpgradeFlow = onOpenPremium != null,
        modifier = modifier
    )
}
