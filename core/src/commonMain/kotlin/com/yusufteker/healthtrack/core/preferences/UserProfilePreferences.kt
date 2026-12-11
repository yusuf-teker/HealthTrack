package com.yusufteker.healthtrack.core.preferences

import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.core.model.FitnessGoal

/**
 * Stores user body metrics, fitness goals, WhatsApp report preferences,
 * and optional user-supplied Gemini API key.
 *
 * All underlying [Settings] keys preserve backward compatibility with
 * legacy `TokenStorage` storage so existing user data is never lost.
 */
class UserProfilePreferences(private val settings: Settings = Settings()) {

    // ── Body Metrics & Goals ─────────────────────────────────────────────

    fun getWeight(): Double = settings.getDouble(KEY_USER_WEIGHT, 0.0)
    fun setWeight(weight: Double) {
        settings.putDouble(KEY_USER_WEIGHT, weight)
    }

    fun getTargetWeight(): Double = settings.getDouble(KEY_USER_TARGET_WEIGHT, 70.0)
    fun setTargetWeight(targetWeight: Double) {
        settings.putDouble(KEY_USER_TARGET_WEIGHT, targetWeight)
    }

    fun getHeight(): Double = settings.getDouble(KEY_USER_HEIGHT, 0.0)
    fun setHeight(height: Double) {
        settings.putDouble(KEY_USER_HEIGHT, height)
    }

    fun getAge(): Int = settings.getInt(KEY_USER_AGE, 0)
    fun setAge(age: Int) {
        settings.putInt(KEY_USER_AGE, age)
    }

    fun getGender(): String = settings.getString(KEY_USER_GENDER, "MALE")
    fun setGender(gender: String) {
        settings.putString(KEY_USER_GENDER, gender)
    }

    fun getFitnessGoal(): FitnessGoal {
        val raw = settings.getString(KEY_USER_FITNESS_GOAL, FitnessGoal.MAINTAIN.id)
        return FitnessGoal.fromId(raw)
    }

    fun setFitnessGoal(goal: FitnessGoal) {
        settings.putString(KEY_USER_FITNESS_GOAL, goal.id)
    }

    fun isProfileConfigured(): Boolean = getWeight() > 0.0

    // ── Custom Body Circumference Measurements (cm, 0.0 = unset) ─────────

    fun getChestCm(): Double = settings.getDouble(KEY_BODY_CHEST_CM, 0.0)
    fun setChestCm(cm: Double) = settings.putDouble(KEY_BODY_CHEST_CM, cm)

    fun getWaistCm(): Double = settings.getDouble(KEY_BODY_WAIST_CM, 0.0)
    fun setWaistCm(cm: Double) = settings.putDouble(KEY_BODY_WAIST_CM, cm)

    fun getHipCm(): Double = settings.getDouble(KEY_BODY_HIP_CM, 0.0)
    fun setHipCm(cm: Double) = settings.putDouble(KEY_BODY_HIP_CM, cm)

    fun getArmCm(): Double = settings.getDouble(KEY_BODY_ARM_CM, 0.0)
    fun setArmCm(cm: Double) = settings.putDouble(KEY_BODY_ARM_CM, cm)

    fun getThighCm(): Double = settings.getDouble(KEY_BODY_THIGH_CM, 0.0)
    fun setThighCm(cm: Double) = settings.putDouble(KEY_BODY_THIGH_CM, cm)

    fun getCalfCm(): Double = settings.getDouble(KEY_BODY_CALF_CM, 0.0)
    fun setCalfCm(cm: Double) = settings.putDouble(KEY_BODY_CALF_CM, cm)

    fun getMeasurementRefWeightKg(): Double = settings.getDouble(KEY_BODY_MEASUREMENT_REF_WEIGHT, 0.0)
    fun setMeasurementRefWeightKg(kg: Double) = settings.putDouble(KEY_BODY_MEASUREMENT_REF_WEIGHT, kg)

    fun getMeasurementRefHeightCm(): Double = settings.getDouble(KEY_BODY_MEASUREMENT_REF_HEIGHT, 0.0)
    fun setMeasurementRefHeightCm(cm: Double) = settings.putDouble(KEY_BODY_MEASUREMENT_REF_HEIGHT, cm)

    fun getCustomAvgWaterLiters(): Double? =
        settings.getDoubleOrNull(KEY_BODY_CUSTOM_AVG_WATER_L)?.takeIf { it >= 0.0 }

    fun setCustomAvgWaterLiters(liters: Double) =
        settings.putDouble(KEY_BODY_CUSTOM_AVG_WATER_L, liters)

    fun getCustomAvgProteinGrams(): Double? =
        settings.getDoubleOrNull(KEY_BODY_CUSTOM_AVG_PROTEIN_G)?.takeIf { it >= 0.0 }

    fun setCustomAvgProteinGrams(grams: Double) =
        settings.putDouble(KEY_BODY_CUSTOM_AVG_PROTEIN_G, grams)

