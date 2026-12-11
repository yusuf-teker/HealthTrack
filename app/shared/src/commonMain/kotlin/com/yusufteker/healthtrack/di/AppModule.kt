package com.yusufteker.healthtrack.di

import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.di.coreModule
import com.yusufteker.healthtrack.core.model.StoreBillingClient
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.sync.ChallengeRepository
import com.yusufteker.healthtrack.core.sync.DailyMealPlanEngine
import com.yusufteker.healthtrack.core.sync.DeviceHealthSyncManager
import com.yusufteker.healthtrack.core.sync.FriendActivityMonitor
import com.yusufteker.healthtrack.core.sync.GamificationManager
import com.yusufteker.healthtrack.core.sync.HealthReportAiGenerator
import com.yusufteker.healthtrack.core.sync.SyncEngine
import com.yusufteker.healthtrack.feature.analytics.presentation.AnalyticsViewModel
import com.yusufteker.healthtrack.feature.auth.presentation.AuthViewModel
import com.yusufteker.healthtrack.feature.body.presentation.BodyViewModel
import com.yusufteker.healthtrack.feature.challenge.presentation.ChallengeViewModel
import com.yusufteker.healthtrack.feature.food.presentation.FoodViewModel
import com.yusufteker.healthtrack.feature.gamification.presentation.GamificationViewModel
import com.yusufteker.healthtrack.feature.mealplanner.presentation.MealPlannerViewModel
import com.yusufteker.healthtrack.feature.premium.presentation.PremiumViewModel
import com.yusufteker.healthtrack.feature.profile.presentation.ProfileViewModel
import com.yusufteker.healthtrack.feature.weight.presentation.WeightViewModel
import com.yusufteker.healthtrack.feature.workout.presentation.WorkoutViewModel
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.WorkoutPlannerViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatformTools

val featureModule = module {
    viewModel {
        AuthViewModel(
            apiClient = get<HealthApiClient>(),
            tokenStorage = get<TokenStorage>(),
            syncEngine = get<SyncEngine>(),
            database = get<HealthDatabase>(),
            settings = get<Settings>()
        )
    }
    viewModel {
        FoodViewModel(
            database = get<HealthDatabase>(),
            apiClient = get<HealthApiClient>(),
            tokenStorage = get<TokenStorage>(),
            syncEngine = get<SyncEngine>(),
            dailyMealPlanEngine = get<DailyMealPlanEngine>()
        )
    }
    viewModel {
        MealPlannerViewModel(
            database = get<HealthDatabase>(),
            tokenStorage = get<TokenStorage>()
        )
    }
    viewModel {
        WorkoutPlannerViewModel(
            database = get<HealthDatabase>(),
            apiClient = get<HealthApiClient>(),
            tokenStorage = get<TokenStorage>(),
            syncEngine = get<SyncEngine>()
        )
    }
    viewModel {
        WorkoutViewModel(
            database = get<HealthDatabase>(),
            apiClient = get<HealthApiClient>(),
            tokenStorage = get<TokenStorage>(),
            syncEngine = get<SyncEngine>(),
            deviceHealthSyncManager = get<DeviceHealthSyncManager>()
        )
    }
    viewModel {
        WeightViewModel(
            database = get<HealthDatabase>(),
            tokenStorage = get<TokenStorage>(),
            syncEngine = get<SyncEngine>(),
            deviceHealthSyncManager = get<DeviceHealthSyncManager>()
        )
    }
    viewModel {
        BodyViewModel(
            database = get<HealthDatabase>(),
            tokenStorage = get<TokenStorage>()
        )
    }
    viewModel {
        AnalyticsViewModel(
            database = get<HealthDatabase>(),
            tokenStorage = get<TokenStorage>(),
            reportGenerator = get<HealthReportAiGenerator>(),
            syncEngine = get<SyncEngine>()
        )
    }
    viewModel {
        ProfileViewModel(
            database = get<HealthDatabase>(),
            tokenStorage = get<TokenStorage>(),
            syncEngine = get<SyncEngine>(),
            settings = get<Settings>(),
            deviceHealthSyncManager = get<DeviceHealthSyncManager>(),
            apiClient = get<HealthApiClient>(),
            gamificationManager = get<GamificationManager>(),
            friendActivityMonitor = get<FriendActivityMonitor>()
        )
    }
    viewModel {
        PremiumViewModel(
            tokenStorage = get<TokenStorage>(),
            apiClient = get<HealthApiClient>(),
            storeBillingClient = get<StoreBillingClient>()
        )
    }
    viewModel {
        GamificationViewModel(
            gamificationManager = get<GamificationManager>(),
            apiClient = get<HealthApiClient>(),
            tokenStorage = get<TokenStorage>(),
            friendActivityMonitor = get<FriendActivityMonitor>()
        )
    }
    viewModel {
        ChallengeViewModel(
            challengeRepository = get<ChallengeRepository>(),
            apiClient = get<HealthApiClient>(),
            tokenStorage = get<TokenStorage>()
        )
    }
}

val appModules = listOf(coreModule, featureModule)

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (KoinPlatformTools.defaultContext().getOrNull() != null) return
    startKoin {
        appDeclaration()
        modules(appModules)
    }
}
