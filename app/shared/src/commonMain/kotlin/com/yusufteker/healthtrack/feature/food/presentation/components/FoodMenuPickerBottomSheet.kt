package com.yusufteker.healthtrack.feature.food.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.MealPreferencesCatalog
import com.yusufteker.healthtrack.core.network.FoodAiResultDto
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import kotlin.math.roundToInt

private enum class MenuFilterTab(val titleTr: String, val titleEn: String) {
    ALL("Tümü", "All"),
    ALLERGEN_FREE("🛡️ Alerjensiz", "🛡️ Allergen-Free"),
    FITS_GOAL("✨ Hedefime Uyanlar", "✨ Fits Goal"),
    HIGH_PROTEIN("💪 Yüksek Protein", "💪 High Protein")
}

private fun matchedAllergensFor(
    item: FoodItem,
    excludedIngredients: Set<String>
): List<String> {
    if (excludedIngredients.isEmpty()) return emptyList()
    val haystack = "${item.name} ${item.formattedPortion}"
    return excludedIngredients.filter { key ->
        MealPreferencesCatalog.matchesText(haystack, key)
    }
}

private val portionMultipliers = listOf(0.5, 1.0, 1.5, 2.0)

private fun scaleMenuItem(item: FoodItem, multiplier: Double): FoodItem {
    if (multiplier == 1.0) return item
    val factorLabel = if (multiplier == 0.5) "0.5x" else if (multiplier == 1.5) "1.5x" else "2x"
    val basePortion = item.formattedPortion.ifBlank { "1 Porsiyon" }
    return item.copy(
        formattedPortion = "$factorLabel · $basePortion",
        calories = (item.calories * multiplier).roundToInt().coerceAtLeast(0),
        proteinG = ((item.proteinG * multiplier) * 10.0).roundToInt() / 10.0,
        carbsG = ((item.carbsG * multiplier) * 10.0).roundToInt() / 10.0,
        fatG = ((item.fatG * multiplier) * 10.0).roundToInt() / 10.0,
        fiberG = ((item.fiberG * multiplier) * 10.0).roundToInt() / 10.0,
        micronutrients = item.micronutrients.map { micro ->
            micro.copy(amount = ((micro.amount * multiplier) * 10.0).roundToInt() / 10.0)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodMenuPickerBottomSheet(
    aiResult: FoodAiResultDto,
    remainingCalories: Int,
    remainingProteinG: Double,
    excludedIngredients: Set<String> = emptySet(),
    onDismiss: () -> Unit,
    onConfirmSelected: (List<FoodItem>) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        containerColor = if (isDark) HealthColors.SurfaceContainerHigh else MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        FoodMenuPickerSheetContent(
            aiResult = aiResult,
            remainingCalories = remainingCalories,
            remainingProteinG = remainingProteinG,
            excludedIngredients = excludedIngredients,
            onDismiss = onDismiss,
            onConfirmSelected = onConfirmSelected
        )
    }
}

@Composable
fun FoodMenuPickerSheetContent(
    aiResult: FoodAiResultDto,
    remainingCalories: Int,
    remainingProteinG: Double,
    onDismiss: () -> Unit,
    onConfirmSelected: (List<FoodItem>) -> Unit,
    modifier: Modifier = Modifier,
    excludedIngredients: Set<String> = emptySet()
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val scrollState = rememberScrollState()

    val hasAllergens = excludedIngredients.isNotEmpty()
    var activeFilter by remember(aiResult) { mutableStateOf(MenuFilterTab.ALL) }
    LaunchedEffect(hasAllergens) {
        if (!hasAllergens && activeFilter == MenuFilterTab.ALLERGEN_FREE) {
            activeFilter = MenuFilterTab.ALL
        }
    }

    val availableFilters = remember(hasAllergens) {
        if (hasAllergens) {
            listOf(
                MenuFilterTab.ALL,
                MenuFilterTab.ALLERGEN_FREE,
                MenuFilterTab.FITS_GOAL,
                MenuFilterTab.HIGH_PROTEIN
            )
        } else {
            listOf(
                MenuFilterTab.ALL,
                MenuFilterTab.FITS_GOAL,
                MenuFilterTab.HIGH_PROTEIN
            )
        }
    }

    val selectedMultipliers = remember(aiResult) { mutableStateMapOf<Int, Double>() }
    var isSubmitting by remember { mutableStateOf(false) }

    val indexedItems = remember(aiResult) {
        aiResult.items.mapIndexed { index, item -> index to item }
    }

    val allergenMatchesByIndex = remember(indexedItems, excludedIngredients) {
        indexedItems.associate { (idx, item) ->
            idx to matchedAllergensFor(item, excludedIngredients)
        }
    }

    val allergenLabelsByIndex = remember(allergenMatchesByIndex, lang) {
        allergenMatchesByIndex.mapValues { (_, keys) ->
            keys.map { key -> MealPreferencesCatalog.localizedLabel(key, lang) }
        }
    }

    val safeGoalCutoff = remainingCalories.coerceAtLeast(350)
    val filteredItems = remember(indexedItems, activeFilter, safeGoalCutoff, allergenMatchesByIndex) {
        when (activeFilter) {
            MenuFilterTab.ALL -> indexedItems
            MenuFilterTab.ALLERGEN_FREE -> indexedItems.filter { (idx, _) ->
                allergenMatchesByIndex[idx].isNullOrEmpty()
            }
            MenuFilterTab.FITS_GOAL -> indexedItems.filter { (idx, item) ->
                item.calories <= safeGoalCutoff && allergenMatchesByIndex[idx].isNullOrEmpty()
            }
            MenuFilterTab.HIGH_PROTEIN -> indexedItems.filter { (_, item) -> item.proteinG >= 20.0 }
        }
    }

    val selectedItems = remember(indexedItems, selectedMultipliers.toMap()) {
        indexedItems.mapNotNull { (idx, item) ->
            val mult = selectedMultipliers[idx] ?: return@mapNotNull null
            scaleMenuItem(item, mult)
        }
    }

    val selectedCalories = selectedItems.sumOf { it.calories }
    val selectedProtein = selectedItems.sumOf { it.proteinG }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearFocusOnTap()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(scrollState)
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Header ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(HealthColors.Primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestaurantMenu,
                            contentDescription = null,
                            tint = HealthColors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = str(
                                "Menüden ${aiResult.items.size} Seçenek",
                                "${aiResult.items.size} Menu Options"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = str(
                                "Yediklerini veya seçtiklerini kutucuklara dokunup ekle",
                                "Tap the boxes to select what you want to log"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp).bounceClick()
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = str("Kapat", "Close"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ── Remaining Daily Goal Strip ──
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) Color(0xFF101926) else HealthColors.Primary.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = str("Günlük kalan hedefin:", "Remaining daily goal:"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$remainingCalories kcal · ${remainingProteinG.roundToInt()}g P",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = HealthColors.Primary
                    )
                }
            }

            // ── AI Menu Summary ──
            if (aiResult.summary.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HealthColors.Primary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = HealthColors.Primary,
                            modifier = Modifier.size(15.dp).padding(top = 2.dp)
                        )
                        Text(
                            text = aiResult.summary,
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // ── Filter Chips ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableFilters.forEach { tab ->
                    val selected = activeFilter == tab
                    FilterChip(
                        selected = selected,
                        onClick = { activeFilter = tab },
                        label = {
                            Text(
                                text = str(tab.titleTr, tab.titleEn),
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            // ── 2-Column Selectable Box Grid ("Kutu Kutu") ──
            if (filteredItems.isEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = str(
                            "Bu filtreye uyan menü seçeneği bulunamadı. 'Tümü' sekmesine dönebilirsin.",
                            "No menu options match this filter. Switch back to 'All'."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredItems.chunked(2).forEach { rowPair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowPair.forEach { (itemIndex, item) ->
                                val activeMult = selectedMultipliers[itemIndex]
                                val isSelected = activeMult != null
                                val matchedAllergenLabels = allergenLabelsByIndex[itemIndex].orEmpty()
                                MenuOptionBoxCard(
                                    item = item,
                                    isSelected = isSelected,
                                    multiplier = activeMult ?: 1.0,
                                    remainingCalories = remainingCalories,
                                    matchedAllergenLabels = matchedAllergenLabels,
                                    isDark = isDark,
                                    onToggleSelect = {
                                        if (isSelected) {
                                            selectedMultipliers.remove(itemIndex)
                                        } else {
                                            selectedMultipliers[itemIndex] = 1.0
                                        }
                                    },
                                    onMultiplierChange = { newMult ->
                                        selectedMultipliers[itemIndex] = newMult
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            if (rowPair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (aiResult.disclaimer.isNotBlank()) {
                Text(
                    text = "ℹ️ ${aiResult.disclaimer}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    fontSize = 11.sp
                )
            }
        }

        // ── Sticky Footer ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selectedItems.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = str(
                            "${selectedItems.size} yemek seçildi",
                            "${selectedItems.size} dishes selected"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val overGoal = selectedCalories - remainingCalories
                    Text(
                        text = if (remainingCalories > 0 && overGoal > 0) {
                            "$selectedCalories kcal (+${overGoal}) · ${selectedProtein.roundToInt()}g P"
                        } else {
                            "$selectedCalories kcal · ${selectedProtein.roundToInt()}g P"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (remainingCalories > 0 && overGoal > 0) Color(0xFFF59E0B) else HealthColors.Primary
                    )
                }
            }

            Button(
                onClick = {
                    if (!isSubmitting && selectedItems.isNotEmpty()) {
                        isSubmitting = true
                        onConfirmSelected(selectedItems)
                    }
                },
                enabled = selectedItems.isNotEmpty() && !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .bounceClick(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HealthColors.Primary,
                    contentColor = Color.White
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = str("Ekleniyor...", "Adding..."),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedItems.isEmpty()) {
                            str("En az 1 seçenek seç", "Select at least 1 dish")
                        } else {
                            str(
                                "Seçilenleri Günlüğe Ekle (${selectedItems.size})",
                                "Add Selected to Log (${selectedItems.size})"
                            )
                        },
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuOptionBoxCard(
    item: FoodItem,
    isSelected: Boolean,
    multiplier: Double,
    remainingCalories: Int,
    matchedAllergenLabels: List<String> = emptyList(),
    isDark: Boolean,
    onToggleSelect: () -> Unit,
    onMultiplierChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val displayCal = (item.calories * multiplier).roundToInt()
    val displayProt = (item.proteinG * multiplier).roundToInt()
    val displayCarbs = (item.carbsG * multiplier).roundToInt()
    val displayFat = (item.fatG * multiplier).roundToInt()
    val hasAllergenWarning = matchedAllergenLabels.isNotEmpty()

    val containerColor by animateColorAsState(
        when {
            isSelected -> HealthColors.Primary.copy(alpha = if (isDark) 0.18f else 0.11f)
            isDark -> Color(0xFF141B2B)
            else -> Color(0xFFF6F8FC)
        }
    )
    val borderColor by animateColorAsState(
        when {
            isSelected -> HealthColors.Primary
            hasAllergenWarning -> Color(0xFFEF4444).copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        }
    )

    val (fitLabel, fitColor) = when {
        hasAllergenWarning -> {
            val label = if (matchedAllergenLabels.size == 1) {
                "🚫 ${matchedAllergenLabels.first()}"
            } else {
                "🚫 ${matchedAllergenLabels.first()} +${matchedAllergenLabels.size - 1}"
            }
            label to Color(0xFFEF4444)
        }
        remainingCalories <= 0 -> str("🍽️ Menü", "🍽️ Dish") to MaterialTheme.colorScheme.onSurfaceVariant
        displayCal <= remainingCalories && displayProt >= 20 ->
            str("✨ En Uygun", "✨ Best Match") to Color(0xFF10B981)
        displayCal <= remainingCalories ->
            str("🟢 Hedefe Uygun", "🟢 Fits Goal") to Color(0xFF06B6D4)
        else ->
            str("⚠️ +${displayCal - remainingCalories} kcal fazla", "⚠️ +${displayCal - remainingCalories} kcal over") to Color(0xFFF59E0B)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(if (isSelected) 1.6.dp else 1.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggleSelect)
            .bounceClick()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            lineHeight = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 6.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) HealthColors.Primary
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "$displayCal kcal",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "${displayProt}g P · ${displayCarbs}g K · ${displayFat}g Y",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = fitColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = fitLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = fitColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            if (isSelected) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    portionMultipliers.forEach { mult ->
                        val active = multiplier == mult
                        val label = when (mult) {
                            0.5 -> "½"
                            1.0 -> "1x"
                            1.5 -> "1.5"
                            else -> "2x"
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) HealthColors.Primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onMultiplierChange(mult) }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