    fun clearCustomAvgWaterProtein() {
        settings.remove(KEY_BODY_CUSTOM_AVG_WATER_L)
        settings.remove(KEY_BODY_CUSTOM_AVG_PROTEIN_G)
    }

    fun clearBodyMeasurements() {
        settings.remove(KEY_BODY_CHEST_CM)
        settings.remove(KEY_BODY_WAIST_CM)
        settings.remove(KEY_BODY_HIP_CM)
        settings.remove(KEY_BODY_ARM_CM)
        settings.remove(KEY_BODY_THIGH_CM)
        settings.remove(KEY_BODY_CALF_CM)
        settings.remove(KEY_BODY_MEASUREMENT_REF_WEIGHT)
        settings.remove(KEY_BODY_MEASUREMENT_REF_HEIGHT)
    }

    // ── Weekly WhatsApp Report Preferences ───────────────────────────────

    fun getWhatsAppNumber(): String = settings.getString(KEY_WHATSAPP_NUMBER, "")
    fun setWhatsAppNumber(phone: String) {
        settings.putString(KEY_WHATSAPP_NUMBER, phone.trim())
    }

    fun isAutoWeeklyWhatsAppEnabled(): Boolean = settings.getBoolean(KEY_AUTO_WEEKLY_WHATSAPP, true)
    fun setAutoWeeklyWhatsAppEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_AUTO_WEEKLY_WHATSAPP, enabled)
    }

    fun getLastAutoWeeklyReportMonday(): String = settings.getString(KEY_LAST_AUTO_WEEK_MONDAY, "")
    fun setLastAutoWeeklyReportMonday(mondayIso: String) {
        settings.putString(KEY_LAST_AUTO_WEEK_MONDAY, mondayIso)
    }

    // ── Custom AI Configuration ──────────────────────────────────────────

    fun getCustomGeminiApiKey(): String? =
        settings.getStringOrNull(KEY_CUSTOM_GEMINI_API_KEY)?.takeIf { it.isNotBlank() }

    fun setCustomGeminiApiKey(apiKey: String?) {
        val cleaned = apiKey?.trim()?.takeIf { it.isNotBlank() }
        if (cleaned != null) {
            settings.putString(KEY_CUSTOM_GEMINI_API_KEY, cleaned)
        } else {
            settings.remove(KEY_CUSTOM_GEMINI_API_KEY)
        }
    }

    // ── Session Cleanup ──────────────────────────────────────────────────

    fun clearUserScopedData() {
        settings.remove(KEY_USER_WEIGHT)
        settings.remove(KEY_USER_TARGET_WEIGHT)
        settings.remove(KEY_USER_HEIGHT)
        settings.remove(KEY_USER_AGE)
        settings.remove(KEY_USER_GENDER)
        settings.remove(KEY_USER_FITNESS_GOAL)
        settings.remove(KEY_WHATSAPP_NUMBER)
        settings.remove(KEY_LAST_AUTO_WEEK_MONDAY)
        settings.remove(KEY_CUSTOM_GEMINI_API_KEY)
        clearBodyMeasurements()
        clearCustomAvgWaterProtein()
    }

    companion object {
        private const val KEY_USER_WEIGHT = "ht_user_weight"
        private const val KEY_USER_TARGET_WEIGHT = "ht_user_target_weight"
        private const val KEY_USER_HEIGHT = "ht_user_height"
        private const val KEY_USER_AGE = "ht_user_age"
        private const val KEY_USER_GENDER = "ht_user_gender"
        private const val KEY_USER_FITNESS_GOAL = "ht_user_fitness_goal"
        private const val KEY_WHATSAPP_NUMBER = "ht_whatsapp_number"
        private const val KEY_AUTO_WEEKLY_WHATSAPP = "ht_auto_weekly_whatsapp"
        private const val KEY_LAST_AUTO_WEEK_MONDAY = "ht_last_auto_week_monday"
        private const val KEY_CUSTOM_GEMINI_API_KEY = "ht_custom_gemini_api_key"
        private const val KEY_BODY_CHEST_CM = "ht_body_chest_cm"
        private const val KEY_BODY_WAIST_CM = "ht_body_waist_cm"
        private const val KEY_BODY_HIP_CM = "ht_body_hip_cm"
        private const val KEY_BODY_ARM_CM = "ht_body_arm_cm"
        private const val KEY_BODY_THIGH_CM = "ht_body_thigh_cm"
        private const val KEY_BODY_CALF_CM = "ht_body_calf_cm"
        private const val KEY_BODY_MEASUREMENT_REF_WEIGHT = "ht_body_meas_ref_weight"
        private const val KEY_BODY_MEASUREMENT_REF_HEIGHT = "ht_body_meas_ref_height"
        private const val KEY_BODY_CUSTOM_AVG_WATER_L = "ht_body_custom_avg_water_l"
        private const val KEY_BODY_CUSTOM_AVG_PROTEIN_G = "ht_body_custom_avg_protein_g"
    }
}
