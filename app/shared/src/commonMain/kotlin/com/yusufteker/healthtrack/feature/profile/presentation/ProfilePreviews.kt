package com.yusufteker.healthtrack.feature.profile.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yusufteker.healthtrack.HealthTab
import com.yusufteker.healthtrack.app.FoodDashboardSection
import com.yusufteker.healthtrack.app.WeightDashboardSection
import com.yusufteker.healthtrack.app.WorkoutDashboardSection
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.feature.profile.presentation.components.LayoutCustomizationSheetContent
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.NutritionGoal
import com.yusufteker.healthtrack.core.model.RestModeConfig
import com.yusufteker.healthtrack.core.model.RestModeReason
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import com.yusufteker.healthtrack.feature.profile.presentation.components.FeedbackBottomSheetContent
import com.yusufteker.healthtrack.feature.profile.presentation.components.MealPreferencesBottomSheetContent
import com.yusufteker.healthtrack.feature.profile.presentation.components.RestModeBottomSheetContent
import com.yusufteker.healthtrack.theme.AppThemeColor
import com.yusufteker.healthtrack.theme.HealthTrackTheme

private val populatedProfileState = ProfileState(
    userId = 1,
    name = "Yusuf Teker",
    username = "yusufteker",
    weightKg = 72.4,
    targetWeightKg = 70.0,
    heightCm = 178.0,
    age = 26,
    gender = "MALE",
    fitnessGoal = FitnessGoal.BUILD_MUSCLE,
    nutritionGoal = NutritionGoal(
        id = "goal_1",
        userId = 1,
        calories = 2200,
        proteinG = 145.0,
        carbsG = 230.0,
        fatG = 65.0,
        fiberG = 30.0
    ),
    isDarkMode = true,
    themeAccent = AppThemeColor.TEAL,
    latestWeightDate = "06.11.2026"
)

@Preview
@Composable
fun ProfileScreenDarkPreview() {
    HealthTrackTheme(darkTheme = true, themeAccent = AppThemeColor.TEAL) {
        ProfileScreen(
            state = populatedProfileState,
            onIntent = {},
            onBack = {},
            onLogout = {}
        )
    }
}

@Preview
@Composable
fun ProfileScreenLightPreview() {
    HealthTrackTheme(darkTheme = false, themeAccent = AppThemeColor.TEAL) {
        ProfileScreen(
            state = populatedProfileState.copy(isDarkMode = false),
            onIntent = {},
            onBack = {},
            onLogout = {}
        )
    }
}

@Preview
@Composable
fun ProfileScreenEmeraldPreview() {
    HealthTrackTheme(darkTheme = true, themeAccent = AppThemeColor.EMERALD) {
        ProfileScreen(
            state = populatedProfileState.copy(themeAccent = AppThemeColor.EMERALD),
            onIntent = {},
            onBack = {},
            onLogout = {}
        )
    }
}

@Preview
@Composable
fun ProfileScreenEmptyPreview() {
    HealthTrackTheme(darkTheme = true) {
        ProfileScreen(
            state = ProfileState(
                userId = 1,
                name = "",
                username = "yenikullanici",
                weightKg = 0.0,
                targetWeightKg = 0.0,
                heightCm = 0.0,
                age = 0,
                latestWeightDate = null,
                nutritionGoal = NutritionGoal(id = "default", userId = 1),
                isDarkMode = true
            ),
            onIntent = {},
            onBack = {},
            onLogout = {}
        )
    }
}

@Preview
@Composable
fun ProfileScreenEnglishPreview() {
    HealthTrackTheme(darkTheme = true, themeAccent = AppThemeColor.TEAL, language = AppLanguage.EN) {
        ProfileScreen(
            state = populatedProfileState.copy(language = AppLanguage.EN),
            onIntent = {},
            onBack = {},
            onLogout = {}
        )
    }
}

@Preview
@Composable
fun ProfileDevicesAccountDarkPreview() {
    HealthTrackTheme(darkTheme = true, themeAccent = AppThemeColor.TEAL) {
        ProfileScreen(
            state = populatedProfileState,
            onIntent = {},
            onBack = {},
            onLogout = {},
            initialTab = ProfileTab.DEVICES_ACCOUNT
        )
    }
}

@Preview
@Composable
fun ProfileDevicesAccountLightPreview() {
    HealthTrackTheme(darkTheme = false, themeAccent = AppThemeColor.TEAL) {
        ProfileScreen(
            state = populatedProfileState.copy(isDarkMode = false),
            onIntent = {},
            onBack = {},
            onLogout = {},
            initialTab = ProfileTab.DEVICES_ACCOUNT
        )
    }
}

@Preview
@Composable
fun ProfileScreenHuaweiConnectedPreview() {
    HealthTrackTheme(darkTheme = true, themeAccent = AppThemeColor.TEAL) {
        ProfileScreen(
            state = populatedProfileState.copy(
                isHuaweiConnected = true,
                lastHuaweiSyncSummary = "Huawei Health: 2 yeni antrenman eklendi."
            ),
            onIntent = {},
            onBack = {},
            onLogout = {},
            initialTab = ProfileTab.DEVICES_ACCOUNT
        )
    }
}

@Preview
@Composable
fun ProfileNotificationsThemeDarkPreview() {
    HealthTrackTheme(darkTheme = true, themeAccent = AppThemeColor.TEAL) {
        ProfileScreen(
            state = populatedProfileState.copy(
                dailyRecapPopupEnabled = false,
                weeklySummaryPopupEnabled = true,
                widgetReminderEnabled = false,
                workoutDeviceTipEnabled = true,
                weightScaleTipEnabled = false
            ),
            onIntent = {},
            onBack = {},
            onLogout = {},
            initialTab = ProfileTab.NOTIFICATIONS_THEME
        )
    }
}

