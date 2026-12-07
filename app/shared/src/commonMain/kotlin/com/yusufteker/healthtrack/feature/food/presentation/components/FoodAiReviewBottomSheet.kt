package com.yusufteker.healthtrack.feature.food.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.MealHealthEvaluation
import com.yusufteker.healthtrack.core.model.MealHealthEvaluator
import com.yusufteker.healthtrack.core.model.MealHealthTier
import com.yusufteker.healthtrack.core.model.Micronutrient
import com.yusufteker.healthtrack.core.network.FoodAiResultDto
import com.yusufteker.healthtrack.feature.food.presentation.FoodScanTarget
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.LocalSpotlightController
import com.yusufteker.healthtrack.ui.components.SpotlightInlineGuideBubble
import com.yusufteker.healthtrack.ui.components.SpotlightTargetId
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import kotlin.math.roundToInt

private data class PortionSpec(
    val baseAmount: Double?,
    val unit: String,
    val isWeightOrVolume: Boolean
)

private data class EditableReviewItemState(
    val baseItem: FoodItem,
    val spec: PortionSpec,
    val nameText: String,
    val amountText: String,
    val portionText: String
)

private fun formatEditableNumber(value: Double): String {
    val rounded = (value * 10.0).roundToInt() / 10.0
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        rounded.toString()
    }
}

private fun parsePortionSpec(portion: String): PortionSpec {
    val trimmed = portion.trim()
    val weightMatch = Regex(
        """(\d+(?:[.,]\d+)?)\s*(g|gr|gram|ml|lt|l)\b""",
        RegexOption.IGNORE_CASE
    ).find(trimmed)
    if (weightMatch != null) {
        val rawNum = weightMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
        val rawUnit = weightMatch.groupValues[2].lowercase()
        if (rawNum != null && rawNum > 0.0) {
            return when (rawUnit) {
                "lt", "l" -> PortionSpec(rawNum * 1000.0, "ml", isWeightOrVolume = true)
                "ml" -> PortionSpec(rawNum, "ml", isWeightOrVolume = true)
                else -> PortionSpec(rawNum, "g", isWeightOrVolume = true)
            }
        }
    }

    val genericMatch = Regex("""^(\d+(?:[.,]\d+)?)\s*(.+)$""").find(trimmed)
    if (genericMatch != null) {
        val num = genericMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
        val unit = genericMatch.groupValues[2].trim()
        if (num != null && num > 0.0 && unit.isNotBlank()) {
            return PortionSpec(num, unit, isWeightOrVolume = false)
        }
    }

    return PortionSpec(baseAmount = null, unit = "", isWeightOrVolume = false)
}

private fun resolveEditableFoodItem(entry: EditableReviewItemState): FoodItem {
    val finalName = entry.nameText.trim().ifBlank { entry.baseItem.name }
    val baseAmount = entry.spec.baseAmount
    if (baseAmount != null && baseAmount > 0.0) {
        val newAmount = entry.amountText.replace(',', '.').toDoubleOrNull()
        if (newAmount != null && newAmount > 0.0) {
            val factor = newAmount / baseAmount
            val formattedNum = formatEditableNumber(newAmount)
            val resolvedPortion = if (entry.spec.isWeightOrVolume) {
                "$formattedNum${entry.spec.unit}"
            } else {
                "$formattedNum ${entry.spec.unit}"
            }
            return entry.baseItem.copy(
                name = finalName,
                formattedPortion = resolvedPortion,
                calories = (entry.baseItem.calories * factor).roundToInt().coerceAtLeast(0),
                proteinG = ((entry.baseItem.proteinG * factor) * 10.0).roundToInt() / 10.0,
                carbsG = ((entry.baseItem.carbsG * factor) * 10.0).roundToInt() / 10.0,
                fatG = ((entry.baseItem.fatG * factor) * 10.0).roundToInt() / 10.0,
                fiberG = ((entry.baseItem.fiberG * factor) * 10.0).roundToInt() / 10.0,
                micronutrients = entry.baseItem.micronutrients.map { micro ->
                    micro.copy(amount = ((micro.amount * factor) * 10.0).roundToInt() / 10.0)
                }
            )
        }
        return entry.baseItem.copy(name = finalName)
    }

    return entry.baseItem.copy(
        name = finalName,
        formattedPortion = entry.portionText.trim().ifBlank { entry.baseItem.formattedPortion }
    )
}

