package com.yusufteker.healthtrack.di

import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.di.coreModule
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.sync.DeviceHealthSyncManager
import com.yusufteker.healthtrack.core.sync.FriendActivityMonitor
import com.yusufteker.healthtrack.core.sync.GamificationManager
import com.yusufteker.healthtrack.core.sync.HealthReportAiGenerator
import com.yusufteker.healthtrack.core.sync.SyncEngine
import com.yusufteker.healthtrack.feature.analytics.presentation.AnalyticsViewModel
import com.yusufteker.healthtrack.feature.auth.presentation.AuthViewModel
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
    viewModel { AuthViewModel(get(), get(), get(), get(), get<Settings>()) }
    viewModel { FoodViewModel(get(), get(), get(), get(), get()) }
    viewModel { MealPlannerViewModel(get(), get()) }
    viewModel { WorkoutPlannerViewModel(get(), get(), get()) }
    viewModel { WorkoutViewModel(get(), get(), get(), get(), get()) }
    viewModel { WeightViewModel(get(), get(), get(), get()) }
    viewModel { AnalyticsViewModel(get(), get(), get<HealthReportAiGenerator>(), get<SyncEngine>()) }
    viewModel {
        ProfileViewModel(
            get<HealthDatabase>(),
            get<TokenStorage>(),
            get<SyncEngine>(),
            get<Settings>(),
            get<DeviceHealthSyncManager>(),
            get<HealthApiClient>(),
            get<GamificationManager>(),
            get<FriendActivityMonitor>()
        )
    }
    viewModel { PremiumViewModel(get(), get(), get()) }
    viewModel {
        GamificationViewModel(
            get<GamificationManager>(),
            get<HealthApiClient>(),
            get<TokenStorage>(),
            get<FriendActivityMonitor>()
        )
    }
    viewModel {
        ChallengeViewModel(
            get(),
            get<HealthApiClient>(),
            get<TokenStorage>()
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
