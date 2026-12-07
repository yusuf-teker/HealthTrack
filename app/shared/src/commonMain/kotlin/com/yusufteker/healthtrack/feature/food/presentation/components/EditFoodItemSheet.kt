package com.yusufteker.healthtrack.feature.food.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.utils.FoodPortionScaler
import com.yusufteker.healthtrack.core.utils.MealSlotResolver
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import kotlin.math.abs
import kotlin.math.round

private val QUICK_MULTIPLIERS = listOf(0.5, 0.75, 1.0, 1.25, 1.5, 2.0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditFoodItemSheet(
    item: FoodItem,
    onSave: (FoodItem) -> Unit,
    onDuplicate: ((FoodItem) -> Unit)? = null,
    onSaveToInventory: ((FoodItem) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedMultiplier by remember(item) { mutableStateOf(1.0) }
    var portionText by remember(item) { mutableStateOf(item.formattedPortion) }
    var caloriesText by remember(item) { mutableStateOf(item.calories.toString()) }
    var selectedSlot by remember(item) { mutableStateOf(MealSlotResolver.resolveItemSlot(item)) }
    var previewItem by remember(item) { mutableStateOf(item) }
    var savedToInventory by remember(item) { mutableStateOf(false) }

    fun buildFinalItem(): FoodItem {
        val finalCalories = caloriesText.toIntOrNull() ?: previewItem.calories
        return previewItem.copy(
            formattedPortion = portionText.trim().ifBlank { previewItem.formattedPortion },
            calories = finalCalories.coerceAtLeast(0),
            mealSlot = selectedSlot
        )
    }

    fun applyMultiplier(mult: Double) {
        selectedMultiplier = mult
        val scaled = FoodPortionScaler.scaleItem(item, mult)
        previewItem = scaled
        portionText = scaled.formattedPortion
        caloriesText = scaled.calories.toString()
    }

    fun applyManualCalories(newCaloriesRaw: String) {
        caloriesText = newCaloriesRaw.filter { it.isDigit() }
        val newCal = caloriesText.toIntOrNull()
        if (newCal != null && newCal >= 0 && item.calories > 0) {
            val ratio = newCal.toDouble() / item.calories.toDouble()
            previewItem = item.copy(
                formattedPortion = portionText.trim(),
                calories = newCal,
                proteinG = round(item.proteinG * ratio * 10.0) / 10.0,
                carbsG = round(item.carbsG * ratio * 10.0) / 10.0,
                fatG = round(item.fatG * ratio * 10.0) / 10.0,
                fiberG = round(item.fiberG * ratio * 10.0) / 10.0,
                micronutrients = item.micronutrients.map { m ->
                    m.copy(amount = round(m.amount * ratio * 10.0) / 10.0)
                }
            )
        } else if (newCal != null) {
            previewItem = previewItem.copy(calories = newCal, formattedPortion = portionText.trim())
        }
    }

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
            .clearFocusOnTap()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(HealthColors.Primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = HealthColors.Primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = str("Porsiyon & Öğün Düzenle", "Edit Portion & Meal Slot"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = str("Kapat", "Close"))
                }
            }

            // Live Macro Summary Pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = HealthColors.Primary.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${previewItem.calories} kcal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = HealthColors.Primary
                    )
                    Text(
                        text = "P: ${previewItem.proteinG}g · K: ${previewItem.carbsG}g · Y: ${previewItem.fatG}g",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Quick Portion Multipliers
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = str("Hızlı Porsiyon Ölçeği", "Quick Portion Scale"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QUICK_MULTIPLIERS.forEach { mult ->
                        val isSelected = abs(selectedMultiplier - mult) < 0.01
                        val label = when (mult) {
                            0.5 -> "0.5x"
                            0.75 -> "0.75x"
                            1.0 -> "1x"
                            1.25 -> "1.25x"
                            1.5 -> "1.5x"
                            2.0 -> "2x"
                            else -> "${mult}x"
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isSelected) {
                                HealthColors.Primary.copy(alpha = 0.20f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) HealthColors.Primary else Color.Transparent
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { applyMultiplier(mult) }
                                .bounceClick()
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Editable Portion & Calories
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = portionText,
                    onValueChange = {
                        portionText = it
                        previewItem = previewItem.copy(formattedPortion = it)
                    },
                    label = { Text(str("Porsiyon", "Portion")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { applyManualCalories(it) },
                    label = { Text(str("Kalori (kcal)", "Calories (kcal)")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            // Meal Slot Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = str("Öğün Grubu", "Meal Group"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealSlotType.entries.forEach { slot ->
                        val isSelected = selectedSlot == slot
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isSelected) {
                                HealthColors.Primary.copy(alpha = 0.20f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) HealthColors.Primary else Color.Transparent
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedSlot = slot }
                                .bounceClick()
                        ) {
                            Text(
                                text = slot.localizedLabel(lang),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Add to Inventory
            if (onSaveToInventory != null) {
                OutlinedButton(
                    onClick = {
                        savedToInventory = true
                        onSaveToInventory(buildFinalItem())
                    },
                    enabled = !savedToInventory,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (savedToInventory) {
                            HealthColors.Primary.copy(alpha = 0.65f)
                        } else {
                            HealthColors.Primary.copy(alpha = 0.45f)
                        }
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = HealthColors.Primary.copy(alpha = if (savedToInventory) 0.16f else 0.08f),
                        contentColor = HealthColors.Primary,
                        disabledContainerColor = HealthColors.Primary.copy(alpha = 0.16f),
                        disabledContentColor = HealthColors.Primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick()
                ) {
                    Icon(
                        imageVector = if (savedToInventory) Icons.Default.Check else Icons.Default.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (savedToInventory) {
                            str("Envantere Eklendi", "Added to Inventory")
                        } else {
                            str("Envantere Ekle", "Add to Inventory")
                        },
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (onDuplicate != null) {
                    OutlinedButton(
                        onClick = {
                            val toDuplicate = item.copy(mealSlot = selectedSlot)
                            onDuplicate(toDuplicate)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.9f).bounceClick()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = str("+1 Ekle", "+1 Copy"),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Button(
                    onClick = {
                        onSave(buildFinalItem())
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthColors.Primary,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.2f).bounceClick()
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = str("Güncelle", "Update"),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
