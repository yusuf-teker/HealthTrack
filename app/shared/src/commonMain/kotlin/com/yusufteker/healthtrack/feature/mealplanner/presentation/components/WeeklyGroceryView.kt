package com.yusufteker.healthtrack.feature.mealplanner.presentation.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.core.model.WeeklyGroceryItem
import com.yusufteker.healthtrack.core.model.WeeklyMealPlan
import com.yusufteker.healthtrack.core.sync.WeeklyGroceryAggregator
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

private val DoneGreen = Color(0xFF10B981)

@Composable
fun WeeklyGroceryView(
    plan: WeeklyMealPlan,
    items: List<WeeklyGroceryItem>,
    onToggleItem: (String) -> Unit,
    onSetOwnedAmount: (key: String, ownedAmount: Double) -> Unit,
    onAddCustomItem: (String) -> Unit,
    onRemoveCustomItem: (String) -> Unit,
    onSendToPlanora: () -> Unit,
    onCopiedFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    var customInput by remember { mutableStateOf("") }

    val readyCount = items.count { it.isReady }
    val toBuyCount = (items.size - readyCount).coerceAtLeast(0)
    val totalCount = items.size.coerceAtLeast(1)
    val progress = (readyCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)

    val groupedByAisle = remember(items) {
        items
            .groupBy { it.aisle }
            .entries
            .sortedBy { it.key.sortOrder }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .imePadding()
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ── Summary & Progress Card ──
            item(key = "grocery_progress") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = str(
                                    "7 Günlük Toplam Liste (${plan.servingsCount} Kişilik)",
                                    "7-Day Master List (${plan.servingsCount} Servings)"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = str(
                                    "$readyCount / ${items.size} malzeme hazır • $toBuyCount alınacak",
                                    "$readyCount / ${items.size} items ready • $toBuyCount to buy"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = str(
                                    "Evde olanları alttaki çubuktan düş, sadece eksikleri al",
                                    "Slide what you have at home to see only what you need to buy"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = HealthColors.Primary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            color = DoneGreen,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                }
            }

            // ── Grouped Supermarket Aisles ──
            groupedByAisle.forEach { (aisle, aisleItems) ->
                item(key = "aisle_${aisle.name}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${aisle.emoji} ${aisle.localizedLabel(language)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${aisleItems.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(aisleItems, key = { it.key }) { item ->
                    GroceryIngredientRow(
                        item = item,
                        onToggle = { onToggleItem(item.key) },
                        onSetOwnedAmount = { owned -> onSetOwnedAmount(item.key, owned) }
                    )
                }
            }

            // ── Custom Added Items ──
            if (plan.customGroceryItems.isNotEmpty()) {
                item(key = "custom_header") {
                    Text(
                        text = str("📝 Eklediğin Ürünler", "📝 Your Extra Items"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(plan.customGroceryItems, key = { "custom_$it" }) { custom ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "• $custom",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onRemoveCustomItem(custom) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = str("Sil", "Remove"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ── Add Extra Custom Item Row ──
            item(key = "add_custom_input") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = { customInput = it },
                        placeholder = {
                            Text(
                                text = str("Ekstra ürün ekle (örn: Soda, kahve)...", "Add extra item (e.g., Coffee)..."),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (customInput.isNotBlank()) {
                                    onAddCustomItem(customInput)
                                    customInput = ""
                                }
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilledIconButton(
                        onClick = {
                            if (customInput.isNotBlank()) {
                                onAddCustomItem(customInput)
                                customInput = ""
                            }
                        },
                        enabled = customInput.isNotBlank(),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = HealthColors.Primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.size(48.dp).bounceClick()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = str("Ekle", "Add"))
                    }
                }
            }
        }

        // ── Bottom Action Bar: Copy + Send to Planora ──
        val copiedMsg = str("Alışveriş listesi panoya kopyalandı!", "Grocery list copied to clipboard!")
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val text = WeeklyGroceryAggregator.formatShareableText(plan, items, language)
                        clipboardManager.setText(AnnotatedString(text))
                        onCopiedFeedback(copiedMsg)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.9f).height(48.dp).bounceClick()
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = str("Kopyala", "Copy"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onSendToPlanora,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6366F1),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1.3f).height(48.dp).bounceClick()
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = str("Planora'ya Gönder", "Send to Planora"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun GroceryIngredientRow(
    item: WeeklyGroceryItem,
    onToggle: () -> Unit,
    onSetOwnedAmount: (Double) -> Unit
) {
    val language = appLang()
    var localOwned by remember(item.key, item.ownedAmount, item.totalAmount) {
        mutableStateOf(item.ownedAmount.coerceIn(0.0, item.totalAmount.coerceAtLeast(0.0)))
    }
    val liveRemaining = (item.totalAmount - localOwned).coerceAtLeast(0.0)
    val liveFullyOwned = item.totalAmount > 0.0 && liveRemaining <= 0.001
    val isDone = item.isChecked || liveFullyOwned
    val hasPartialOwned = localOwned > 0.001 && !liveFullyOwned

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isDone) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .alpha(if (isDone) 0.68f else 1f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Checkbox Circle
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDone) DoneGreen
                            else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Ingredient Small Icon
                IngredientThumbIcon(
                    iconKey = item.iconKey,
                    aisle = item.aisle,
                    size = 36.dp
                )

                // Name & Days Used
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.usedOnDays.isNotEmpty()) {
                        Text(
                            text = item.usedOnDays.joinToString(", "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Aggregated / Remaining Quantity Badge
                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            item.isChecked -> MaterialTheme.colorScheme.surfaceVariant
                            liveFullyOwned -> DoneGreen.copy(alpha = 0.16f)
                            else -> HealthColors.Primary.copy(alpha = 0.14f)
                        }
                    ) {
                        Text(
                            text = when {
                                item.isChecked -> item.formattedAmount
                                liveFullyOwned -> str("Evde ✓", "Have all ✓")
                                hasPartialOwned -> item.unit.formatAmount(liveRemaining, language)
                                else -> item.formattedAmount
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = when {
                                item.isChecked -> MaterialTheme.colorScheme.onSurfaceVariant
                                liveFullyOwned -> DoneGreen
                                else -> HealthColors.Primary
                            },
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                    if (hasPartialOwned && !item.isChecked) {
                        Text(
                            text = "/ ${item.formattedAmount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp, end = 2.dp)
                        )
                    }
                }
            }

            // "At Home" Deduction Slider
            if (!item.isChecked && item.totalAmount > 0.0) {
                val ownedText = if (localOwned <= 0.001) {
                    "0"
                } else {
                    item.unit.formatAmount(localOwned, language)
                }
                val remainingText = item.unit.formatAmount(liveRemaining, language)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = str("🏠 Evde: $ownedText", "🏠 Home: $ownedText"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (localOwned > 0.001) DoneGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (liveFullyOwned) {
                                str("Tamam, almana gerek yok ✓", "All set at home ✓")
                            } else {
                                str("Alınacak: $remainingText", "To buy: $remainingText")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (liveFullyOwned) DoneGreen else HealthColors.Primary
                        )
                    }

                    Slider(
                        value = localOwned.toFloat().coerceIn(0f, item.totalAmount.toFloat().coerceAtLeast(0.01f)),
                        onValueChange = { raw ->
                            localOwned = WeeklyGroceryAggregator.snapOwnedAmount(
                                rawAmount = raw.toDouble(),
                                totalAmount = item.totalAmount,
                                unit = item.unit
                            )
                        },
                        onValueChangeFinished = {
                            onSetOwnedAmount(localOwned)
                        },
                        valueRange = 0f..item.totalAmount.toFloat().coerceAtLeast(0.01f),
                        colors = SliderDefaults.colors(
                            thumbColor = if (localOwned > 0.001) DoneGreen else HealthColors.Primary,
                            activeTrackColor = DoneGreen,
                            inactiveTrackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                    )
                }
            }
        }
    }
}
