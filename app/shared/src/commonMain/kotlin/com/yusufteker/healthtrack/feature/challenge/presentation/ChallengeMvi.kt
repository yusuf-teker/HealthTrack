package com.yusufteker.healthtrack.feature.challenge.presentation

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.*

enum class ChallengeTabSection(val titleTr: String, val titleEn: String) {
    ACTIVE("Aktif", "Active"),
    CHAMPIONS("Şampiyonlar", "Champions");

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)
}

data class ChallengeCreateFormState(
    val mode: ChallengeMode = ChallengeMode.COOP,
    val title: String = "",
    val type: ChallengeType = ChallengeType.WORKOUT_DAYS,
    val targetDaysPerWeek: Int = 3,
    val minWorkoutMinutes: Int = 20,
    val customMinutesInput: String = "20",
    val calorieTolerancePercent: Int = 5,
    val coopGoalType: CoopGoalType = CoopGoalType.CALORIES_BURNED,
    val coopTargetInput: String = "25000",
    val rewardEmoji: String = "✈️",
    val rewardTitle: String = "",
    val penaltyTitle: String = "",
    val durationPreset: ChallengeDurationPreset = ChallengeDurationPreset.ONE_MONTH,
    val customWeeksInput: String = "4",
    val selectedFriendIds: Set<Int> = emptySet(),
    val friendSearchQuery: String = "",
    val note: String = ""
) {
    val effectiveDurationWeeks: Int
        get() = if (durationPreset == ChallengeDurationPreset.CUSTOM) {
            customWeeksInput.toIntOrNull()?.coerceIn(1, 52) ?: 1
        } else {
            durationPreset.weeks
        }

    val effectiveMinMinutes: Int
        get() = customMinutesInput.toIntOrNull()?.coerceIn(5, 300) ?: minWorkoutMinutes

    val effectiveCoopTarget: Int
        get() = coopTargetInput.toIntOrNull()?.coerceIn(0, 10_000_000) ?: 0
}

data class ChallengeState(
    val userId: Int = 0,
    val isGuest: Boolean = false,
    val selectedSection: ChallengeTabSection = ChallengeTabSection.ACTIVE,
    val overview: ChallengesOverviewResponseDto? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,

    // Detail Sheet
    val selectedDetail: ChallengeDetailDto? = null,
    val isLoadingDetail: Boolean = false,
    val detailError: String? = null,
    val isNudging: Boolean = false,
    val isLeavingChallenge: Boolean = false,
    val isClaimingReward: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val uploadingPhotoDate: String? = null,
    val nudgeUnlockAtByChallengeId: Map<String, Long> = emptyMap(),

    // Create Sheet
    val isCreateSheetOpen: Boolean = false,
    val form: ChallengeCreateFormState = ChallengeCreateFormState(),
    val friends: List<FriendUserDto> = emptyList(),
    val isLoadingFriends: Boolean = false,
    val isSubmittingCreate: Boolean = false,
    val createError: String? = null,

    // Per-challenge pending actions (accept / decline / cancel)
    val pendingActionChallengeIds: Set<String> = emptySet()
)

sealed interface ChallengeIntent {
    data class OnSectionSelected(val section: ChallengeTabSection) : ChallengeIntent
    data object OnRefresh : ChallengeIntent

    // Create flow
    data class OnOpenCreateSheet(
        val preselectedFriendId: Int? = null,
        val presetMode: ChallengeMode? = null,
        val presetCoopGoalType: CoopGoalType? = null,
        val presetCoopTarget: Int? = null,
        val presetType: ChallengeType? = null,
        val presetDays: Int? = null,
        val presetMinutes: Int? = null,
        val presetTolerance: Int? = null,
        val presetWeeks: Int? = null
    ) : ChallengeIntent
    data object OnDismissCreateSheet : ChallengeIntent
    data class OnModeSelected(val mode: ChallengeMode) : ChallengeIntent
    data class OnCoopGoalTypeSelected(val goalType: CoopGoalType) : ChallengeIntent
    data class OnCoopTargetChanged(val raw: String) : ChallengeIntent
    data class OnRewardEmojiSelected(val emoji: String) : ChallengeIntent
    data class OnRewardTitleChanged(val title: String) : ChallengeIntent
    data class OnPenaltyTitleChanged(val penalty: String) : ChallengeIntent
    data class OnTitleChanged(val title: String) : ChallengeIntent
    data class OnTypeSelected(val type: ChallengeType) : ChallengeIntent
    data class OnTargetDaysSelected(val days: Int) : ChallengeIntent
    data class OnMinMinutesSelected(val minutes: Int) : ChallengeIntent
    data class OnCustomMinutesChanged(val raw: String) : ChallengeIntent
    data class OnCalorieToleranceSelected(val percent: Int) : ChallengeIntent
    data class OnDurationPresetSelected(val preset: ChallengeDurationPreset) : ChallengeIntent
    data class OnCustomWeeksChanged(val raw: String) : ChallengeIntent
    data class OnFriendSearchQueryChanged(val query: String) : ChallengeIntent
    data class OnToggleFriendSelection(val friendUserId: Int) : ChallengeIntent
    data class OnNoteChanged(val note: String) : ChallengeIntent
    data object OnSubmitCreate : ChallengeIntent

    // Invite & Detail actions
    data class OnRespondInvite(val challengeId: String, val accept: Boolean) : ChallengeIntent
    data class OnOpenDetail(val challengeId: String) : ChallengeIntent
    data object OnDismissDetail : ChallengeIntent
    data class OnLeaveOrCancelChallenge(val challengeId: String) : ChallengeIntent
    data class OnNudgeChallenge(val challengeId: String) : ChallengeIntent
    data class OnClaimReward(val challengeId: String) : ChallengeIntent
    data class OnUploadChallengePhoto(
        val challengeId: String,
        val date: String,
        val imageBase64: String
    ) : ChallengeIntent

    data object OnDismissInfoMessage : ChallengeIntent
    data object OnDismissErrorMessage : ChallengeIntent
}
