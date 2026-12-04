package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.model.ChallengeDto
import com.yusufteker.healthtrack.core.model.ChallengesOverviewResponseDto
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ChallengeRepository(
    private val apiClient: HealthApiClient,
    private val tokenStorage: TokenStorage
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val refreshMutex = Mutex()
    private var lastFetchMs: Long = 0L

    private val _overview = MutableStateFlow<ChallengesOverviewResponseDto?>(null)
    val overview: StateFlow<ChallengesOverviewResponseDto?> = _overview.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    val pendingInviteCount: StateFlow<Int> = _overview
        .map { it?.pendingInviteCount ?: 0 }
        .stateIn(scope, SharingStarted.Eagerly, 0)

    suspend fun refresh(force: Boolean = false): Result<ChallengesOverviewResponseDto> = refreshMutex.withLock {
        val session = tokenStorage.sessionFlow.value
        if (!session.isAuthenticated || session.userId <= 0 || session.isGuest) {
            _overview.value = null
            _lastError.value = null
            return@withLock Result.success(ChallengesOverviewResponseDto())
        }

        val nowMs = currentTimeMillis()
        val cached = _overview.value
        if (!force && cached != null && (nowMs - lastFetchMs) < STALE_INTERVAL_MS) {
            return@withLock Result.success(cached)
        }

        _isLoading.value = true
        _lastError.value = null
        val result = apiClient.getChallengesOverview()
        result
            .onSuccess { dto ->
                _overview.value = dto
                lastFetchMs = currentTimeMillis()
            }
            .onFailure { err ->
                _lastError.value = err.message
            }
        _isLoading.value = false
        result
    }

    suspend fun claimReward(challengeId: String): Result<ChallengeDto> {
        val res = apiClient.claimChallengeReward(challengeId)
        if (res.isSuccess) {
            refresh(force = true)
        }
        return res
    }

    fun clear() {
        _overview.value = null
        _lastError.value = null
        _isLoading.value = false
        lastFetchMs = 0L
    }

    companion object {
        private const val STALE_INTERVAL_MS = 20_000L
    }
}
