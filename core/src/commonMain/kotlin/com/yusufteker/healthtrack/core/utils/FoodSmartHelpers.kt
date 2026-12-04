package com.yusufteker.healthtrack.core.utils

import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.MealSlotType
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Scales a [FoodItem]'s calories, macros, micronutrients, and portion label by [multiplier].
 */
object FoodPortionScaler {

    fun scaleItem(item: FoodItem, multiplier: Double): FoodItem {
        if (multiplier <= 0.0) return item
        if (abs(multiplier - 1.0) < 0.001) return item

        val scaledCalories = if (item.calories > 0) {
            (item.calories * multiplier).roundToInt().coerceAtLeast(1)
        } else {
            0
        }

        return item.copy(
            formattedPortion = scalePortionLabel(item.formattedPortion, multiplier),
            calories = scaledCalories,
            proteinG = roundOneDecimal(item.proteinG * multiplier),
            carbsG = roundOneDecimal(item.carbsG * multiplier),
            fatG = roundOneDecimal(item.fatG * multiplier),
            fiberG = roundOneDecimal(item.fiberG * multiplier),
            micronutrients = item.micronutrients.map { micro ->
                micro.copy(amount = roundOneDecimal(micro.amount * multiplier))
            }
        )
    }

    private fun scalePortionLabel(portion: String, multiplier: Double): String {
        val trimmed = portion.trim()
        if (trimmed.isBlank()) {
            return "${formatMultiplier(multiplier)}x"
        }

        val leadingNumMatch = Regex("""^(\d+(?:[.,]\d+)?)(\s*.*)$""").find(trimmed)
        if (leadingNumMatch != null) {
            val rawNum = leadingNumMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
            val suffix = leadingNumMatch.groupValues[2]
            if (rawNum != null && rawNum > 0.0) {
                val scaledAmount = rawNum * multiplier
                val formattedAmount = formatNumberCompact(scaledAmount)
                return "$formattedAmount$suffix"
            }
        }

        val cleanBase = trimmed
            .replace(Regex("""^\s*\d+(?:[.,]\d+)?\s*x\s*\((.+)\)\s*$""", RegexOption.IGNORE_CASE), "$1")
            .replace(Regex("""^\s*\d+(?:[.,]\d+)?\s*x\s*""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\(\s*\d+(?:[.,]\d+)?\s*x\s*\)$""", RegexOption.IGNORE_CASE), "")
            .trim()
            .ifBlank { trimmed }

        return if (abs(multiplier - 1.0) < 0.001) {
            cleanBase
        } else {
            "${formatMultiplier(multiplier)}x ($cleanBase)"
        }
    }

    private fun formatMultiplier(multiplier: Double): String = formatNumberCompact(multiplier)

    private fun formatNumberCompact(value: Double): String {
        val roundedTwo = round(value * 100.0) / 100.0
        val nearestInt = roundedTwo.roundToInt()
        return if (abs(roundedTwo - nearestInt.toDouble()) < 0.01) {
            nearestInt.toString()
        } else {
            val roundedOne = round(value * 10.0) / 10.0
            val oneInt = roundedOne.roundToInt()
            if (abs(roundedOne - oneInt.toDouble()) < 0.01) {
                oneInt.toString()
            } else {
                roundedOne.toString()
            }
        }
    }

    private fun roundOneDecimal(value: Double): Double = round(value * 10.0) / 10.0
}

/**
 * Resolves the [MealSlotType] for a [FoodItem] from explicit slot, timestamp, or legacy keywords.
 */
object MealSlotResolver {

    private val breakfastKeywords = listOf(
        "yumurta", "egg", "yulaf", "oat", "omlet", "menemen", "peynir",
        "zeytin", "simit", "kahvalt", "tost", "bal", "recel", "pancake", "pankek"
    )

    private val snackKeywords = listOf(
        "kahve", "espresso", "latte", "cay", "muz", "elma", "ceviz", "badem",
        "findik", "yogurt", "kefir", "protein bar", "whey", "cikolata",
        "kraker", "biscuit", "kuruyemis", "meyve"
    )

    private val dinnerKeywords = listOf(
        "aksam", "somon", "balik", "izgara et", "biftek", "kofte"
    )

    fun inferMealSlotFromHour(hour: Int): MealSlotType = when (hour) {
        in 5..10 -> MealSlotType.BREAKFAST
        in 11..15 -> MealSlotType.LUNCH
        in 16..17 -> MealSlotType.SNACK
        in 18..21 -> MealSlotType.DINNER
        else -> MealSlotType.SNACK
    }

    fun resolveItemSlot(item: FoodItem): MealSlotType {
        item.mealSlot?.let { return it }

        val ts = item.loggedAt
        if (ts != null && ts > 0L) {
            val hour = try {
                Instant.fromEpochMilliseconds(ts)
                    .toLocalDateTime(TimeZone.currentSystemDefault())
                    .hour
            } catch (_: Throwable) {
                null
            }
            if (hour != null) {
                return inferMealSlotFromHour(hour)
            }
        }

        val normalizedName = normalizeSearchText(item.name)
        if (breakfastKeywords.any { normalizedName.contains(it) }) return MealSlotType.BREAKFAST
        if (snackKeywords.any { normalizedName.contains(it) }) return MealSlotType.SNACK
        if (dinnerKeywords.any { normalizedName.contains(it) }) return MealSlotType.DINNER
        return MealSlotType.LUNCH
    }
}

/**
 * Normalizes Turkish and mixed-case text for instant local autocomplete and keyword matching.
 */
fun normalizeSearchText(input: String): String {
    if (input.isEmpty()) return ""
    val sb = StringBuilder(input.length)
    for (ch in input) {
        val mapped = when (ch) {
            'İ', 'I', 'ı' -> 'i'
            'ş', 'Ş' -> 's'
            'ğ', 'Ğ' -> 'g'
            'ü', 'Ü' -> 'u'
            'ö', 'Ö' -> 'o'
            'ç', 'Ç' -> 'c'
            else -> ch.lowercaseChar()
        }
        sb.append(mapped)
    }
    return sb.toString().trim()
}
