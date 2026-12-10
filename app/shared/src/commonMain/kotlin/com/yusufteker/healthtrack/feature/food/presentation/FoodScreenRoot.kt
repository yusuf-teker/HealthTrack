package com.yusufteker.healthtrack.feature.food.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yusufteker.healthtrack.app.DashboardLayoutManager
import kotlinx.coroutines.Dispatchers
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FoodScreenRoot(
    onNavigateToWeight: (() -> Unit)? = null,
    onOpenMealPlanner: (() -> Unit)? = null,
    onOpenPremiumOffer: (() -> Unit)? = null,
    onOpenGuestAuth: (() -> Unit)? = null,
    onShowToast: (String) -> Unit = {},
    photoScanTrigger: Int = 0,
    onConsumePhotoScanTrigger: () -> Unit = {},
    viewModel: FoodViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    val sectionOrder by DashboardLayoutManager.foodSectionOrder.collectAsState()
    val hiddenSections by DashboardLayoutManager.hiddenFoodSections.collectAsState()

    LaunchedEffect(photoScanTrigger) {
        if (photoScanTrigger > 0) {
            onConsumePhotoScanTrigger()
            viewModel.onIntent(FoodIntent.OnOpenPhotoScanSheet(FoodScanTarget.MEAL_PHOTO))
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is FoodEffect.ShowToast -> onShowToast(effect.message)
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onIntent(FoodIntent.OnRefreshBioTelemetry)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    FoodScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onNavigateToWeight = onNavigateToWeight,
        onOpenMealPlanner = onOpenMealPlanner,
        onOpenPremiumOffer = onOpenPremiumOffer,
        onOpenGuestAuth = onOpenGuestAuth,
        sectionOrder = sectionOrder,
        hiddenSections = hiddenSections,
        modifier = modifier
    )
}
