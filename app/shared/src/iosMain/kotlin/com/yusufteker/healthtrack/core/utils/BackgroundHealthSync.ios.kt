package com.yusufteker.healthtrack.core.utils

import com.yusufteker.healthtrack.core.model.DeviceHealthSnapshot
import com.yusufteker.healthtrack.core.model.toDeviceHealthSnapshot
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.sync.DeviceHealthSyncManager
import com.yusufteker.healthtrack.core.sync.WidgetSnapshotBuilder
import com.yusufteker.healthtrack.di.initKoin
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.koin.mp.KoinPlatformTools
import platform.Foundation.NSUserDefaults
import platform.HealthKit.HKAuthorizationRequestStatusUnnecessary
import platform.HealthKit.HKHealthStore
import platform.HealthKit.HKObserverQuery
import platform.HealthKit.HKSampleType
import platform.HealthKit.HKUpdateFrequency
import platform.HealthKit.HKUpdateFrequencyHourly
import platform.HealthKit.HKUpdateFrequencyImmediate
import platform.HealthKit.disableAllBackgroundDeliveryWithCompletion
import platform.HealthKit.enableBackgroundDeliveryForType
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import kotlin.coroutines.resume

private const val BG_SYNC_COALESCE_WINDOW_MS = 15_000L

/**
 * Installs HealthKit [HKObserverQuery] + background delivery hooks on iOS so workouts,
 * body weight measurements, steps, and active energy updates sync silently even when
 * HealthTrack is closed and immediately refresh iOS WidgetKit timelines.
 */
object IosBackgroundHealthSyncBridge {
    private val bgScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val syncMutex = Mutex()
    private val activeQueries = mutableListOf<HKObserverQuery>()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private var healthStore: HKHealthStore? = null
    private var isRegistered: Boolean = false
    private var lastBgSyncMs: Long = 0L

    fun registerObserversIfAuthorized() {
        initKoin()
        if (!HKHealthStore.isHealthDataAvailable()) return

        val koin = KoinPlatformTools.defaultContext().getOrNull()
        val autoSyncEnabled = runCatching {
            koin?.get<TokenStorage>()?.deviceSync?.isAutoDeviceSyncEnabled()
        }.getOrNull() ?: true

        if (!autoSyncEnabled) {
            stopObservers()
            return
        }
        if (isRegistered) return

        val store = healthStore ?: HKHealthStore().also { healthStore = it }
        val types = HealthKitSampleTypes()

        store.getRequestStatusForAuthorizationToShareTypes(
            typesToShare = emptySet<HKSampleType>(),
            readTypes = types.toCoreReadSet()
        ) { requestStatus, error ->
            if (error != null || requestStatus != HKAuthorizationRequestStatusUnnecessary) {
                return@getRequestStatusForAuthorizationToShareTypes
            }

            dispatch_async(dispatch_get_main_queue()) {
                if (isRegistered) return@dispatch_async
                val observedTypes: List<Pair<HKSampleType, HKUpdateFrequency>> = buildList {
                    add(types.workout to HKUpdateFrequencyImmediate)
                    types.bodyMass?.let { add(it to HKUpdateFrequencyImmediate) }
                    types.stepCount?.let { add(it to HKUpdateFrequencyHourly) }
                    types.activeEnergy?.let { add(it to HKUpdateFrequencyHourly) }
                    types.sleepAnalysis?.let { add(it to HKUpdateFrequencyHourly) }
                }

                observedTypes.forEach { (sampleType, frequency) ->
                    val observerQuery = HKObserverQuery(
                        sampleType = sampleType,
                        predicate = null
                    ) { _, completionHandler, queryError ->
                        if (queryError != null) {
                            completionHandler?.invoke()
                            return@HKObserverQuery
                        }
                        bgScope.launch {
                            try {
                                syncInBackground(store = store, types = types)
                            } finally {
                                completionHandler?.invoke()
                            }
                        }
                    }

                    activeQueries.add(observerQuery)
                    store.executeQuery(observerQuery)
                    store.enableBackgroundDeliveryForType(
                        type = sampleType,
                        frequency = frequency,
                        withCompletion = { success, deliveryError ->
                            if (!success || deliveryError != null) {
                                Napier.w(
                                    "iOS HealthKit background delivery setup warning: ${deliveryError?.localizedDescription}",
                                    tag = "BG_SYNC"
                                )
                            }
                        }
                    )
                }
                isRegistered = true
            }
        }
    }

