package com.yusufteker.healthtrack.feature.profile.presentation

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.DeviceHealthSnapshot
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.FollowRequestItemDto
import com.yusufteker.healthtrack.core.model.FriendHealthProfileDto
import com.yusufteker.healthtrack.core.model.FriendUserDto
import com.yusufteker.healthtrack.core.model.NutritionGoal
import com.yusufteker.healthtrack.core.model.RestModeConfig
import com.yusufteker.healthtrack.core.model.RestModeReason
import com.yusufteker.healthtrack.core.model.WeightReminderFrequency
import com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency
import com.yusufteker.healthtrack.core.model.calculateProteinTarget
import com.yusufteker.healthtrack.core.network.HealthAiQuotaDto
import com.yusufteker.healthtrack.theme.AppThemeColor

data class ProfileState(
    val userId: Int = 0,
    val isGuest: Boolean = false,
    val name: String = "",
    val username: String = "",
    val profileImageUrl: String? = null,
    val weightKg: Double = 72.0,
    val latestBodyFatPercent: Double? = null,
    val targetWeightKg: Double = 70.0,
    val heightCm: Double = 175.0,
    val age: Int = 26,
    val gender: String = "MALE", // "MALE" or "FEMALE"
    val fitnessGoal: FitnessGoal = FitnessGoal.MAINTAIN,
    val nutritionGoal: NutritionGoal = NutritionGoal(id = "default", userId = 0),
    val workoutReminderFrequency: WorkoutReminderFrequency = WorkoutReminderFrequency.SMART_CADENCE,
    val weightReminderFrequency: WeightReminderFrequency = WeightReminderFrequency.EVERY_3_DAYS,
    val weightReminderHour: Int = 8,
    val weightReminderMinute: Int = 0,
    val foodReminderEnabled: Boolean = true,
    val dailyRecapPopupEnabled: Boolean = true,
    val weeklySummaryPopupEnabled: Boolean = true,
    val widgetReminderEnabled: Boolean = true,
    val workoutDeviceTipEnabled: Boolean = true,
    val weightScaleTipEnabled: Boolean = true,
    val isAutoDeviceSyncEnabled: Boolean = true,
    val hasConnectedDevice: Boolean = false,
    val isHuaweiConnected: Boolean = false,
    val isHuaweiNeedsReauth: Boolean = false,
    val isHuaweiBusy: Boolean = false,
    val lastHuaweiSyncSummary: String? = null,
    val isDarkMode: Boolean = true,
    val themeAccent: AppThemeColor = AppThemeColor.OCEAN,
    val language: AppLanguage = LocalizationManager.currentLanguage,
    val isPremium: Boolean = false,
    val premiumUntil: String? = null,
    val customGeminiApiKey: String = "",
    val aiQuota: HealthAiQuotaDto? = null,
    val latestWeightDate: String? = null,
    val isSaving: Boolean = false,
    val isSyncing: Boolean = false,
    val isDeviceSyncing: Boolean = false,
    val isDeletingAccount: Boolean = false,
    val streakDays: Int = 0,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val followers: List<FriendUserDto> = emptyList(),
    val following: List<FriendUserDto> = emptyList(),
    val followRequests: List<FollowRequestItemDto> = emptyList(),
    val isLoadingSocial: Boolean = false,
    val isUploadingProfileImage: Boolean = false,
    val friendSearchQuery: String = "",
    val searchResults: List<FriendUserDto> = emptyList(),
    val isSearchingFriends: Boolean = false,
    val pendingActionUserIds: Set<Int> = emptySet(),
    val mutedWorkoutFriendIds: Set<Int> = emptySet(),
    val selectedFriendProfile: FriendUserDto? = null,
    val selectedFriendHealthProfile: FriendHealthProfileDto? = null,
    val isLoadingFriendProfile: Boolean = false,
    val friendProfileError: String? = null,
    val lastDeviceSyncSummary: String? = null,
    val restModeConfig: RestModeConfig = RestModeConfig(),
    val excludedIngredients: Set<String> = emptySet(),
    val favoriteIngredients: Set<String> = emptySet(),
    val infoMessage: String? = null,
    val errorMessage: String? = null
) {
    val targetProteinG: Double
        get() = calculateProteinTarget(weightKg, fitnessGoal, latestBodyFatPercent)

    val bmi: Double
        get() {
            val hM = heightCm / 100.0
            return if (hM > 0 && weightKg > 0) {
                kotlin.math.round((weightKg / (hM * hM)) * 10) / 10.0
            } else 0.0
        }

    val bmiCategory: String
        get() = localizedBmiCategory(LocalizationManager.currentLanguage)

    fun localizedBmiCategory(language: AppLanguage = this.language): String = when {
        bmi <= 0.0 -> "-"
        bmi < 18.5 -> trEn("Zayıf", "Underweight", language)
        bmi < 25.0 -> trEn("İdeal / Sağlıklı", "Healthy / Normal", language)
        bmi < 30.0 -> trEn("Fazla Kilolu", "Overweight", language)
        else -> trEn("Obezite", "Obese", language)
    }
}

