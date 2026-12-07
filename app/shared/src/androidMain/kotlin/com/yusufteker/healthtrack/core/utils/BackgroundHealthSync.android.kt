package com.yusufteker.healthtrack.core.utils

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.yusufteker.healthtrack.core.database.HealthAndroidDbContext
import com.yusufteker.healthtrack.core.model.toDeviceHealthSnapshot
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.sync.DeviceHealthSyncManager
import com.yusufteker.healthtrack.core.sync.WidgetSnapshotBuilder
import com.yusufteker.healthtrack.di.initKoin
import com.yusufteker.healthtrack.widget.HealthTrackWidgetStore
import io.github.aakira.napier.Napier
import org.koin.mp.KoinPlatformTools
import java.util.concurrent.TimeUnit

/**
 * Periodic background worker that reads newly recorded workouts/weights from Health Connect
 * (when background permission is granted) and Huawei Cloud (when connected), merges them into
 * the local Room/SQLite store, and pushes fresh telemetry to all pinned Android home widgets.
 */
class BackgroundHealthSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        HealthAndroidDbContext.init(applicationContext)
        initKoin()

        val koin = KoinPlatformTools.defaultContext().getOrNull() ?: return Result.success()
        val tokenStorage = runCatching { koin.get<TokenStorage>() }.getOrNull() ?: return Result.success()
        val deviceHealthSyncManager = runCatching { koin.get<DeviceHealthSyncManager>() }.getOrNull()
            ?: return Result.success()
        val apiClient = runCatching { koin.get<HealthApiClient>() }.getOrNull() ?: return Result.success()
        val widgetSnapshotBuilder = runCatching { koin.get<WidgetSnapshotBuilder>() }.getOrNull()
            ?: return Result.success()

        if (!tokenStorage.hasActiveSession() || !tokenStorage.deviceSync.isAutoDeviceSyncEnabled()) {
            return Result.success()
        }

        val syncToCloud = tokenStorage.isAuthenticated()

        // 1. Health Connect background read (Samsung, Xiaomi, Garmin, Amazfit, WearOS, scales)
        runCatching {
            readHealthConnectSnapshotForBackground(applicationContext, days = 3)?.onSuccess { snapshot ->
                deviceHealthSyncManager.mergeSnapshot(snapshot, syncToCloud = syncToCloud)
            }
        }.onFailure { e ->
            Napier.w("Background Health Connect sync failed: ${e.message}", e, tag = "BG_SYNC")
        }

        // 2. Huawei Health Cloud sync (does not require Health Connect background permission)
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
            }.onFailure { e ->
                Napier.w("Background Huawei Cloud sync failed: ${e.message}", e, tag = "BG_SYNC")
            }
        }

        // 3. Refresh home-screen widgets with updated local telemetry
        runCatching {
            val freshSnapshot = widgetSnapshotBuilder.buildTodaySnapshot()
            HealthTrackWidgetStore.saveSnapshot(applicationContext, freshSnapshot)
            HealthTrackWidgetStore.updateAllWidgets(applicationContext)
        }.onFailure { e ->
            Napier.w("Background widget update failed: ${e.message}", e, tag = "BG_SYNC")
        }

        return Result.success()
    }
}

object BackgroundHealthSyncScheduler {
    private const val WORK_NAME = "healthtrack_periodic_bg_health_sync"

    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun syncSchedule(context: Context, enabled: Boolean) {
        val appCtx = context.applicationContext
        appContext = appCtx
        runCatching {
            val workManager = WorkManager.getInstance(appCtx)
            if (enabled) {
                val request = PeriodicWorkRequestBuilder<BackgroundHealthSyncWorker>(
                    30,
                    TimeUnit.MINUTES
                ).build()
                workManager.enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            } else {
                workManager.cancelUniqueWork(WORK_NAME)
            }
        }.onFailure { e ->
            Napier.w("WorkManager schedule update failed: ${e.message}", e, tag = "BG_SYNC")
        }
    }

    fun ensureScheduledIfEnabled(context: Context) {
        val appCtx = context.applicationContext
        appContext = appCtx
        val enabled = runCatching {
            KoinPlatformTools.defaultContext().getOrNull()?.get<TokenStorage>()?.deviceSync?.isAutoDeviceSyncEnabled()
        }.getOrNull() ?: true
        syncSchedule(appCtx, enabled)
    }

    internal fun syncStoredSchedule(enabled: Boolean) {
        val ctx = appContext ?: runCatching {
            val activityThread = Class.forName("android.app.ActivityThread")
            val method = activityThread.getMethod("currentApplication")
            (method.invoke(null) as? android.app.Application)?.applicationContext
        }.getOrNull() ?: return
        syncSchedule(ctx, enabled)
    }
}

actual object BackgroundHealthSyncController {
    actual fun syncSchedule(enabled: Boolean) {
        BackgroundHealthSyncScheduler.syncStoredSchedule(enabled)
    }
}
