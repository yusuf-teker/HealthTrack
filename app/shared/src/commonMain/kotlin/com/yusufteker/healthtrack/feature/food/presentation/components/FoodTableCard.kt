package com.yusufteker.healthtrack.feature.food.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.utils.MealSlotResolver
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.CalorieTelemetryColors
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick

private val MEAL_SLOT_DISPLAY_ORDER = listOf(
    MealSlotType.BREAKFAST,
    MealSlotType.LUNCH,
    MealSlotType.DINNER,
    MealSlotType.SNACK
)

private fun MealSlotType.emoji(): String = when (this) {
    MealSlotType.BREAKFAST -> "☀️"
    MealSlotType.LUNCH -> "🍽️"
    MealSlotType.DINNER -> "🌙"
    MealSlotType.SNACK -> "🥜"
}

private fun MealSlotType.accentColor(): Color = when (this) {
    MealSlotType.BREAKFAST -> Color(0xFFF59E0B)
    MealSlotType.LUNCH -> Color(0xFF10B981)
    MealSlotType.DINNER -> Color(0xFF6366F1)
    MealSlotType.SNACK -> Color(0xFFEC4899)
}

/**
 * Daily Fuel Manifest Table grouped by meal slot with non-blocking AI progress,
 * swipe-to-delete (with Undo), tap-to-edit portion/slot, and 1-tap yesterday slot repeat.
 */
