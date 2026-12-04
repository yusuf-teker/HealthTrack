package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.FoodLog
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.utils.MealSlotResolver
import com.yusufteker.healthtrack.core.utils.normalizeSearchText
import com.yusufteker.healthtrack.core.utils.shiftDateIso

data class MealRoutineSuggestion(
    val slot: MealSlotType,
    val items: List<FoodItem>,
    val totalCalories: Int,
    val matchDaysCount: Int,
    val isFromYesterdayFallback: Boolean = false
)

/**
 * Learns recurring meals per [MealSlotType] over the past 14 days so users can log
 * their typical breakfast/lunch/dinner/snack with a single tap and zero AI quota.
 */
object MealRoutineEngine {

    private data class RoutineBucket(
        val distinctDates: MutableSet<String> = mutableSetOf(),
        var latestDate: String = "",
        var latestItem: FoodItem
    )

    fun buildSuggestion(
        allFoodLogs: List<FoodLog>,
        selectedDate: String,
        activeSlot: MealSlotType,
        todayItemsInSlot: List<FoodItem>
    ): MealRoutineSuggestion? {
        if (todayItemsInSlot.isNotEmpty()) return null

        val cutoffDate = shiftDateIso(selectedDate, -14)
        val pastLogs = allFoodLogs
            .filter { !it.isDeleted && it.date >= cutoffDate && it.date < selectedDate }
            .sortedBy { it.date }

        if (pastLogs.isEmpty()) return null

        val buckets = linkedMapOf<String, RoutineBucket>()
        pastLogs.forEach { log ->
            log.items.forEach { item ->
                if (item.name.isBlank()) return@forEach
                if (MealSlotResolver.resolveItemSlot(item) != activeSlot) return@forEach
                val key = normalizeSearchText(item.name)
                if (key.isBlank()) return@forEach
                val existing = buckets[key]
                if (existing == null) {
                    buckets[key] = RoutineBucket(
                        distinctDates = mutableSetOf(log.date),
                        latestDate = log.date,
                        latestItem = item
                    )
                } else {
                    existing.distinctDates.add(log.date)
                    if (log.date >= existing.latestDate) {
                        existing.latestDate = log.date
                        existing.latestItem = item
                    }
                }
            }
        }

        val recurring = buckets.values
            .filter { it.distinctDates.size >= 2 }
            .sortedWith(
                compareByDescending<RoutineBucket> { it.distinctDates.size }
                    .thenByDescending { it.latestDate }
            )
            .take(3)

        if (recurring.isNotEmpty()) {
            val items = recurring.map { it.latestItem.copy(mealSlot = activeSlot) }
            return MealRoutineSuggestion(
                slot = activeSlot,
                items = items,
                totalCalories = items.sumOf { it.calories },
                matchDaysCount = recurring.maxOf { it.distinctDates.size },
                isFromYesterdayFallback = false
            )
        }

        val yesterdayIso = shiftDateIso(selectedDate, -1)
        val yesterdayItems = pastLogs
            .filter { it.date == yesterdayIso }
            .flatMap { it.items }
            .filter { it.name.isNotBlank() && MealSlotResolver.resolveItemSlot(it) == activeSlot }
            .distinctBy { normalizeSearchText(it.name) }
            .take(3)
            .map { it.copy(mealSlot = activeSlot) }

        if (yesterdayItems.isNotEmpty()) {
            return MealRoutineSuggestion(
                slot = activeSlot,
                items = yesterdayItems,
                totalCalories = yesterdayItems.sumOf { it.calories },
                matchDaysCount = 1,
                isFromYesterdayFallback = true
            )
        }

        return null
    }
}
