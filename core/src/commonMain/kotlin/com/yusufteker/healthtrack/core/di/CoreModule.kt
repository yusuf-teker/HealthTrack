package com.yusufteker.healthtrack.core.di

import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.model.CheckAppVersionUseCase
import com.yusufteker.healthtrack.core.model.PendingStoreBillingClient
import com.yusufteker.healthtrack.core.model.StoreBillingClient
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.preferences.DeviceSyncPreferences
import com.yusufteker.healthtrack.core.preferences.NutritionPreferences
import com.yusufteker.healthtrack.core.preferences.PopupPreferences
import com.yusufteker.healthtrack.core.preferences.ReminderPreferences
import com.yusufteker.healthtrack.core.preferences.SocialPreferences
import com.yusufteker.healthtrack.core.preferences.UserProfilePreferences
import com.yusufteker.healthtrack.core.sync.ChallengeRepository
import com.yusufteker.healthtrack.core.sync.DailyMealPlanEngine
import com.yusufteker.healthtrack.core.sync.DailyRecapBuilder
import com.yusufteker.healthtrack.core.sync.DeviceHealthSyncManager
import com.yusufteker.healthtrack.core.sync.FriendActivityMonitor
import com.yusufteker.healthtrack.core.sync.GamificationManager
import com.yusufteker.healthtrack.core.sync.HealthReportAiGenerator
import com.yusufteker.healthtrack.core.sync.SyncEngine
import com.yusufteker.healthtrack.core.sync.WeeklySummaryBuilder
import com.yusufteker.healthtrack.core.sync.WidgetSnapshotBuilder
import org.koin.dsl.module

val coreModule = module {
    // ── Local Storage & Domain Preference Stores ─────────────────────────
    single { Settings().also { LocalizationManager.init(it) } }
    single { UserProfilePreferences(settings = get()) }
    single { ReminderPreferences(settings = get()) }
    single { PopupPreferences(settings = get()) }
    single { DeviceSyncPreferences(settings = get()) }
    single { NutritionPreferences(settings = get()) }
    single { SocialPreferences(settings = get()) }

    // ── Auth Session, Database & Network ─────────────────────────────────
    single {
        TokenStorage(
            settings = get(),
            profile = get(),
            reminders = get(),
            popups = get(),
            deviceSync = get(),
            nutrition = get(),
            social = get()
        )
    }
    single { HealthDatabase(settings = get()) }
    single { HealthApiClient(tokenStorage = get()) }

    // ── Core Engines & Repositories ──────────────────────────────────────
    single {
        GamificationManager(
            database = get(),
            settings = get(),
            tokenStorage = get()
        )
    }
    single {
        FriendActivityMonitor(
            apiClient = get(),
            tokenStorage = get()
        )
    }
    single {
        ChallengeRepository(
            apiClient = get(),
            tokenStorage = get()
        )
    }
    single {
        SyncEngine(
            database = get(),
            apiClient = get(),
            tokenStorage = get(),
            gamificationManager = getOrNull<GamificationManager>(),
            challengeRepository = getOrNull<ChallengeRepository>()
        )
    }
    single {
        DeviceHealthSyncManager(
            database = get(),
            tokenStorage = get(),
            syncEngine = get(),
            gamificationManager = getOrNull<GamificationManager>()
        )
    }
    single { HealthReportAiGenerator(apiClient = get()) }
    single { DailyMealPlanEngine(apiClient = get()) }
    single {
        WidgetSnapshotBuilder(
            database = get(),
            tokenStorage = get(),
            settings = get()
        )
    }
    single {
        WeeklySummaryBuilder(
            database = get(),
            tokenStorage = get()
        )
    }
    single {
        DailyRecapBuilder(
            database = get(),
            tokenStorage = get()
        )
    }
    single { CheckAppVersionUseCase() }
    single<StoreBillingClient> { PendingStoreBillingClient() }
}
