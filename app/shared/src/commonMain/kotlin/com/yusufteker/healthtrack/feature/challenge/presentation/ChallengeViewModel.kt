package com.yusufteker.healthtrack.feature.challenge.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.*
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.network.formatActionableApiError
import com.yusufteker.healthtrack.core.sync.ChallengeRepository
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChallengeViewModel(
    private val challengeRepository: ChallengeRepository,
    private val apiClient: HealthApiClient,
    private val tokenStorage: TokenStorage
) : ViewModel() {

    private val _state = MutableStateFlow(ChallengeState())
    val state: StateFlow<ChallengeState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            challengeRepository.overview.collect { dto ->
                _state.update { current ->
                    val mergedCooldowns = current.nudgeUnlockAtByChallengeId.toMutableMap()
                    dto?.activeChallenges.orEmpty().forEach { ch ->
                        val resolved = resolveAndPersistNudgeUnlockAt(ch)
                        if (resolved != null) {
                            mergedCooldowns[ch.id] = resolved
                        } else {
                            mergedCooldowns.remove(ch.id)
                        }
                    }
                    current.copy(
                        overview = dto,
                        nudgeUnlockAtByChallengeId = mergedCooldowns
                    )
                }
            }
        }
        viewModelScope.launch {
            tokenStorage.sessionFlow.collectLatest { session ->
                _state.update {
                    it.copy(
                        userId = session.userId,
                        isGuest = session.isGuest
                    )
                }
                if (session.isAuthenticated && !session.isGuest && session.userId > 0) {
                    refreshOverview(force = true, showMainLoader = _state.value.overview == null)
                }
            }
        }
    }

    fun openCreateWithFriend(friendUserId: Int) {
        onIntent(ChallengeIntent.OnOpenCreateSheet(preselectedFriendId = friendUserId))
    }

    fun openDetailById(challengeId: String) {
        onIntent(ChallengeIntent.OnOpenDetail(challengeId))
    }

    fun onIntent(intent: ChallengeIntent) {
        when (intent) {
            is ChallengeIntent.OnSectionSelected -> {
                _state.update { it.copy(selectedSection = intent.section) }
            }
            is ChallengeIntent.OnRefresh -> {
                refreshOverview(force = true, showMainLoader = false)
            }
            is ChallengeIntent.OnOpenCreateSheet -> {
                val baseForm = ChallengeCreateFormState(
                    type = intent.presetType ?: ChallengeType.WORKOUT_DAYS,
                    targetDaysPerWeek = intent.presetDays ?: 3,
                    minWorkoutMinutes = intent.presetMinutes ?: 20,
                    customMinutesInput = (intent.presetMinutes ?: 20).toString(),
                    calorieTolerancePercent = intent.presetTolerance ?: 5,
                    durationPreset = when (intent.presetWeeks) {
                        1 -> ChallengeDurationPreset.ONE_WEEK
                        4 -> ChallengeDurationPreset.ONE_MONTH
                        12 -> ChallengeDurationPreset.THREE_MONTHS
                        52 -> ChallengeDurationPreset.ONE_YEAR
                        null -> ChallengeDurationPreset.ONE_MONTH
                        else -> ChallengeDurationPreset.CUSTOM
                    },
                    customWeeksInput = (intent.presetWeeks ?: 4).toString(),
                    selectedFriendIds = intent.preselectedFriendId?.let { setOf(it) } ?: emptySet()
                )
                _state.update {
                    it.copy(
                        isCreateSheetOpen = true,
                        form = baseForm,
                        createError = null
                    )
                }
                loadFriendsIfNeeded()
            }
            is ChallengeIntent.OnDismissCreateSheet -> {
                _state.update { it.copy(isCreateSheetOpen = false, createError = null) }
            }
            is ChallengeIntent.OnTitleChanged -> {
                _state.update { it.copy(form = it.form.copy(title = intent.title.take(120)), createError = null) }
            }
            is ChallengeIntent.OnTypeSelected -> {
                _state.update {
                    val defaultDays = if (intent.type == ChallengeType.CALORIE_LIMIT && it.form.targetDaysPerWeek == 3) 5 else it.form.targetDaysPerWeek
                    it.copy(
                        form = it.form.copy(type = intent.type, targetDaysPerWeek = defaultDays),
                        createError = null
                    )
                }
            }
            is ChallengeIntent.OnTargetDaysSelected -> {
                _state.update {
                    it.copy(
                        form = it.form.copy(targetDaysPerWeek = intent.days.coerceIn(1, 7)),
                        createError = null
                    )
                }
            }
            is ChallengeIntent.OnMinMinutesSelected -> {
                val safe = intent.minutes.coerceIn(5, 300)
                _state.update {
                    it.copy(
                        form = it.form.copy(minWorkoutMinutes = safe, customMinutesInput = safe.toString()),
                        createError = null
                    )
                }
            }
            is ChallengeIntent.OnCustomMinutesChanged -> {
                val digitsOnly = intent.raw.filter { ch -> ch.isDigit() }.take(3)
                val parsed = digitsOnly.toIntOrNull()?.coerceIn(5, 300)
                _state.update {
                    it.copy(
                        form = it.form.copy(
                            customMinutesInput = digitsOnly,
                            minWorkoutMinutes = parsed ?: it.form.minWorkoutMinutes
                        ),
                        createError = null
                    )
                }
            }
            is ChallengeIntent.OnCalorieToleranceSelected -> {
                _state.update {
                    it.copy(
                        form = it.form.copy(calorieTolerancePercent = intent.percent.coerceIn(0, 25)),
                        createError = null
                    )
                }
            }
            is ChallengeIntent.OnDurationPresetSelected -> {
                _state.update {
                    val weeksStr = if (intent.preset == ChallengeDurationPreset.CUSTOM) {
                        it.form.customWeeksInput
                    } else {
                        intent.preset.weeks.toString()
                    }
                    it.copy(
                        form = it.form.copy(durationPreset = intent.preset, customWeeksInput = weeksStr),
                        createError = null
                    )
                }
            }
            is ChallengeIntent.OnCustomWeeksChanged -> {
                val digitsOnly = intent.raw.filter { ch -> ch.isDigit() }.take(2)
                _state.update {
                    it.copy(
                        form = it.form.copy(customWeeksInput = digitsOnly),
                        createError = null
                    )
                }
            }
            is ChallengeIntent.OnFriendSearchQueryChanged -> {
                _state.update { it.copy(form = it.form.copy(friendSearchQuery = intent.query)) }
            }
            is ChallengeIntent.OnToggleFriendSelection -> {
                _state.update { st ->
                    val current = st.form.selectedFriendIds
                    val next = if (current.contains(intent.friendUserId)) {
                        current - intent.friendUserId
                    } else if (current.size >= 10) {
                        current
                    } else {
                        current + intent.friendUserId
                    }
                    st.copy(form = st.form.copy(selectedFriendIds = next), createError = null)
                }
            }
            is ChallengeIntent.OnNoteChanged -> {
                _state.update { it.copy(form = it.form.copy(note = intent.note.take(250))) }
            }
            is ChallengeIntent.OnSubmitCreate -> submitCreateChallenge()
            is ChallengeIntent.OnRespondInvite -> respondToInvite(intent.challengeId, intent.accept)
            is ChallengeIntent.OnOpenDetail -> openDetail(intent.challengeId)
            is ChallengeIntent.OnDismissDetail -> {
                _state.update { it.copy(selectedDetail = null, detailError = null, isLoadingDetail = false) }
            }
            is ChallengeIntent.OnLeaveOrCancelChallenge -> leaveOrCancel(intent.challengeId)
            is ChallengeIntent.OnNudgeChallenge -> nudgeChallenge(intent.challengeId)
            is ChallengeIntent.OnDismissInfoMessage -> _state.update { it.copy(infoMessage = null) }
            is ChallengeIntent.OnDismissErrorMessage -> _state.update { it.copy(errorMessage = null) }
        }
    }

    private fun refreshOverview(force: Boolean, showMainLoader: Boolean) {
        if (_state.value.isGuest || !tokenStorage.isLoggedIn()) return
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = showMainLoader,
                    isRefreshing = !showMainLoader,
                    errorMessage = null
                )
            }
            challengeRepository.refresh(force = force)
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            errorMessage = formatActionableApiError(
                                error = err,
                                operationTr = "Challenge verileri yüklenemedi",
                                operationEn = "Could not load challenges"
                            )
                        )
                    }
                }
            _state.update { it.copy(isLoading = false, isRefreshing = false) }
        }
    }

    private fun loadFriendsIfNeeded() {
        if (_state.value.isLoadingFriends) return
        viewModelScope.launch {
            _state.update { it.copy(isLoadingFriends = true) }
            val myId = _state.value.userId
            runCatching {
                coroutineScope {
                    val followersDef = async { apiClient.getFollowers().getOrDefault(emptyList()) }
                    val followingDef = async { apiClient.getFollowing().getOrDefault(emptyList()) }
                    val merged = (followingDef.await() + followersDef.await())
                        .filter { it.id != myId }
                        .distinctBy { it.id }
                        .sortedBy { it.name.lowercase() }
                    merged
                }
            }.onSuccess { list ->
                _state.update { it.copy(friends = list, isLoadingFriends = false) }
            }.onFailure {
                _state.update { it.copy(isLoadingFriends = false) }
            }
        }
    }

    private fun submitCreateChallenge() {
        val form = _state.value.form
        if (_state.value.isSubmittingCreate) return
        if (form.selectedFriendIds.isEmpty()) {
            _state.update {
                it.copy(createError = trEn("En az 1 arkadaş seçmelisin.", "Please select at least 1 friend."))
            }
            return
        }
        val weeks = form.effectiveDurationWeeks
        if (weeks !in 1..52) {
            _state.update {
                it.copy(createError = trEn("Süre 1 ile 52 hafta arasında olmalı.", "Duration must be 1 to 52 weeks."))
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSubmittingCreate = true, createError = null) }
            val req = CreateChallengeRequestDto(
                title = form.title.trim(),
                type = form.type.id,
                targetDaysPerWeek = form.targetDaysPerWeek,
                minWorkoutMinutes = form.effectiveMinMinutes,
                calorieTolerancePercent = form.calorieTolerancePercent,
                durationWeeks = weeks,
                inviteeUserIds = form.selectedFriendIds.toList(),
                note = form.note.trim().takeIf { it.isNotBlank() }
            )
            apiClient.createChallenge(req)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isSubmittingCreate = false,
                            isCreateSheetOpen = false,
                            infoMessage = trEn(
                                "Challenge daveti gönderildi! ⚔️",
                                "Challenge invite sent! ⚔️"
                            )
                        )
                    }
                    challengeRepository.refresh(force = true)
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isSubmittingCreate = false,
                            createError = formatActionableApiError(
                                error = err,
                                operationTr = "Challenge oluşturulamadı",
                                operationEn = "Could not create challenge"
                            )
                        )
                    }
                }
        }
    }

    private fun respondToInvite(challengeId: String, accept: Boolean) {
        if (_state.value.pendingActionChallengeIds.contains(challengeId)) return
        viewModelScope.launch {
            _state.update { it.copy(pendingActionChallengeIds = it.pendingActionChallengeIds + challengeId) }
            apiClient.respondToChallenge(challengeId, accept)
                .onSuccess {
                    _state.update {
                        it.copy(
                            pendingActionChallengeIds = it.pendingActionChallengeIds - challengeId,
                            infoMessage = if (accept) {
                                trEn("Challenge kabul edildi! 1. Hafta başladı 🔥", "Challenge accepted! Week 1 started 🔥")
                            } else {
                                trEn("Davet reddedildi.", "Invite declined.")
                            }
                        )
                    }
                    challengeRepository.refresh(force = true)
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            pendingActionChallengeIds = it.pendingActionChallengeIds - challengeId,
                            errorMessage = formatActionableApiError(
                                error = err,
                                operationTr = "Yanıt gönderilemedi",
                                operationEn = "Could not respond to invite"
                            )
                        )
                    }
                }
        }
    }

    private fun openDetail(challengeId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingDetail = true, detailError = null) }
            apiClient.getChallengeDetail(challengeId)
                .onSuccess { detail ->
                    val resolvedUnlock = resolveAndPersistNudgeUnlockAt(detail.challenge)
                    _state.update {
                        val updatedMap = if (resolvedUnlock != null) {
                            it.nudgeUnlockAtByChallengeId + (detail.challenge.id to resolvedUnlock)
                        } else {
                            it.nudgeUnlockAtByChallengeId - detail.challenge.id
                        }
                        it.copy(
                            selectedDetail = detail,
                            isLoadingDetail = false,
                            detailError = null,
                            nudgeUnlockAtByChallengeId = updatedMap
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isLoadingDetail = false,
                            errorMessage = formatActionableApiError(
                                error = err,
                                operationTr = "Challenge detayı alınamadı",
                                operationEn = "Could not load challenge details"
                            )
                        )
                    }
                }
        }
    }

    private fun leaveOrCancel(challengeId: String) {
        if (_state.value.isLeavingChallenge) return
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLeavingChallenge = true,
                    pendingActionChallengeIds = it.pendingActionChallengeIds + challengeId
                )
            }
            apiClient.leaveChallenge(challengeId)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLeavingChallenge = false,
                            pendingActionChallengeIds = it.pendingActionChallengeIds - challengeId,
                            selectedDetail = if (it.selectedDetail?.challenge?.id == challengeId) null else it.selectedDetail,
                            infoMessage = trEn("Challenge sonlandırıldı.", "Left challenge.")
                        )
                    }
                    challengeRepository.refresh(force = true)
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isLeavingChallenge = false,
                            pendingActionChallengeIds = it.pendingActionChallengeIds - challengeId,
                            errorMessage = formatActionableApiError(
                                error = err,
                                operationTr = "İşlem tamamlanamadı",
                                operationEn = "Could not leave challenge"
                            )
                        )
                    }
                }
        }
    }

    private fun resolveAndPersistNudgeUnlockAt(
        challenge: ChallengeDto,
        nowMs: Long = currentTimeMillis()
    ): Long? {
        val currentUserId = tokenStorage.getUserId().takeIf { it > 0 } ?: _state.value.userId
        val serverUnlockAt = when {
            challenge.nudgeCooldownRemainingSeconds > 0L -> nowMs + challenge.nudgeCooldownRemainingSeconds * 1000L
            challenge.nextNudgeAvailableAtMs != null && challenge.nextNudgeAvailableAtMs!! > nowMs -> challenge.nextNudgeAvailableAtMs
            else -> null
        }
        val localUnlockAt = tokenStorage.getChallengeNudgeUnlockAtMs(challenge.id, currentUserId)
            .takeIf { it > nowMs }
        if (serverUnlockAt != null && serverUnlockAt > (localUnlockAt ?: 0L) && currentUserId > 0) {
            tokenStorage.setChallengeNudgeUnlockAtMs(challenge.id, serverUnlockAt, currentUserId)
        }
        return listOfNotNull(serverUnlockAt, localUnlockAt).maxOrNull()
    }

    private fun nudgeChallenge(challengeId: String) {
        val nowBeforeCall = currentTimeMillis()
        val cachedUnlock = _state.value.nudgeUnlockAtByChallengeId[challengeId] ?: 0L
        if (_state.value.isNudging || cachedUnlock > nowBeforeCall) return
        viewModelScope.launch {
            _state.update { it.copy(isNudging = true) }
            apiClient.nudgeChallenge(challengeId)
                .onSuccess { res ->
                    val nowMs = currentTimeMillis()
                    val unlockAtMs = when {
                        res.retryAfterSeconds > 0L -> nowMs + res.retryAfterSeconds * 1000L
                        res.nextNudgeAvailableAtMs != null && res.nextNudgeAvailableAtMs!! > nowMs -> res.nextNudgeAvailableAtMs
                        res.sent -> nowMs + CHALLENGE_NUDGE_COOLDOWN_MS
                        else -> null
                    }
                    val currentUserId = tokenStorage.getUserId().takeIf { it > 0 } ?: _state.value.userId
                    if (unlockAtMs != null && currentUserId > 0) {
                        tokenStorage.setChallengeNudgeUnlockAtMs(challengeId, unlockAtMs, currentUserId)
                    }
                    _state.update {
                        val updatedMap = if (unlockAtMs != null) {
                            it.nudgeUnlockAtByChallengeId + (challengeId to unlockAtMs)
                        } else {
                            it.nudgeUnlockAtByChallengeId
                        }
                        it.copy(
                            isNudging = false,
                            nudgeUnlockAtByChallengeId = updatedMap,
                            infoMessage = res.message.ifBlank {
                                if (res.sent) trEn("Hatırlatma gönderildi ⚡", "Nudge sent ⚡")
                                else trEn("Şu an hatırlatma gönderilemiyor.", "Cannot send nudge right now.")
                            }
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isNudging = false,
                            errorMessage = formatActionableApiError(
                                error = err,
                                operationTr = "Hatırlatma gönderilemedi",
                                operationEn = "Could not send nudge"
                            )
                        )
                    }
                }
        }
    }
}
