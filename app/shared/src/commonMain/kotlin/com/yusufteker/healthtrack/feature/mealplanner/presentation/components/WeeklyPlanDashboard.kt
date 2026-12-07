package com.yusufteker.healthtrack.feature.mealplanner.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.data.SeasonalProduceCatalog
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.MealPlannerWeeklyQuota
import com.yusufteker.healthtrack.core.model.MealRecipe
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.PlannedMealSlot
import com.yusufteker.healthtrack.core.model.WeeklyMealPlan
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.math.roundToInt

private val FavoriteRose = Color(0xFFF43F5E)
private val SeasonalGreen = Color(0xFF10B981)
private val ProGold = Color(0xFFF59E0B)

@Composable
fun WeeklyPlanDashboard(
    plan: WeeklyMealPlan,
    selectedDayIndex: Int,
    recipesById: Map<String, MealRecipe>,
    groceryCount: Int,
    favoriteRecipeIds: Set<String>,
    currentSeasonalMonth: Int,
    onSelectDay: (Int) -> Unit,
    onOpenRecipe: (dayIndex: Int, slot: MealSlotType, recipeId: String) -> Unit,
    onSwapMeal: (dayIndex: Int, slot: MealSlotType, recipeId: String) -> Unit,
    onLogMeal: (dayIndex: Int, slot: MealSlotType, recipeId: String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenGroceryList: () -> Unit,
    onOpenSeasonalProduce: () -> Unit,
    onStartNewWizard: () -> Unit,
    weeklyQuota: MealPlannerWeeklyQuota = MealPlannerWeeklyQuota(),
    onOpenQuotaInfo: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val language = appLang()
    val shortDays = if (language == AppLanguage.TR) {
        listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    val currentDay = plan.days.getOrNull(selectedDayIndex) ?: plan.days.firstOrNull()
    val dayRecipes = currentDay?.meals.orEmpty().mapNotNull { slot ->
        recipesById[slot.recipeId]?.let { slot to it }
    }

    val dayCalories = dayRecipes.sumOf { (slot, r) -> (r.caloriesPerServing * slot.portionMultiplier).roundToInt() }
    val dayProtein = dayRecipes.sumOf { (slot, r) -> r.proteinG * slot.portionMultiplier }
    val dayCarbs = dayRecipes.sumOf { (slot, r) -> r.carbsG * slot.portionMultiplier }
    val dayFat = dayRecipes.sumOf { (slot, r) -> r.fatG * slot.portionMultiplier }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ── Quick Hero Action Banner: Weekly Grocery + Seasonal + Re-plan (Single Compact Row) ──
        item(key = "grocery_banner") {
            val season = SeasonalProduceCatalog.seasonForMonth(currentSeasonalMonth)
            val isSeasonalActive = plan.preferSeasonalProduce

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = HealthColors.Primary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1.15f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenGroceryList)
                        .bounceClick()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(HealthColors.Primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = str("Alışveriş", "Grocery"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = str(
                                    "$groceryCount ürün • ${plan.servingsCount} kişi",
                                    "$groceryCount items • ${plan.servingsCount} ppl"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = HealthColors.Primary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSeasonalActive) SeasonalGreen.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = if (isSeasonalActive) BorderStroke(1.dp, SeasonalGreen.copy(alpha = 0.4f)) else null,
                    modifier = Modifier
                        .weight(0.62f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenSeasonalProduce)
                        .bounceClick()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 11.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = season.emoji, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = str("Mevsim", "Season"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSeasonalActive) SeasonalGreen else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val isPlanQuotaExhausted = !weeklyQuota.isPremium && !weeklyQuota.canCreateNewPlan
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isPlanQuotaExhausted) ProGold.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = if (isPlanQuotaExhausted) BorderStroke(1.dp, ProGold.copy(alpha = 0.45f)) else null,
                    modifier = Modifier
                        .weight(0.62f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onStartNewWizard)
                        .bounceClick()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 11.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isPlanQuotaExhausted) Icons.Default.WorkspacePremium else Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (isPlanQuotaExhausted) ProGold else HealthColors.Primary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = str("Yeni Plan", "Re-plan"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isPlanQuotaExhausted) ProGold else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // ── Free Weekly Quota Strip (non-Pro users) ──
        if (!weeklyQuota.isPremium) {
            item(key = "free_quota_strip") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                    border = BorderStroke(1.dp, ProGold.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenQuotaInfo)
                        .bounceClick()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = str(
                                "Ücretsiz Kota • Yeni Plan: ${weeklyQuota.plansRemaining}/${weeklyQuota.weeklyPlanLimit} • Değiştir: ${weeklyQuota.swapsRemaining}/${weeklyQuota.weeklySwapLimit}",
                                "Free Quota • New Plan: ${weeklyQuota.plansRemaining}/${weeklyQuota.weeklyPlanLimit} • Swap: ${weeklyQuota.swapsRemaining}/${weeklyQuota.weeklySwapLimit}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ProGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ProGold.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = ProGold,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "PRO",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ProGold
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── 7-Day Selector Strip ──
        item(key = "day_strip") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                plan.days.forEachIndexed { idx, day ->
                    val selected = idx == selectedDayIndex
                    val dayNum = day.dateIso.takeLast(2).trimStart('0').ifBlank { "${idx + 1}" }
                    val realWeekdayLabel = weekdayShortLabel(day.dateIso, idx, shortDays)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) HealthColors.Primary
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectDay(idx) }
                            .bounceClick()
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = realWeekdayLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White.copy(alpha = 0.88f)
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                            Text(
                                text = dayNum,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // ── Daily Macro Summary Card (1 Serving) ──
        item(key = "daily_macros") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MacroMiniStat(
                        label = str("Kalori", "Calories"),
                        value = "$dayCalories",
                        sub = "/ ${plan.dailyCalorieTarget}",
                        accent = HealthColors.Primary
                    )
                    MacroMiniStat(
                        label = str("Protein", "Protein"),
                        value = "${dayProtein.roundToInt()}g",
                        sub = "/ ${plan.dailyProteinTargetG.roundToInt()}g",
                        accent = Color(0xFF10B981)
                    )
                    MacroMiniStat(
                        label = str("Karb", "Carbs"),
                        value = "${dayCarbs.roundToInt()}g",
                        sub = str("1 kişi", "1 pers"),
                        accent = Color(0xFFF59E0B)
                    )
                    MacroMiniStat(
                        label = str("Yağ", "Fat"),
                        value = "${dayFat.roundToInt()}g",
                        sub = str("1 kişi", "1 pers"),
                        accent = Color(0xFFEC4899)
                    )
                }
            }
        }

        // ── Day's Planned Meals ──
        items(dayRecipes, key = { (slot, r) -> "${selectedDayIndex}_${slot.slot.name}_${r.id}" }) { (plannedSlot, recipe) ->
            PlannedMealCard(
                plannedSlot = plannedSlot,
                recipe = recipe,
                servingsCount = plan.servingsCount,
                isFavorite = recipe.id in favoriteRecipeIds,
                isPremium = weeklyQuota.isPremium,
                swapsRemaining = weeklyQuota.swapsRemaining,
                canSwapWithoutPro = weeklyQuota.canSwapMeal,
                onOpenDetail = { onOpenRecipe(selectedDayIndex, plannedSlot.slot, recipe.id) },
                onSwap = { onSwapMeal(selectedDayIndex, plannedSlot.slot, recipe.id) },
                onLogToDiary = { onLogMeal(selectedDayIndex, plannedSlot.slot, recipe.id) },
                onToggleFavorite = { onToggleFavorite(recipe.id) }
            )
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

private fun weekdayShortLabel(dateIso: String, fallbackIdx: Int, shortDays: List<String>): String {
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
        null -> fallbackIdx.mod(7)
    }
    return shortDays.getOrElse(ordinal) { "G${fallbackIdx + 1}" }
}

@Composable
private fun MacroMiniStat(
    label: String,
    value: String,
    sub: String,
    accent: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = accent
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
            fontSize = 10.sp
        )
    }
}