sealed interface ProfileIntent {
    data class OnWeightChanged(val weight: Double) : ProfileIntent
    data class OnTargetWeightChanged(val target: Double) : ProfileIntent
    data class OnHeightChanged(val height: Double) : ProfileIntent
    data class OnAgeChanged(val age: Int) : ProfileIntent
    data class OnGenderChanged(val gender: String) : ProfileIntent
    data class OnFitnessGoalChanged(val goal: FitnessGoal) : ProfileIntent
    data class OnSaveNutritionGoal(val goal: NutritionGoal, val fitnessGoal: FitnessGoal) : ProfileIntent
    data class OnWorkoutReminderFrequencyChanged(val frequency: WorkoutReminderFrequency) : ProfileIntent
    data class OnWeightReminderFrequencyChanged(val frequency: WeightReminderFrequency) : ProfileIntent
    data class OnWeightReminderSettingsChanged(
        val frequency: WeightReminderFrequency,
        val hour: Int,
        val minute: Int
    ) : ProfileIntent
    data class OnFoodReminderChanged(val enabled: Boolean) : ProfileIntent
    data class OnDailyRecapPopupEnabledChanged(val enabled: Boolean) : ProfileIntent
    data class OnWeeklySummaryPopupEnabledChanged(val enabled: Boolean) : ProfileIntent
    data class OnWidgetReminderEnabledChanged(val enabled: Boolean) : ProfileIntent
    data class OnWorkoutDeviceTipEnabledChanged(val enabled: Boolean) : ProfileIntent
    data class OnWeightScaleTipEnabledChanged(val enabled: Boolean) : ProfileIntent
    data class OnAutoDeviceSyncChanged(val enabled: Boolean) : ProfileIntent
    data class OnThemeModeChanged(val isDark: Boolean) : ProfileIntent
    data class OnThemeAccentChanged(val accent: AppThemeColor) : ProfileIntent
    data class OnLanguageChanged(val language: AppLanguage) : ProfileIntent
    data class OnSaveCustomGeminiApiKey(val apiKey: String) : ProfileIntent
    data object OnClearCustomGeminiApiKey : ProfileIntent
    data object OnSyncClicked : ProfileIntent
    data object OnDeviceSyncStarted : ProfileIntent
    data class OnDeviceSnapshotReceived(val result: Result<DeviceHealthSnapshot>) : ProfileIntent
    data object OnConnectHuaweiClicked : ProfileIntent
    data object OnSyncHuaweiClicked : ProfileIntent
    data object OnDisconnectHuaweiClicked : ProfileIntent
    data class OnHuaweiOAuthCallback(val status: String, val reason: String? = null) : ProfileIntent
    data object OnRefreshHuaweiStatus : ProfileIntent
    data object OnLogoutClicked : ProfileIntent
    data object OnDeleteAccountConfirmed : ProfileIntent
    data object OnSaveProfileClicked : ProfileIntent
    data object OnScreenAppeared : ProfileIntent
    data class OnUploadProfileImage(val imageBytes: ByteArray) : ProfileIntent
    data object OnRefreshSocial : ProfileIntent
    data class OnFriendSearchQueryChanged(val query: String) : ProfileIntent
    data class OnToggleFollowUser(val userId: Int) : ProfileIntent
    data class OnRemoveFollower(val userId: Int) : ProfileIntent
    data class OnToggleFriendWorkoutTracking(val friendUserId: Int) : ProfileIntent
    data class OnSelectFriendProfile(val user: FriendUserDto?) : ProfileIntent
    data class OnAcceptFollowRequest(val requestId: Int) : ProfileIntent
    data class OnRejectFollowRequest(val requestId: Int) : ProfileIntent
    data class OnActivateRestMode(
        val reason: RestModeReason,
        val durationDays: Int?,
        val muteReminders: Boolean
    ) : ProfileIntent
    data object OnDisableRestMode : ProfileIntent
    data class OnToggleExcludedIngredient(val keyOrText: String) : ProfileIntent
    data class OnAddCustomExcludedIngredient(val rawText: String) : ProfileIntent
    data class OnToggleFavoriteIngredient(val keyOrText: String) : ProfileIntent
    data class OnAddCustomFavoriteIngredient(val rawText: String) : ProfileIntent
    data object OnDismissInfoMessage : ProfileIntent
    data object OnDismissErrorMessage : ProfileIntent
}

sealed interface ProfileEffect {
    data class ShowToast(val message: String) : ProfileEffect
    data class OpenExternalUrl(val url: String) : ProfileEffect
    data object NavigateBack : ProfileEffect
    data object LoggedOut : ProfileEffect
}

