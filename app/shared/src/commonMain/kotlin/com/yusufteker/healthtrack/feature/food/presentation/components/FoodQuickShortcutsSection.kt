package com.yusufteker.healthtrack.feature.food.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.FoodQuickShortcutsConfig
import com.yusufteker.healthtrack.core.model.QuickFoodShortcut
import com.yusufteker.healthtrack.core.model.QuickShortcutMode
import com.yusufteker.healthtrack.core.sync.QuickShortcutsResolver
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

/**
 * Compact 1-tap quick food strip shown inside the Food Meal Input card and mirrored
 * into the Home Screen Widget's AI Meal tab (2x3 pages).
 */
@Composable
fun FoodQuickShortcutsStrip(
    shortcuts: List<QuickFoodShortcut>,
    mode: QuickShortcutMode,
    onQuickAdd: (QuickFoodShortcut) -> Unit,
    onCustomizeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (shortcuts.isEmpty()) return
    val accent = HealthColors.Primary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val headerTitle = when (mode) {
                QuickShortcutMode.FREQUENT -> str("🔥 En Çok Tüketilenler", "🔥 Most Consumed")
                QuickShortcutMode.RECENT -> str("🕒 Son Eklenenler", "🕒 Recently Logged")
                QuickShortcutMode.CUSTOM -> str("★ Favori Yemeklerim", "★ My Favorite Foods")
            }
            Text(
                text = headerTitle,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accent.copy(alpha = 0.12f),
                border = BorderStroke(0.8.dp, accent.copy(alpha = 0.3f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onCustomizeClick)
                    .bounceClick()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = str("Düzenle", "Customize"),
                        tint = accent,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = str("Düzenle", "Customize"),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            shortcuts.forEach { shortcut ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.10f),
                    border = BorderStroke(
                        width = 0.9.dp,
                        color = if (shortcut.isPinned) accent.copy(alpha = 0.5f) else accent.copy(alpha = 0.24f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onQuickAdd(shortcut) }
                        .bounceClick()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = shortcut.emoji,
                            fontSize = 14.sp
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = shortcut.name,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "+${shortcut.calories} kcal • ${shortcut.portion}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomizeQuickFoodsBottomSheet(
    currentConfig: FoodQuickShortcutsConfig,
    candidates: List<QuickFoodShortcut>,
    onSave: (FoodQuickShortcutsConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = HealthColors.Primary

    var mode by remember(currentConfig) { mutableStateOf(currentConfig.mode) }
    var pinnedItems by remember(currentConfig) { mutableStateOf(currentConfig.pinnedItems) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddForm by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newPortion by remember { mutableStateOf("") }
    var newCalories by remember { mutableStateOf("") }
    var newProtein by remember { mutableStateOf("") }

    val filteredCandidates = remember(candidates, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) candidates
        else candidates.filter { it.name.lowercase().contains(q) }
    }

    fun togglePin(item: QuickFoodShortcut) {
        val norm = QuickShortcutsResolver.normalizeKey(item.name)
        val exists = pinnedItems.any { QuickShortcutsResolver.normalizeKey(it.name) == norm }
        pinnedItems = if (exists) {
            pinnedItems.filterNot { QuickShortcutsResolver.normalizeKey(it.name) == norm }
        } else if (pinnedItems.size < QuickShortcutsResolver.MAX_WIDGET_SHORTCUTS) {
            pinnedItems + item.copy(isPinned = true)
        } else {
            pinnedItems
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
            .clearFocusOnTap()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = str("Favori Yemeklerini Özelleştir", "Customize Favorite Foods"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = str(
                            "Seçtiklerin hem burada hem widget'taki AI Öğün sekmesinde (2×3) tek tıkla görünür.",
                            "Your picks appear both here and in your widget's AI Meal tab (2×3)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = str("Kapat", "Close"))
                }
            }

            // Mode selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val modes = listOf(
                    QuickShortcutMode.FREQUENT to str("En Çok Yenen", "Most Eaten"),
                    QuickShortcutMode.RECENT to str("Son Eklenen", "Recent"),
                    QuickShortcutMode.CUSTOM to str("Özel Seçim", "Custom Only")
                )
                modes.forEach { (itemMode, label) ->
                    val selected = mode == itemMode
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = if (selected) accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable { mode = itemMode }
                            .bounceClick()
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strFmt(
                            "Sabitlenen Favoriler ({0}/6)",
                            "Pinned Favorites ({0}/6)",
                            pinnedItems.size
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accent.copy(alpha = 0.14f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showAddForm = !showAddForm }
                            .bounceClick()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (showAddForm) Icons.Default.Close else Icons.Default.Add,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = str("Yeni Ekle", "Add New"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showAddForm) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newName,
                                onValueChange = { newName = it },
                                label = { Text(str("Yemek Adı (Örn: Filtre Kahve)", "Food Name (e.g. Oatmeal)")) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newPortion,
                                    onValueChange = { newPortion = it },
                                    label = { Text(str("Porsiyon", "Portion")) },
                                    placeholder = { Text(str("1 Porsiyon", "1 Serving")) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = newCalories,
                                    onValueChange = { newCalories = it.filter(Char::isDigit).take(4) },
                                    label = { Text(str("Kalori", "Calories")) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(0.8f)
                                )
                                OutlinedTextField(
                                    value = newProtein,
                                    onValueChange = { newProtein = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(5) },
                                    label = { Text(str("Prot (g)", "Prot (g)")) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(0.8f)
                                )
                            }
                            Button(
                                onClick = {
                                    val cleanName = newName.trim()
                                    val kcal = newCalories.toIntOrNull()?.coerceIn(1, 4000) ?: 0
                                    val prot = newProtein.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 250.0) ?: 0.0
                                    val portion = newPortion.trim().ifBlank { "1 Porsiyon" }
                                    if (cleanName.isNotBlank() && kcal > 0 && pinnedItems.size < QuickShortcutsResolver.MAX_WIDGET_SHORTCUTS) {
                                        val norm = QuickShortcutsResolver.normalizeKey(cleanName)
                                        val filtered = pinnedItems.filterNot {
                                            QuickShortcutsResolver.normalizeKey(it.name) == norm
                                        }
                                        pinnedItems = filtered + QuickFoodShortcut(
                                            id = "custom_f_${cleanName.hashCode()}",
                                            name = cleanName,
                                            portion = portion,
                                            calories = kcal,
                                            proteinG = prot,
                                            emoji = QuickShortcutsResolver.guessFoodEmoji(cleanName),
                                            isPinned = true
                                        )
                                        newName = ""
                                        newPortion = ""
                                        newCalories = ""
                                        newProtein = ""
                                        showAddForm = false
                                    }
                                },
                                enabled = newName.isNotBlank() && (newCalories.toIntOrNull() ?: 0) > 0 && pinnedItems.size < QuickShortcutsResolver.MAX_WIDGET_SHORTCUTS,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(str("Favorilere Ekle", "Add to Favorites"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (pinnedItems.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pinnedItems.forEach { pinned ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = accent.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("${pinned.emoji} ${pinned.name}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = str("Kaldır", "Remove"),
                                        tint = accent,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .clickable { togglePin(pinned) }
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(str("Geçmiş yemeklerde ara...", "Search logged & preset foods...")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                filteredCandidates.take(24).forEach { candidate ->
                    val norm = QuickShortcutsResolver.normalizeKey(candidate.name)
                    val isPinned = pinnedItems.any { QuickShortcutsResolver.normalizeKey(it.name) == norm }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isPinned) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            1.dp,
                            if (isPinned) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { togglePin(candidate) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(candidate.emoji, fontSize = 18.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = candidate.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${candidate.portion} • +${candidate.calories} kcal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (isPinned) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = null,
                                tint = if (isPinned) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onSave(
                        currentConfig.copy(
                            mode = mode,
                            pinnedItems = pinnedItems.take(QuickShortcutsResolver.MAX_WIDGET_SHORTCUTS)
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick()
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = str("Kaydet ve Widget'a Yansıt", "Save & Sync to Widget"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