@Composable
private fun PlannedMealCard(
    plannedSlot: PlannedMealSlot,
    recipe: MealRecipe,
    servingsCount: Int,
    isFavorite: Boolean,
    isPremium: Boolean,
    swapsRemaining: Int,
    canSwapWithoutPro: Boolean,
    onOpenDetail: () -> Unit,
    onSwap: () -> Unit,
    onLogToDiary: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val language = appLang()
    val scaledCalories = (recipe.caloriesPerServing * plannedSlot.portionMultiplier).roundToInt()
    val scaledProtein = (recipe.proteinG * plannedSlot.portionMultiplier).roundToInt()
    val slotEmoji = when (plannedSlot.slot) {
        MealSlotType.BREAKFAST -> "🌅"
        MealSlotType.LUNCH -> "☀️"
        MealSlotType.DINNER -> "🌙"
        MealSlotType.SNACK -> "🍎"
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenDetail)
            .bounceClick(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Photo Header with Slot Badge & Macros Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                RecipeArtwork(
                    recipe = recipe,
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                    emojiSize = 54.sp,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0x660B0F19),
                                0.45f to Color.Transparent,
                                1.0f to Color(0xCC0B0F19)
                            )
                        )
                )

                // Slot Pill (Top-Start)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xB80B0F19),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "$slotEmoji ${plannedSlot.slot.localizedLabel(language)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Prep Time Pill + Favorite Heart Button (Top-End)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xB80B0F19)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${recipe.totalTimeMinutes} ${str("dk", "min")}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xB80B0F19))
                            .clickable(onClick = onToggleFavorite)
                            .bounceClick(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = str(
                                if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle",
                                if (isFavorite) "Remove from favorites" else "Add to favorites"
                            ),
                            tint = if (isFavorite) FavoriteRose else Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // Bottom overlay title + calories
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = recipe.localizedTitle(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = HealthColors.Primary
                    ) {
                        Text(
                            text = "$scaledCalories kcal",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Bottom Meta & Actions Row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val applianceText = if (recipe.requiredAppliances.isEmpty()) {
                        str("Pişirmesiz", "No-Cook")
                    } else {
                        recipe.requiredAppliances.joinToString(" • ") { it.localizedLabel(language) }
                    }
                    Text(
                        text = "💪 ${scaledProtein}g P  •  🍳 $applianceText  •  👥 ${servingsCount}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Swap Meal Button
                    val isSwapLocked = !isPremium && !canSwapWithoutPro
                    val swapLabel = when {
                        isPremium -> str("Değiştir", "Swap")
                        canSwapWithoutPro -> str("Değiştir ($swapsRemaining)", "Swap ($swapsRemaining)")
                        else -> str("Değiştir • PRO", "Swap • PRO")
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSwapLocked) ProGold.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = if (isSwapLocked) BorderStroke(1.dp, ProGold.copy(alpha = 0.45f)) else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onSwap)
                            .bounceClick()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSwapLocked) Icons.Default.WorkspacePremium else Icons.Default.SwapHoriz,
                                contentDescription = null,
                                tint = if (isSwapLocked) ProGold else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = swapLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSwapLocked) ProGold else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Log to Food Diary Button (consistent action: every tap adds once + shows toast)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = HealthColors.Primary.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onLogToDiary)
                            .bounceClick()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = str("Günlüğe Ekle", "Log Meal"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = HealthColors.Primary
                            )
                        }
                    }
                }
            }
        }
    }
}
