package com.yusufteker.healthtrack.core.network

import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.MealHealthEvaluation
import com.yusufteker.healthtrack.core.model.MealHealthEvaluator
import kotlinx.serialization.Serializable

// ── AI Analysis DTOs & Exceptions ────────────────────────────────────────

@Serializable
data class FoodAiRequestDto(
    val text: String,
    val date: String,
    val imageBase64: String? = null,
    val imageMimeType: String? = "image/jpeg",
    val mode: String? = null
)

@Serializable
data class WorkoutAiRequestDto(
    val text: String,
    val userWeightKg: Double? = null,
    val date: String
)

@Serializable
data class FoodAiResultDto(
    val dishName: String? = null,
    val summary: String,
    val totalCalories: Int,
    val items: List<FoodItem>,
    val disclaimer: String = trEn(
        "Besin değerleri tahmini yaklaşık değerlerdir.",
        "Nutritional values are estimated approximations."
    ),
    val healthScore: Int? = null
)

fun FoodAiResultDto.evaluateMealHealth(): MealHealthEvaluation = MealHealthEvaluator.evaluate(
    items = items,
    totalCalories = totalCalories,
    summary = summary,
    explicitScore = healthScore
)

@Serializable
data class WorkoutAiResultDto(
    val title: String? = null,
    val summary: String,
    val caloriesBurned: Int,
    val durationMinutes: Int,
    val disclaimer: String = trEn(
        "Yakılan kalori tahmini olarak hesaplanmıştır.",
        "Calories burned are calculated as an estimate."
    )
)

@Serializable
data class HealthAiQuotaDto(
    val isPremium: Boolean = false,
    val dailyRemaining: Int = 3,
    val dailyLimit: Int = 3
)

@Serializable
data class HealthAiErrorDto(
    val error: String = "",
    val code: String = "",
    val quota: HealthAiQuotaDto? = null
)

class AiQuotaExceededException(
    override val message: String,
    val quota: HealthAiQuotaDto? = null
) : RuntimeException(message)

// ── Cloud Sync Payloads (Push / Pull) ────────────────────────────────────

@Serializable
data class FoodSyncPayload(
    val id: String,
    val date: String,
    val rawText: String,
    val summary: String? = null,
    val totalCalories: Int = 0,
    val itemsJson: String = "[]",
    val updatedAt: Long,
    val isDeleted: Boolean = false
)

@Serializable
data class NutritionGoalSyncPayload(
    val id: String,
    val calories: Int = 2000,
    val proteinG: Double = 80.0,
    val carbsG: Double = 250.0,
    val fatG: Double = 65.0,
    val fiberG: Double = 30.0,
    val vitaminCMg: Double = 90.0,
    val vitaminDUg: Double = 15.0,
    val vitaminB12Ug: Double = 2.4,
    val ironMg: Double = 14.0,
    val calciumMg: Double = 1000.0,
    val magnesiumMg: Double = 350.0,
    val fitnessGoal: String? = null,
    val heightCm: Double? = null,
    val age: Int? = null,
    val gender: String? = null,
    val updatedAt: Long,
    val isDeleted: Boolean = false
)

@Serializable
data class WorkoutSyncPayload(
    val id: String,
    val date: String,
    val rawText: String,
    val caloriesBurned: Int = 0,
    val durationMinutes: Int = 0,
    val targetCalories: Int = 300,
    val targetDurationMinutes: Int = 45,
    val aiAnalysis: String? = null,
    val updatedAt: Long,
    val isDeleted: Boolean = false
)

@Serializable
data class WeightSyncPayload(
    val id: String,
    val date: String,
    val weightKg: Double,
    val targetWeightKg: Double? = null,
    val bodyFatPercent: Double? = null,
    val muscleMassKg: Double? = null,
    val musclePercent: Double? = null,
    val note: String? = null,
    val updatedAt: Long,
    val isDeleted: Boolean = false
)

@Serializable
data class WaterSyncPayload(
    val date: String,
    val amountMl: Int,
    val targetMl: Int = 2500,
    val updatedAt: Long = 0L
)

@Serializable
data class PushRequestPayload(
    val foods: List<FoodSyncPayload> = emptyList(),
    val nutritionGoals: NutritionGoalSyncPayload? = null,
    val workouts: List<WorkoutSyncPayload> = emptyList(),
    val weights: List<WeightSyncPayload> = emptyList(),
    val waters: List<WaterSyncPayload> = emptyList()
)

@Serializable
data class PushResponsePayload(
    val syncedFoodIds: List<String> = emptyList(),
    val syncedNutritionGoalId: String? = null,
    val syncedWorkoutIds: List<String> = emptyList(),
    val syncedWeightIds: List<String> = emptyList(),
    val syncedWaterDates: List<String> = emptyList(),
    val serverTimestamp: Long = 0L
)

@Serializable
data class PullResponsePayload(
    val foods: List<FoodSyncPayload> = emptyList(),
    val nutritionGoals: NutritionGoalSyncPayload? = null,
    val workouts: List<WorkoutSyncPayload> = emptyList(),
    val weights: List<WeightSyncPayload> = emptyList(),
    val waters: List<WaterSyncPayload> = emptyList(),
    val serverTimestamp: Long = 0L
)

// ── Push Token Registration Payloads ─────────────────────────────────────

@Serializable
data class RegisterFcmTokenPayload(
    val token: String,
    val platform: String
)

@Serializable
data class UnregisterFcmTokenPayload(
    val token: String
)