internal fun deriveDefaultDishName(
    summary: String,
    items: List<FoodItem>,
    language: AppLanguage
): String {
    val cleanSummary = summary.trim().trimEnd('.', ',', ';')
    if (cleanSummary.isNotBlank() &&
        cleanSummary.length <= 55 &&
        !cleanSummary.contains('\n') &&
        !cleanSummary.contains(". ")
    ) {
        return cleanSummary
    }
    val names = items.map { it.name.trim() }.filter { it.isNotBlank() }.distinct()
    return when {
        names.isEmpty() -> trEn("Karışık Öğün", "Mixed Meal", language)
        names.size <= 3 -> names.joinToString(" & ")
        else -> "${names.take(2).joinToString(", ")} +${names.size - 2}"
    }
}

internal fun mergeFoodItemsIntoSingleDish(
    dishName: String,
    items: List<FoodItem>,
    language: AppLanguage
): FoodItem {
    val safeItems = items.ifEmpty { return FoodItem(name = dishName, formattedPortion = trEn("1 Porsiyon", "1 Serving", language), calories = 0) }
    val finalName = dishName.trim().ifBlank { deriveDefaultDishName("", safeItems, language) }

    val totalCalories = safeItems.sumOf { it.calories }.coerceAtLeast(0)
    val totalProtein = ((safeItems.sumOf { it.proteinG }) * 10.0).roundToInt() / 10.0
    val totalCarbs = ((safeItems.sumOf { it.carbsG }) * 10.0).roundToInt() / 10.0
    val totalFat = ((safeItems.sumOf { it.fatG }) * 10.0).roundToInt() / 10.0
    val totalFiber = ((safeItems.sumOf { it.fiberG }) * 10.0).roundToInt() / 10.0

    // Merge micronutrients cleanly by normalized name + unit
    val microMap = linkedMapOf<String, Micronutrient>()
    for (item in safeItems) {
        for (m in item.micronutrients) {
            val key = "${m.name.trim().lowercase()}_${m.unit.trim().lowercase()}"
            val existing = microMap[key]
            microMap[key] = if (existing == null) {
                m
            } else {
                existing.copy(amount = ((existing.amount + m.amount) * 10.0).roundToInt() / 10.0)
            }
        }
    }

    // Compute clean combined weight if most ingredients are weight/volume
    val parsedSpecs = safeItems.map { parsePortionSpec(it.formattedPortion) }
    val weightVolumeTotal = parsedSpecs.filter { it.isWeightOrVolume && it.baseAmount != null }
        .sumOf { it.baseAmount ?: 0.0 }
    val allWeightOrVolume = parsedSpecs.all { it.isWeightOrVolume && it.baseAmount != null }
    val unitSuffix = if (parsedSpecs.all { it.unit == "ml" }) "ml" else "g"
    val itemCountLabel = trEn("${safeItems.size} malzeme", "${safeItems.size} items", language)

    val portionLabel = if (allWeightOrVolume && weightVolumeTotal > 0.0) {
        "${formatEditableNumber(weightVolumeTotal)}$unitSuffix ($itemCountLabel)"
    } else {
        "${trEn("1 Porsiyon", "1 Serving", language)} ($itemCountLabel)"
    }

    val first = safeItems.first()
    return FoodItem(
        id = first.id,
        name = finalName,
        formattedPortion = portionLabel,
        calories = totalCalories,
        proteinG = totalProtein,
        carbsG = totalCarbs,
        fatG = totalFat,
        fiberG = totalFiber,
        micronutrients = microMap.values.toList(),
        iconKey = first.iconKey ?: "meal",
        mealSlot = first.mealSlot,
        loggedAt = first.loggedAt
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodAiReviewBottomSheet(
    aiResult: FoodAiResultDto,
    target: FoodScanTarget = FoodScanTarget.DAILY_MEAL,
    onDismiss: () -> Unit,
    onConfirm: (List<FoodItem>) -> Unit,
    onSaveToInventory: ((List<FoodItem>) -> Unit)? = null,
    onSaveSingleItemToInventory: ((FoodItem) -> Unit)? = null,
    onSwitchToMenuPicker: (() -> Unit)? = null
) {
    val spotlightController = LocalSpotlightController.current
    val isOnboardingGuide = spotlightController?.activeTargetId == SpotlightTargetId.FOOD_REVIEW_CONFIRM &&
        target == FoodScanTarget.DAILY_MEAL
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { targetValue ->
            !isOnboardingGuide || targetValue != SheetValue.Hidden
        }
    )
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val scrollState = rememberScrollState()

    var isConfirming by remember { mutableStateOf(false) }
    var isSavingInventory by remember { mutableStateOf(false) }

    val editableEntries = remember(aiResult) {
        mutableStateListOf<EditableReviewItemState>().apply {
            addAll(
                aiResult.items.map { item ->
                    val spec = parsePortionSpec(item.formattedPortion)
                    EditableReviewItemState(
                        baseItem = item,
                        spec = spec,
                        nameText = item.name,
                        amountText = spec.baseAmount?.let(::formatEditableNumber).orEmpty(),
                        portionText = item.formattedPortion
                    )
                }
            )
        }
    }

    var mergeAsSingleDish by remember(aiResult) {
        mutableStateOf(target == FoodScanTarget.DAILY_MEAL && aiResult.items.size >= 2)
    }
    var mergedDishName by remember(aiResult) {
        mutableStateOf(deriveDefaultDishName(aiResult.summary, aiResult.items, lang))
    }

    val resolvedItems = editableEntries.map(::resolveEditableFoodItem)
    val finalItemsToConfirm = if (mergeAsSingleDish && resolvedItems.size >= 2) {
        listOf(mergeFoodItemsIntoSingleDish(mergedDishName, resolvedItems, lang))
    } else {
        resolvedItems
    }
    val totalCalories = if (resolvedItems.isNotEmpty()) resolvedItems.sumOf { it.calories } else aiResult.totalCalories
    val totalProtein = resolvedItems.sumOf { it.proteinG }
    val totalCarbs = resolvedItems.sumOf { it.carbsG }
    val totalFat = resolvedItems.sumOf { it.fatG }

    ModalBottomSheet(
        onDismissRequest = { if (!isOnboardingGuide) onDismiss() },
        sheetState = sheetState,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        containerColor = if (isDark) HealthColors.SurfaceContainerHigh else MaterialTheme.colorScheme.surface,
        dragHandle = if (isOnboardingGuide) null else {
            { BottomSheetDefaults.DragHandle() }
        },
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = !isOnboardingGuide),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clearFocusOnTap()
                .padding(horizontal = 20.dp)
                .padding(top = if (isOnboardingGuide) 18.dp else 0.dp)
        ) {
            // Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .then(
                        if (isOnboardingGuide) {
                            Modifier.pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            }
                        } else {
                            Modifier
                        }
                    )
                    .verticalScroll(scrollState, enabled = !isOnboardingGuide)
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sheet Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(HealthColors.Primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (target == FoodScanTarget.INVENTORY) Icons.Default.Inventory2 else Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (target == FoodScanTarget.INVENTORY) {
                                    str("AI Envanter & Ürün Analizi 🏷️", "AI Inventory & Product Analysis 🏷️")
                                } else {
                                    str("AI Besin Analizi ✨", "AI Nutrition Analysis ✨")
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (target == FoodScanTarget.INVENTORY) {
                                    str(
                                        "Tespit edilen ürünleri inceleyip envanterinize kaydedin",
                                        "Review detected items and save them to your inventory"
                                    )
                                } else {
                                    str(
                                        "Tespit edilen besinleri inceleyip onaylayın",
                                        "Review and confirm detected foods"
                                    )
                                },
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

                // AI Meal Health Score & Encouraging Quote Banner
                if (target == FoodScanTarget.DAILY_MEAL) {
                    val healthEvaluation = remember(resolvedItems, totalCalories, aiResult.summary) {
                        MealHealthEvaluator.evaluate(
                            items = resolvedItems,
                            totalCalories = totalCalories,
                            summary = aiResult.summary
                        )
                    }
                    MealHealthScoreBanner(evaluation = healthEvaluation)
                }

                // AI Summary Banner
                if (aiResult.summary.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = HealthColors.Primary.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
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

                // Total Calories & Macros Overview Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = str("Toplam Kalori", "Total Calories"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$totalCalories kcal",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MacroBadge(label = "P", value = "${totalProtein.toInt()}g", color = Color(0xFF38BDF8))
                                MacroBadge(label = str("K", "C"), value = "${totalCarbs.toInt()}g", color = Color(0xFFFBBF24))
                                MacroBadge(label = str("Y", "F"), value = "${totalFat.toInt()}g", color = Color(0xFFF87171))
                            }
                        }
                    }
                }

                // Single Composite Dish Merge Card (when 2+ ingredients are detected)
                if (editableEntries.size >= 2 && !isOnboardingGuide) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (mergeAsSingleDish) HealthColors.Primary.copy(alpha = 0.11f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            1.dp,
                            if (mergeAsSingleDish) HealthColors.Primary.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { mergeAsSingleDish = !mergeAsSingleDish },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = str("Tek Yemek Olarak Ekle", "Combine as Single Dish"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = str(
                                            "${editableEntries.size} malzeme tek satırda birleştirilir (gramajları aşağıdan düzenleyebilirsiniz)",
                                            "Merges ${editableEntries.size} ingredients into 1 meal (you can adjust weights below)"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = mergeAsSingleDish,
                                    onCheckedChange = { mergeAsSingleDish = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = HealthColors.Primary
                                    )
                                )
                            }

                            if (mergeAsSingleDish) {
                                OutlinedTextField(
                                    value = mergedDishName,
                                    onValueChange = { mergedDishName = it },
                                    label = {
                                        Text(
                                            str("Yemek Adı", "Dish Name"),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Items Section Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = str("Ayrıştırılan Öğeler (${aiResult.items.size})", "Parsed Items (${aiResult.items.size})"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (onSwitchToMenuPicker != null && target == FoodScanTarget.DAILY_MEAL && aiResult.items.size >= 3 && !isOnboardingGuide) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = HealthColors.Primary.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(onClick = onSwitchToMenuPicker)
                                .bounceClick()
                        ) {
                            Text(
                                text = str("🍽️ Kutu Kutu Seç", "🍽️ Pick Boxes"),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = HealthColors.Primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Food Items List
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    editableEntries.forEachIndexed { index, entry ->
                        val resolvedItem = resolvedItems.getOrNull(index) ?: entry.baseItem
                        ReviewFoodItemCard(
                            entry = entry,
                            resolvedItem = resolvedItem,
                            initiallyExpanded = target == FoodScanTarget.INVENTORY && editableEntries.size == 1 && !isOnboardingGuide,
                            allowEditing = !isOnboardingGuide,
                            onNameChange = { updatedName ->
                                editableEntries[index] = entry.copy(nameText = updatedName)
                            },
                            onAmountChange = { updatedAmount ->
                                editableEntries[index] = entry.copy(amountText = updatedAmount)
                            },
                            onPortionChange = { updatedPortion ->
                                editableEntries[index] = entry.copy(portionText = updatedPortion)
                            },
                            onSaveToInventory = onSaveSingleItemToInventory?.let { action ->
                                { action(resolvedItem) }
                            }
                        )
                    }
                }

                // Disclaimer
                if (aiResult.disclaimer.isNotBlank()) {
                    Text(
                        text = "ℹ️ ${aiResult.disclaimer}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // Fixed Sticky Footer for Action Buttons (always visible & easily clickable)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.Transparent
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (target == FoodScanTarget.INVENTORY) {
                        // Primary: Envanterime Kaydet
                        Button(
                            onClick = {
                                if (!isSavingInventory && !isConfirming) {
                                    isSavingInventory = true
                                    if (onSaveToInventory != null) {
                                        onSaveToInventory(finalItemsToConfirm)
                                    } else {
                                        onConfirm(finalItemsToConfirm)
                                    }
                                }
                            },
                            enabled = !isSavingInventory && !isConfirming,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .bounceClick(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary)
                        ) {
                            if (isSavingInventory) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = str("Kaydediliyor...", "Saving..."),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.BookmarkAdd,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (aiResult.items.size > 1) {
                                        str(
                                            "Tümünü Envanterime Kaydet (${aiResult.items.size})",
                                            "Save All to My Inventory (${aiResult.items.size})"
                                        )
                                    } else {
                                        str("Ürünü Envanterime Kaydet", "Save Product to Inventory")
                                    },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Secondary: Günlüğe de Ekle & Vazgeç
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                enabled = !isSavingInventory && !isConfirming,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .bounceClick(),
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(str("Vazgeç", "Cancel"), color = MaterialTheme.colorScheme.onSurface)
                            }

                            OutlinedButton(
                                onClick = {
                                    if (!isConfirming && !isSavingInventory) {
                                        isConfirming = true
                                        onConfirm(finalItemsToConfirm)
                                    }
                                },
                                enabled = !isConfirming && !isSavingInventory,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 46.dp)
                                    .bounceClick(),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.5f))
                            ) {
                                if (isConfirming) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = HealthColors.Primary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = str("Ekleniyor...", "Adding..."),
                                        color = HealthColors.Primary,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Restaurant,
                                        contentDescription = null,
                                        tint = HealthColors.Primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = str("Günlüğe de Ekle", "Also Add to Log"),
                                        color = HealthColors.Primary,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    } else {
                        if (isOnboardingGuide) {
                            SpotlightInlineGuideBubble(
                                badge = str("3/4 • AI ÖZET PANELİ", "3/4 • AI REVIEW SHEET"),
                                title = str("Besinleri Kontrol Et ve Onayla", "Review & Confirm Foods"),
                                description = str(
                                    "Gemini her yiyeceği kalori ve makrolarıyla ayırdı. Şimdi 'Onayla ve Günlüğe Ekle'ye dokun ve kalori barının değiştiğini gör!",
                                    "Gemini split each item with calories and macros. Tap 'Confirm & Add to Log' below to watch your calorie bars update!"
                                ),
                                pointingDown = true
                            )
                        }

                        // Primary: Onayla ve Günlüğe Ekle
                        Button(
                            onClick = {
                                if (!isConfirming && !isSavingInventory) {
                                    isConfirming = true
                                    onConfirm(finalItemsToConfirm)
                                }
                            },
                            enabled = !isConfirming && !isSavingInventory,
                            border = if (isOnboardingGuide) {
                                androidx.compose.foundation.BorderStroke(2.dp, Color.White.copy(alpha = 0.85f))
                            } else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .bounceClick(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary)
                        ) {
                            if (isConfirming) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = str("Günlüğe Ekleniyor...", "Adding to Log..."),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = str("Onayla ve Günlüğe Ekle", "Confirm & Add to Log"),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Secondary: Vazgeç & Envantere de Ekle (hidden during guided onboarding)
                        if (!isOnboardingGuide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                enabled = !isConfirming && !isSavingInventory,
                                modifier = Modifier
                                    .weight(0.95f)
                                    .heightIn(min = 46.dp)
                                    .bounceClick(),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = str("Vazgeç", "Cancel"),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            if (onSaveToInventory != null) {
                                OutlinedButton(
                                    onClick = {
                                        if (!isSavingInventory && !isConfirming) {
                                            isSavingInventory = true
                                            onSaveToInventory(finalItemsToConfirm)
                                        }
                                    },
                                    enabled = !isSavingInventory && !isConfirming,
                                    modifier = Modifier
                                        .weight(1.55f)
                                        .heightIn(min = 46.dp)
                                        .bounceClick(),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.5f))
                                ) {
                                    if (isSavingInventory) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = HealthColors.Primary,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = str("Kaydediliyor...", "Saving..."),
                                            color = HealthColors.Primary,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.BookmarkAdd,
                                            contentDescription = null,
                                            tint = HealthColors.Primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = str("Envantere de Ekle", "Add to Inventory"),
                                            color = HealthColors.Primary,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MealHealthScoreBanner(
    evaluation: MealHealthEvaluation,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val isHealthy = evaluation.isHealthyCelebrationWorthy

    val primaryAccent = when (evaluation.tier) {
        MealHealthTier.EXCELLENT -> Color(0xFF10B981)
        MealHealthTier.BALANCED -> Color(0xFFF59E0B)
        MealHealthTier.FLEXIBLE -> Color(0xFFFB7185)
    }
    val secondaryAccent = when (evaluation.tier) {
        MealHealthTier.EXCELLENT -> Color(0xFFFACC15)
        MealHealthTier.BALANCED -> Color(0xFF38BDF8)
        MealHealthTier.FLEXIBLE -> Color(0xFFF97316)
    }

    val scoreProgress = remember(evaluation.score) { Animatable(0f) }
    val cardScale = remember(evaluation.score) { Animatable(if (isHealthy) 0.90f else 0.97f) }

    LaunchedEffect(evaluation.score) {
        scoreProgress.snapTo(0f)
        scoreProgress.animateTo(
            targetValue = (evaluation.score / 100f).coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(evaluation.score, isHealthy) {
        if (isHealthy) {
            cardScale.snapTo(0.90f)
            cardScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        } else {
            cardScale.snapTo(1f)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "meal_health_sparkle")
    val sparkleScale by infiniteTransition.animateFloat(
        initialValue = if (isHealthy) 0.95f else 1f,
        targetValue = if (isHealthy) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_pulse"
    )

    val displayedScore = (scoreProgress.value * 100f).roundToInt().coerceIn(0, 100)
    val highlights = evaluation.localizedHighlights(lang)

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = cardScale.value
                scaleY = cardScale.value
            },
        shape = RoundedCornerShape(18.dp),
        borderWidth = if (isHealthy) 1.5.dp else 1.dp,
        borderGradient = listOf(
            primaryAccent.copy(alpha = if (isHealthy) 0.72f else 0.42f),
            secondaryAccent.copy(alpha = if (isHealthy) 0.48f else 0.25f)
        ),
        backgroundColor = primaryAccent.copy(alpha = if (isHealthy) 0.11f else 0.06f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Animated Score Ring
            Box(
                modifier = Modifier.size(66.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 6.dp.toPx()
                    drawArc(
                        color = primaryAccent.copy(alpha = 0.18f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(primaryAccent, secondaryAccent, primaryAccent)
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * scoreProgress.value,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$displayedScore",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        color = primaryAccent,
                        lineHeight = 20.sp
                    )
                    Text(
                        text = "/100",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 11.sp
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = primaryAccent.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, primaryAccent.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = primaryAccent,
                                modifier = Modifier
                                    .size(13.dp)
                                    .graphicsLayer {
                                        scaleX = sparkleScale
                                        scaleY = sparkleScale
                                    }
                            )
                            Text(
                                text = evaluation.localizedBadgeTitle(lang),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = primaryAccent
                            )
                        }
                    }
                }

                Text(
                    text = evaluation.localizedQuote(lang),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (highlights.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        highlights.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                                border = BorderStroke(0.8.dp, primaryAccent.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = tag,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroBadge(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun ReviewFoodItemCard(
    entry: EditableReviewItemState,
    resolvedItem: FoodItem,
    initiallyExpanded: Boolean,
    allowEditing: Boolean,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onPortionChange: (String) -> Unit,
    onSaveToInventory: (() -> Unit)? = null
) {
    var isSaved by remember { mutableStateOf(false) }
    var isEditing by remember(entry.baseItem) { mutableStateOf(initiallyExpanded) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = resolvedItem.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = resolvedItem.formattedPortion,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${resolvedItem.calories} kcal",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = HealthColors.Primary
                    )
                    if (allowEditing) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isEditing) {
                                HealthColors.Primary.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { isEditing = !isEditing }
                                .bounceClick()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = if (isEditing) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isEditing) str("Tamam", "Done") else str("Düzenle", "Edit"),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isEditing) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Inline Editor: Product Name + Default Serving Size / Weight Scaling
            if (isEditing && allowEditing) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = entry.nameText,
                        onValueChange = onNameChange,
                        label = { Text(str("Ürün / Öğün Adı", "Product / Meal Name")) },
                        placeholder = {
                            Text(
                                text = entry.baseItem.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        supportingText = {
                            Text(
                                text = str(
                                    "Boş bırakırsan önerilen ad (${entry.baseItem.name}) kullanılır",
                                    "Leave blank to keep suggested name (${entry.baseItem.name})"
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (entry.spec.baseAmount != null) {
                        OutlinedTextField(
                            value = entry.amountText,
                            onValueChange = onAmountChange,
                            label = {
                                Text(
                                    str(
                                        "Varsayılan Ölçü (${entry.spec.unit})",
                                        "Default Size (${entry.spec.unit})"
                                    )
                                )
                            },
                            suffix = { Text(entry.spec.unit, fontWeight = FontWeight.Bold) },
                            supportingText = {
                                Text(
                                    text = str(
                                        "Ölçü değişince kalori ve makrolar otomatik ölçeklenir (${entry.baseItem.formattedPortion} → ${resolvedItem.formattedPortion})",
                                        "Calories & macros scale automatically (${entry.baseItem.formattedPortion} → ${resolvedItem.formattedPortion})"
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (entry.spec.isWeightOrVolume) {
                            val quickAmounts = if (entry.spec.unit == "ml") {
                                listOf("100", "200", "250", "330", "500")
                            } else {
                                listOf("30", "45", "50", "60", "100")
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                quickAmounts.forEach { preset ->
                                    val isSelected = entry.amountText.replace(',', '.') == preset
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (isSelected) {
                                            HealthColors.Primary.copy(alpha = 0.2f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) {
                                                HealthColors.Primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                            }
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { onAmountChange(preset) }
                                    ) {
                                        Text(
                                            text = "$preset${entry.spec.unit}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = entry.portionText,
                            onValueChange = onPortionChange,
                            label = { Text(str("Varsayılan Ölçü / Porsiyon", "Default Serving Size")) },
                            placeholder = { Text(entry.baseItem.formattedPortion) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Macros row + Single item inventory save button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Protein: ${formatEditableNumber(resolvedItem.proteinG)}g",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "•",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        text = str(
                            "Karb: ${formatEditableNumber(resolvedItem.carbsG)}g",
                            "Carbs: ${formatEditableNumber(resolvedItem.carbsG)}g"
                        ),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "•",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        text = str(
                            "Yağ: ${formatEditableNumber(resolvedItem.fatG)}g",
                            "Fat: ${formatEditableNumber(resolvedItem.fatG)}g"
                        ),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (onSaveToInventory != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSaved) HealthColors.Primary.copy(alpha = 0.25f) else HealthColors.Primary.copy(alpha = 0.12f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = !isSaved, onClick = {
                                isSaved = true
                                onSaveToInventory()
                            })
                            .bounceClick()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Check else Icons.Default.BookmarkAdd,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isSaved) str("Eklendi ✓", "Added ✓") else str("Envantere Ekle", "Add to Inventory"),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = HealthColors.Primary
                            )
                        }
                    }
                }
            }

            // Micronutrients if present
            if (resolvedItem.micronutrients.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    resolvedItem.micronutrients.take(3).forEach { micro ->
                        Text(
                            text = "${micro.name}: ${micro.amount}${micro.unit}",
                            fontSize = 10.sp,
                            color = HealthColors.Secondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(HealthColors.Secondary.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
