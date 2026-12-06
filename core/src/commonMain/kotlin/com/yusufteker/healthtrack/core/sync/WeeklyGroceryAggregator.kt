package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.data.CuratedRecipeCatalog
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.GroceryAisle
import com.yusufteker.healthtrack.core.model.MealRecipe
import com.yusufteker.healthtrack.core.model.MeasurementUnit
import com.yusufteker.healthtrack.core.model.WeeklyGroceryItem
import com.yusufteker.healthtrack.core.model.WeeklyMealPlan
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

/**
 * Aggregates every ingredient across all 7 days of a [WeeklyMealPlan],
 * multiplies by servings count and portion multipliers, converts compatible units,
 * and groups items by supermarket [GroceryAisle].
 */
object WeeklyGroceryAggregator {

    private val shortDaysTr = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    private val shortDaysEn = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    private fun shortDayNameForIso(dateIso: String, fallbackIndex: Int, language: AppLanguage): String {
        val dow = try {
            LocalDate.parse(dateIso.trim()).dayOfWeek
        } catch (_: Exception) {
            null
        }
        val ordinal = when (dow) {
            DayOfWeek.MONDAY -> 0
            DayOfWeek.TUESDAY -> 1
            DayOfWeek.WEDNESDAY -> 2
            DayOfWeek.THURSDAY -> 3
            DayOfWeek.FRIDAY -> 4
            DayOfWeek.SATURDAY -> 5
            DayOfWeek.SUNDAY -> 6
            null -> fallbackIndex.mod(7)
        }
        return if (language == AppLanguage.TR) shortDaysTr[ordinal] else shortDaysEn[ordinal]
    }

    private data class MutableAccumulator(
        val canonicalId: String,
        val iconKey: String,
        val displayName: String,
        val aisle: GroceryAisle,
        val unit: MeasurementUnit,
        var totalAmount: Double,
        val dayLabelsByIndex: MutableMap<Int, String>,
        var isPantryStaple: Boolean
    )

    fun aggregate(
        plan: WeeklyMealPlan,
        recipeLookup: (String) -> MealRecipe? = CuratedRecipeCatalog::getById,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): List<WeeklyGroceryItem> {
        val servings = plan.servingsCount.coerceAtLeast(1)
        val buckets = linkedMapOf<String, MutableAccumulator>()

        for (day in plan.days) {
            val dayShortLabel = shortDayNameForIso(day.dateIso, day.dayIndex, language)
            for (plannedMeal in day.meals) {
                val recipe = recipeLookup(plannedMeal.recipeId) ?: continue
                val totalScale = servings * plannedMeal.portionMultiplier

                for (ingredient in recipe.ingredients) {
                    val (normUnit, normAmount) = normalizeUnitForBucket(
                        unit = ingredient.unit,
                        amount = ingredient.amountPerServing * totalScale
                    )
                    val key = "${ingredient.canonicalId}_${normUnit.name}"
                    val existing = buckets[key]
                    if (existing != null) {
                        existing.totalAmount += normAmount
                        existing.dayLabelsByIndex[day.dayIndex] = dayShortLabel
                        existing.isPantryStaple = existing.isPantryStaple && ingredient.isPantryStaple
                    } else {
                        buckets[key] = MutableAccumulator(
                            canonicalId = ingredient.canonicalId,
                            iconKey = ingredient.iconKey,
                            displayName = ingredient.localizedName(language),
                            aisle = ingredient.aisle,
                            unit = normUnit,
                            totalAmount = normAmount,
                            dayLabelsByIndex = mutableMapOf(day.dayIndex to dayShortLabel),
                            isPantryStaple = ingredient.isPantryStaple
                        )
                    }
                }
            }
        }

        return buckets.entries
            .map { (key, acc) ->
                val days = acc.dayLabelsByIndex.entries.sortedBy { it.key }.map { it.value }
                val (displayUnit, displayAmount) = finalizeDisplayUnit(acc.unit, acc.totalAmount)
                WeeklyGroceryItem(
                    key = key,
                    canonicalId = acc.canonicalId,
                    iconKey = acc.iconKey,
                    displayName = acc.displayName,
                    totalAmount = displayAmount,
                    unit = displayUnit,
                    formattedAmount = displayUnit.formatAmount(displayAmount, language),
                    aisle = acc.aisle,
                    usedOnDays = days,
                    isPantryStaple = acc.isPantryStaple,
                    isChecked = key in plan.checkedGroceryKeys
                )
            }
            .sortedWith(
                compareBy<WeeklyGroceryItem>(
                    { it.isChecked },
                    { it.isPantryStaple },
                    { it.aisle.sortOrder },
                    { it.displayName.lowercase() }
                )
            )
    }

    /**
     * Unifies spoon measures (TBSP + TSP -> TSP) so ingredients like olive oil or honey
     * used in both tsp and tbsp across different recipes always merge into a single row.
     */
    private fun normalizeUnitForBucket(unit: MeasurementUnit, amount: Double): Pair<MeasurementUnit, Double> {
        return when (unit) {
            MeasurementUnit.TBSP -> MeasurementUnit.TSP to (amount * 3.0)
            else -> unit to amount
        }
    }

    private fun finalizeDisplayUnit(unit: MeasurementUnit, amount: Double): Pair<MeasurementUnit, Double> {
        return when (unit) {
            MeasurementUnit.TSP -> if (amount >= 3.0) MeasurementUnit.TBSP to (amount / 3.0) else unit to amount
            else -> unit to amount
        }
    }

    fun formatShareableText(
        plan: WeeklyMealPlan,
        items: List<WeeklyGroceryItem>,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): String {
        val header = trEn(
            "🛒 Haftalık Alışveriş Listesi (${plan.servingsCount} Kişilik)",
            "🛒 Weekly Grocery List (${plan.servingsCount} Servings)",
            language
        )
        val remaining = items.filterNot { it.isChecked }
        val grouped = remaining.groupBy { it.aisle }.entries.sortedBy { it.key.sortOrder }

        val sb = StringBuilder()
        sb.appendLine(header)
        sb.appendLine()
        for ((aisle, aisleItems) in grouped) {
            sb.appendLine("${aisle.emoji} ${aisle.localizedLabel(language)}")
            for (item in aisleItems) {
                sb.appendLine("• ${item.displayName} — ${item.formattedAmount}")
            }
            sb.appendLine()
        }
        if (plan.customGroceryItems.isNotEmpty()) {
            sb.appendLine(trEn("📝 Eklenenler", "📝 Custom Items", language))
            for (custom in plan.customGroceryItems) {
                sb.appendLine("• $custom")
            }
        }
        return sb.toString().trim()
    }
}