@Composable
fun FoodTableCard(
    items: List<FoodItem>,
    totalCalories: Int,
    summary: String?,
    targetCalories: Int = 2000,
    onRemoveItem: (String) -> Unit,
    onClearAll: (() -> Unit)? = null,
    onAddClick: (() -> Unit)? = null,
    pendingAiQueryText: String? = null,
    onCancelAi: (() -> Unit)? = null,
    onUpdateItem: ((String, FoodItem) -> Unit)? = null,
    onDuplicateItem: ((FoodItem) -> Unit)? = null,
    onSelectMealSlotForAdd: ((MealSlotType) -> Unit)? = null,
    yesterdayItemsBySlot: Map<MealSlotType, List<FoodItem>> = emptyMap(),
    onRepeatYesterdaySlot: ((MealSlotType) -> Unit)? = null,
    onEditingSheetVisibilityChanged: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    var showClearConfirmation by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<FoodItem?>(null) }

    LaunchedEffect(editingItem != null) {
        onEditingSheetVisibilityChanged?.invoke(editingItem != null)
    }

    editingItem?.let { targetItem ->
        EditFoodItemSheet(
            item = targetItem,
            onSave = { updated ->
                val itemId = targetItem.id.ifBlank { targetItem.name }
                onUpdateItem?.invoke(itemId, updated)
                editingItem = null
            },
            onDuplicate = onDuplicateItem,
            onDismiss = { editingItem = null }
        )
    }

    if (showClearConfirmation && onClearAll != null) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = {
                Text(
                    text = str("Tümünü Sil", "Delete All"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = str(
                        "Bugünkü tüm yemek kayıtlarını silmek istediğinize emin misiniz?",
                        "Are you sure you want to delete all meal logs for today?"
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirmation = false
                        onClearAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(str("Sil", "Delete"), color = MaterialTheme.colorScheme.onError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) {
                    Text(str("İptal", "Cancel"))
                }
            }
        )
    }

    val groupedBySlot = remember(items) {
        items.groupBy { MealSlotResolver.resolveItemSlot(it) }
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.RestaurantMenu,
                        contentDescription = null,
                        tint = HealthColors.Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = str("Günlük Öğün Dökümü", "Daily Meal Log"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (isDark) HealthColors.SurfaceContainerHigh else HealthColors.SurfaceVariantLight)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = str("${items.size} Öğe", "${items.size} Items"),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            softWrap = false,
                            maxLines = 1
                        )
                    }

                    if (items.isNotEmpty() && onClearAll != null) {
                        IconButton(
                            onClick = { showClearConfirmation = true },
                            modifier = Modifier.size(28.dp).bounceClick()
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = str("Tümünü Sil", "Delete All"),
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Non-Blocking Inline AI Analyzing Row
            if (!pendingAiQueryText.isNullOrBlank()) {
                Surface(
                    color = HealthColors.Primary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.size(26.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = HealthColors.Primary,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(24.dp)
                                )
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = HealthColors.Primary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = str("Yapay Zeka Analiz Ediyor...", "AI Analyzing in Background..."),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthColors.Primary
                                )
                                Text(
                                    text = "\"$pendingAiQueryText\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (onCancelAi != null) {
                            IconButton(
                                onClick = onCancelAi,
                                modifier = Modifier.size(28.dp).bounceClick()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = str("İptal", "Cancel"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // AI Summary box if available
            if (!summary.isNullOrBlank()) {
                Surface(
                    color = HealthColors.Primary.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = HealthColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Food Items Grouped by Meal Slot
            if (items.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = str("Henüz bu güne ait öğün eklenmedi.", "No meals logged for this day yet."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = str(
                            "Yukarıdan öğününü seçip yazabilir veya dünkü öğünlerini tek tıkla kopyalayabilirsin.",
                            "Select a meal slot above to log or tap yesterday's meals below."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )

                    val repeatableSlots = MEAL_SLOT_DISPLAY_ORDER.filter {
                        !yesterdayItemsBySlot[it].isNullOrEmpty()
                    }
                    if (repeatableSlots.isNotEmpty() && onRepeatYesterdaySlot != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeatableSlots.forEach { slot ->
                                val slotItems = yesterdayItemsBySlot[slot].orEmpty()
                                val kcal = slotItems.sumOf { it.calories }
                                YesterdaySlotRepeatPill(
                                    slot = slot,
                                    calories = kcal,
                                    onClick = { onRepeatYesterdaySlot(slot) }
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MEAL_SLOT_DISPLAY_ORDER.forEach { slot ->
                        val slotItems = groupedBySlot[slot].orEmpty()
                        if (slotItems.isNotEmpty()) {
                            val slotCalories = slotItems.sumOf { it.calories }
                            val slotColor = slot.accentColor()

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Slot Section Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = slot.emoji(),
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = slot.localizedLabel(lang),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = slotColor.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "$slotCalories kcal",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                fontWeight = FontWeight.Bold,
                                                color = slotColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    if (onSelectMealSlotForAdd != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(slotColor.copy(alpha = 0.14f))
                                                .clickable { onSelectMealSlotForAdd(slot) }
                                                .bounceClick(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = str("${slot.localizedLabel(lang)} ekle", "Add ${slot.localizedLabel(lang)}"),
                                                tint = slotColor,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }

                                // Slot Items with Swipe-to-Delete + Tap-to-Edit
                                slotItems.forEachIndexed { idx, item ->
                                    val itemKey = item.id.ifBlank { "${slot.name}_${item.name}_$idx" }
                                    key(itemKey) {
                                        SwipeableFoodTableRow(
                                            item = item,
                                            canEdit = onUpdateItem != null,
                                            onEditClick = {
                                                if (onUpdateItem != null) editingItem = item
                                            },
                                            onRemove = {
                                                onRemoveItem(item.id.ifBlank { item.name })
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Compact 1-tap Yesterday Slot Repeat Pills for still-empty slots
                    val emptyRepeatableSlots = MEAL_SLOT_DISPLAY_ORDER.filter { slot ->
                        groupedBySlot[slot].isNullOrEmpty() && !yesterdayItemsBySlot[slot].isNullOrEmpty()
                    }
                    if (emptyRepeatableSlots.isNotEmpty() && onRepeatYesterdaySlot != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            emptyRepeatableSlots.forEach { slot ->
                                val kcal = yesterdayItemsBySlot[slot].orEmpty().sumOf { it.calories }
                                YesterdaySlotRepeatPill(
                                    slot = slot,
                                    calories = kcal,
                                    onClick = { onRepeatYesterdaySlot(slot) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(4.dp))

                    // Total Calories Row
                    val calRatio = if (targetCalories > 0) totalCalories.toFloat() / targetCalories else 0f
                    val calColor = CalorieTelemetryColors.getColorForRatio(calRatio)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = str("Günün Toplam Kalorisi", "Daily Total Calories"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$totalCalories kcal",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = calColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YesterdaySlotRepeatPill(
    slot: MealSlotType,
    calories: Int,
    onClick: () -> Unit
) {
    val lang = appLang()
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .bounceClick()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = HealthColors.Primary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = str(
                    "Dünkü ${slot.localizedLabel(lang)} (+$calories kcal)",
                    "Yesterday's ${slot.localizedLabel(lang)} (+$calories kcal)"
                ),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableFoodTableRow(
    item: FoodItem,
    canEdit: Boolean,
    onEditClick: () -> Unit,
    onRemove: () -> Unit
) {
    var removedTriggered by remember { mutableStateOf(false) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart && !removedTriggered) {
                removedTriggered = true
                onRemove()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.85f))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = str("Sil", "Delete"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onError
                    )
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = str("Sil", "Delete"),
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        content = {
            FoodTableRowItem(
                item = item,
                canEdit = canEdit,
                onEditClick = onEditClick,
                onRemove = {
                    if (!removedTriggered) {
                        removedTriggered = true
                        onRemove()
                    }
                }
            )
        }
    )
}

@Composable
private fun FoodTableRowItem(
    item: FoodItem,
    canEdit: Boolean,
    onEditClick: () -> Unit,
    onRemove: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isDark) HealthColors.SurfaceContainerLowest.copy(alpha = 0.85f) else HealthColors.SurfaceVariantLight.copy(alpha = 0.75f))
            .then(
                if (canEdit) {
                    Modifier.clickable(onClick = onEditClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (item.iconKey != null) {
                FoodIconBadge(
                    iconKey = item.iconKey,
                    size = 28.dp,
                    tint = HealthColors.Primary
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(HealthColors.Primary)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (canEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.formattedPortion.isNotBlank()) {
                        Text(
                            text = item.formattedPortion,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    if (item.proteinG > 0.0 || item.carbsG > 0.0 || item.fatG > 0.0) {
                        Text(
                            text = "• P:${item.proteinG.toInt()} K:${item.carbsG.toInt()} Y:${item.fatG.toInt()}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    if (item.micronutrients.isNotEmpty()) {
                        Text(
                            text = str("• 🧬 ${item.micronutrients.size}", "• 🧬 ${item.micronutrients.size}"),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = HealthColors.Secondary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${item.calories} kcal",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )

            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(30.dp).bounceClick()
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = str("Sil", "Delete"),
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