    fun stopObservers() {
        val store = healthStore
        dispatch_async(dispatch_get_main_queue()) {
            activeQueries.forEach { query ->
                runCatching { store?.stopQuery(query) }
            }
            activeQueries.clear()
            isRegistered = false
            store?.disableAllBackgroundDeliveryWithCompletion { _, _ -> }
        }
    }

    private suspend fun syncInBackground(
        store: HKHealthStore,
        types: HealthKitSampleTypes
    ) = syncMutex.withLock {
        val nowMs = currentTimeMillis()
        if (nowMs - lastBgSyncMs < BG_SYNC_COALESCE_WINDOW_MS) {
            return@withLock
        }

        initKoin()
        val koin = KoinPlatformTools.defaultContext().getOrNull() ?: return@withLock
        val tokenStorage = runCatching { koin.get<TokenStorage>() }.getOrNull() ?: return@withLock
        val deviceHealthSyncManager = runCatching { koin.get<DeviceHealthSyncManager>() }.getOrNull()
            ?: return@withLock
        val apiClient = runCatching { koin.get<HealthApiClient>() }.getOrNull() ?: return@withLock
        val widgetSnapshotBuilder = runCatching { koin.get<WidgetSnapshotBuilder>() }.getOrNull()
            ?: return@withLock

        if (!tokenStorage.hasActiveSession() || !tokenStorage.deviceSync.isAutoDeviceSyncEnabled()) {
            return@withLock
        }

        lastBgSyncMs = nowMs
        val syncToCloud = tokenStorage.isAuthenticated()

        // 1. Fetch HealthKit snapshot from last 3 days
        val healthKitResult = runCatching {
            suspendCancellableCoroutine<Result<DeviceHealthSnapshot>> { continuation ->
                executeHealthKitSync(
                    store = store,
                    days = 3,
                    types = types
                ) { res ->
                    if (continuation.isActive) {
                        continuation.resume(res)
                    }
                }
            }
        }.getOrNull()

        healthKitResult?.onSuccess { snapshot ->
            runCatching {
                deviceHealthSyncManager.mergeSnapshot(snapshot, syncToCloud = syncToCloud)
            }
        }

        // 2. Also sync Huawei Cloud if connected
        if (syncToCloud && tokenStorage.deviceSync.isHuaweiConnected()) {
            runCatching {
                apiClient.syncHuaweiHealth(days = 3).onSuccess { dto ->
                    tokenStorage.deviceSync.setHuaweiConnected(dto.connected)
                    if (dto.connected && !dto.needsReauth) {
                        deviceHealthSyncManager.mergeSnapshot(
                            dto.toDeviceHealthSnapshot(),
                            syncToCloud = true
                        )
                        tokenStorage.deviceSync.setLastHuaweiSyncMs(currentTimeMillis())
                    }
                }
            }
        }

        // 3. Persist updated widget snapshot to App Group & reload WidgetKit timelines
        runCatching {
            val freshSnapshot = widgetSnapshotBuilder.buildTodaySnapshot()
            val serialized = json.encodeToString(freshSnapshot)
            val defaults = NSUserDefaults(suiteName = IosWidgetSwiftBridge.APP_GROUP_ID)
                ?: NSUserDefaults.standardUserDefaults
            defaults.setObject(serialized, forKey = IosWidgetSwiftBridge.KEY_WIDGET_SNAPSHOT)
            defaults.synchronize()
            dispatch_async(dispatch_get_main_queue()) {
                IosWidgetSwiftBridge.delegate?.reloadAllTimelines()
            }
        }
    }
}

actual object BackgroundHealthSyncController {
    actual fun syncSchedule(enabled: Boolean) {
        if (enabled) {
            IosBackgroundHealthSyncBridge.registerObserversIfAuthorized()
        } else {
            IosBackgroundHealthSyncBridge.stopObservers()
        }
    }
}
