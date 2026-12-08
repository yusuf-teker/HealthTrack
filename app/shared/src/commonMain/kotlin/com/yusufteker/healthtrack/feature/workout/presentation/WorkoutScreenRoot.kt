package com.yusufteker.healthtrack.feature.workout.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yusufteker.healthtrack.app.DashboardLayoutManager
import com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency
import com.yusufteker.healthtrack.core.preferences.ReminderPreferences
import com.yusufteker.healthtrack.core.sync.SmartNotificationAntiSpamPolicy
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.rememberDailyReminderNotifier
import kotlinx.coroutines.Dispatchers
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun WorkoutScreenRoot(
    onOpenPremiumOffer: (() -> Unit)? = null,
    onOpenGuestAuth: (() -> Unit)? = null,
    onOpenDeviceSettings: () -> Unit = {},
    onOpenWorkoutPlanner: () -> Unit = {},
    onShowToast: (String) -> Unit = {},
    viewModel: WorkoutViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    val sectionOrder by DashboardLayoutManager.workoutSectionOrder.collectAsState()
    val hiddenSections by DashboardLayoutManager.hiddenWorkoutSections.collectAsState()
    val dailyReminderNotifier = rememberDailyReminderNotifier()
    val reminderPrefs: ReminderPreferences = koinInject()

    LaunchedEffect(state.reminderFrequency, state.allWorkouts) {
        if (state.reminderFrequency == WorkoutReminderFrequency.OFF) {
            dailyReminderNotifier.cancelEveningWorkoutReminder()
        } else {
            val today = getTodayIso()
            val hasWorkoutToday = state.allWorkouts.any {
                it.date == today && !it.isDailySteps && !it.isDeleted
            }
            dailyReminderNotifier.scheduleEveningWorkoutReminder(
                hour = reminderPrefs.getWorkoutReminderHour(),
                minute = reminderPrefs.getWorkoutReminderMinute(),
                skipToday = hasWorkoutToday,
                minDaysDelay = SmartNotificationAntiSpamPolicy.requiredBackoffDays(
                    reminderPrefs.getIgnoredWorkoutNotificationCount()
                )
            )
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is WorkoutEffect.ShowToast -> onShowToast(effect.message)
            }
        }
    }

    WorkoutScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenPremiumOffer = onOpenPremiumOffer,
        onOpenGuestAuth = onOpenGuestAuth,
        onOpenDeviceSettings = onOpenDeviceSettings,
        onOpenWorkoutPlanner = onOpenWorkoutPlanner,
        sectionOrder = sectionOrder,
        hiddenSections = hiddenSections,
        modifier = modifier
    )
}
