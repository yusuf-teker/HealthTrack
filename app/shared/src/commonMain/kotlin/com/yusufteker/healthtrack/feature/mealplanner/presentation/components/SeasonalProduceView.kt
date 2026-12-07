package com.yusufteker.healthtrack.feature.mealplanner.presentation.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.data.ProduceCategory
import com.yusufteker.healthtrack.core.data.SeasonalProduceCatalog
import com.yusufteker.healthtrack.core.data.SeasonalProduceItem
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick

private val DoneGreen = Color(0xFF10B981)

@Composable
fun SeasonalProduceView(
    selectedMonth: Int,
    currentMonth: Int,
    hasActivePlan: Boolean,
    existingCustomGroceryItems: List<String>,
    onSelectMonth: (Int) -> Unit,
    onAddToGrocery: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    var categoryFilter by remember { mutableStateOf<ProduceCategory?>(null) }

    val season = remember(selectedMonth) {
        SeasonalProduceCatalog.seasonForMonth(selectedMonth)
    }
    val seasonAccent = Color(season.accentHex)
    val monthItems = remember(selectedMonth) {
        SeasonalProduceCatalog.forMonth(selectedMonth)
    }
    val fruitsCount = remember(monthItems) {
        monthItems.count { it.category == ProduceCategory.FRUIT }
    }
    val vegetablesCount = remember(monthItems) {
        monthItems.count { it.category == ProduceCategory.VEGETABLE }
    }
    val filteredItems = remember(monthItems, categoryFilter) {
        val filter = categoryFilter
        if (filter == null) monthItems
        else monthItems.filter { it.category == filter }
    }
    val rows = remember(filteredItems) {
        filteredItems.chunked(2)
    }

    val monthListState = rememberLazyListState()
    LaunchedEffect(selectedMonth) {
        monthListState.animateScrollToItem((selectedMonth - 1).coerceIn(0, 11))
    }

    Column(modifier = modifier.fillMaxSize()) {
        // ── 12-Month Horizontal Selector Strip ──
        LazyRow(
            state = monthListState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items((1..12).toList(), key = { it }) { month ->
                val isSelected = month == selectedMonth
                val isCurrent = month == currentMonth
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) HealthColors.Primary
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = if (!isSelected && isCurrent) {
                        BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.6f))
                    } else null,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectMonth(month) }
                        .bounceClick()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = SeasonalProduceCatalog.monthShortName(month, language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        if (isCurrent) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else HealthColors.Primary)
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Season Hero Summary Card ──
            item(key = "season_hero") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(seasonAccent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = season.emoji, fontSize = 21.sp)
                                }
                                Column {
                                    Text(
                                        text = "${SeasonalProduceCatalog.monthName(selectedMonth, language)} • ${season.localizedLabel(language)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = str(
                                            "$fruitsCount meyve • $vegetablesCount sebze mevsiminde",
                                            "$fruitsCount fruits • $vegetablesCount veggies in season"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = seasonAccent
                                    )
                                }
                            }

                            if (selectedMonth == currentMonth) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = DoneGreen.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = str("Bu Ay", "This Month"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = DoneGreen,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = season.localizedTip(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ── Category Filter Row ──
            item(key = "category_filters") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryFilterChip(
                        label = str("Tümü (${monthItems.size})", "All (${monthItems.size})"),
                        selected = categoryFilter == null,
                        onClick = { categoryFilter = null }
                    )
                    CategoryFilterChip(
                        label = "${ProduceCategory.FRUIT.emoji} ${ProduceCategory.FRUIT.localizedLabel(language)} ($fruitsCount)",
                        selected = categoryFilter == ProduceCategory.FRUIT,
                        onClick = {
                            categoryFilter = if (categoryFilter == ProduceCategory.FRUIT) null else ProduceCategory.FRUIT
                        }
                    )
                    CategoryFilterChip(
                        label = "${ProduceCategory.VEGETABLE.emoji} ${ProduceCategory.VEGETABLE.localizedLabel(language)} ($vegetablesCount)",
                        selected = categoryFilter == ProduceCategory.VEGETABLE,
                        onClick = {
                            categoryFilter = if (categoryFilter == ProduceCategory.VEGETABLE) null else ProduceCategory.VEGETABLE
                        }
                    )
                }
            }

            // ── 2-Column Produce Grid ──
            items(rows, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { produce ->
                        val localizedName = produce.localizedName(language)
                        val alreadyInGrocery = existingCustomGroceryItems.any {
                            it.equals(localizedName, ignoreCase = true)
                        }
                        SeasonalProduceCard(
                            item = produce,
                            hasActivePlan = hasActivePlan,
                            alreadyAdded = alreadyInGrocery,
                            onAddToGrocery = { onAddToGrocery(localizedName) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) HealthColors.Primary
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .bounceClick()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SeasonalProduceCard(
    item: SeasonalProduceItem,
    hasActivePlan: Boolean,
    alreadyAdded: Boolean,
    onAddToGrocery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    val categoryAccent = if (item.category == ProduceCategory.FRUIT) {
        Color(0xFFF59E0B)
    } else {
        Color(0xFF10B981)
    }

    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(categoryAccent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.emoji, fontSize = 20.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.localizedName(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.localizedBenefit(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = categoryAccent,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (hasActivePlan) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (alreadyAdded) DoneGreen.copy(alpha = 0.16f)
                    else HealthColors.Primary.copy(alpha = 0.14f),
                    border = BorderStroke(
                        1.dp,
                        if (alreadyAdded) DoneGreen.copy(alpha = 0.45f)
                        else HealthColors.Primary.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !alreadyAdded, onClick = onAddToGrocery)
                        .bounceClick()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (alreadyAdded) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = null,
                            tint = if (alreadyAdded) DoneGreen else HealthColors.Primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (alreadyAdded) {
                                str("Listede", "On List")
                            } else {
                                str("Listeye Ekle", "Add to List")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (alreadyAdded) DoneGreen else HealthColors.Primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