@Preview
@Composable
fun ProfileNotificationsThemeLightPreview() {
    HealthTrackTheme(darkTheme = false, themeAccent = AppThemeColor.TEAL) {
        ProfileScreen(
            state = populatedProfileState.copy(
                isDarkMode = false,
                dailyRecapPopupEnabled = false,
                weeklySummaryPopupEnabled = true,
                widgetReminderEnabled = true,
                workoutDeviceTipEnabled = false,
                weightScaleTipEnabled = true
            ),
            onIntent = {},
            onBack = {},
            onLogout = {},
            initialTab = ProfileTab.NOTIFICATIONS_THEME
        )
    }
}

@Preview
@Composable
fun RestModeBottomSheetInactiveDarkPreview() {
    HealthTrackTheme(darkTheme = true, themeAccent = AppThemeColor.TEAL) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            RestModeBottomSheetContent(
                config = RestModeConfig(),
                onActivate = { _, _, _ -> },
                onDisable = {},
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun RestModeBottomSheetActiveLightPreview() {
    val today = getTodayIso()
    HealthTrackTheme(darkTheme = false, themeAccent = AppThemeColor.TEAL) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            RestModeBottomSheetContent(
                config = RestModeConfig(
                    isEnabled = true,
                    reason = RestModeReason.VACATION,
                    startDateIso = today,
                    endDateIso = shiftDateIso(today, 4),
                    muteReminders = true
                ),
                onActivate = { _, _, _ -> },
                onDisable = {},
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun MealPreferencesBottomSheetDarkPreview() {
    HealthTrackTheme(darkTheme = true, themeAccent = AppThemeColor.TEAL) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            MealPreferencesBottomSheetContent(
                excludedIngredients = setOf("dairy", "gluten"),
                favoriteIngredients = setOf("chicken", "salad"),
                onToggleExcludedIngredient = {},
                onAddCustomExcludedIngredient = {},
                onToggleFavoriteIngredient = {},
                onAddCustomFavoriteIngredient = {},
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun MealPreferencesBottomSheetLightPreview() {
    HealthTrackTheme(darkTheme = false, themeAccent = AppThemeColor.TEAL) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            MealPreferencesBottomSheetContent(
                excludedIngredients = emptySet(),
                favoriteIngredients = emptySet(),
                onToggleExcludedIngredient = {},
                onAddCustomExcludedIngredient = {},
                onToggleFavoriteIngredient = {},
                onAddCustomFavoriteIngredient = {},
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun LayoutCustomizationSheetDarkPreview() {
    HealthTrackTheme(darkTheme = true, themeAccent = AppThemeColor.OCEAN) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            LayoutCustomizationSheetContent(
                tabOrder = listOf(HealthTab.WORKOUT, HealthTab.FOOD, HealthTab.WEIGHT, HealthTab.CHALLENGE),
                foodSectionOrder = FoodDashboardSection.entries,
                hiddenFoodSections = setOf(FoodDashboardSection.BIO_TELEMETRY),
                workoutSectionOrder = WorkoutDashboardSection.entries,
                hiddenWorkoutSections = emptySet(),
                weightSectionOrder = WeightDashboardSection.entries,
                hiddenWeightSections = emptySet(),
                onMoveTab = { _, _ -> },
                onMoveFoodSection = { _, _ -> },
                onToggleFoodSectionVisibility = {},
                onMoveWorkoutSection = { _, _ -> },
                onToggleWorkoutSectionVisibility = {},
                onMoveWeightSection = { _, _ -> },
                onToggleWeightSectionVisibility = {},
                onResetDefaults = {}
            )
        }
    }
}

@Preview
@Composable
fun LayoutCustomizationSheetLightPreview() {
    HealthTrackTheme(darkTheme = false, themeAccent = AppThemeColor.OCEAN) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            LayoutCustomizationSheetContent(
                tabOrder = HealthTab.entries,
                foodSectionOrder = FoodDashboardSection.entries,
                hiddenFoodSections = emptySet(),
                workoutSectionOrder = WorkoutDashboardSection.entries,
                hiddenWorkoutSections = emptySet(),
                weightSectionOrder = WeightDashboardSection.entries,
                hiddenWeightSections = emptySet(),
                onMoveTab = { _, _ -> },
                onMoveFoodSection = { _, _ -> },
                onToggleFoodSectionVisibility = {},
                onMoveWorkoutSection = { _, _ -> },
                onToggleWorkoutSectionVisibility = {},
                onMoveWeightSection = { _, _ -> },
                onToggleWeightSectionVisibility = {},
                onResetDefaults = {}
            )
        }
    }
}

@Preview
@Composable
fun FeedbackBottomSheetDarkPreview() {
    HealthTrackTheme(darkTheme = true, themeAccent = AppThemeColor.TEAL) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FeedbackBottomSheetContent(
                appVersion = "1.4.2",
                platformName = "Android 35",
                username = "yusufteker",
                isGuest = false,
                onSendEmail = { _, _ -> },
                onCopyEmail = {},
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun FeedbackBottomSheetLightPreview() {
    HealthTrackTheme(darkTheme = false, themeAccent = AppThemeColor.TEAL) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FeedbackBottomSheetContent(
                appVersion = "1.4.2",
                platformName = "iOS 18.2",
                username = "",
                isGuest = true,
                onSendEmail = { _, _ -> },
                onCopyEmail = {},
                onDismiss = {}
            )
        }
    }
}
