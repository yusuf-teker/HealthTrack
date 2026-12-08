package com.yusufteker.healthtrack.feature.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.HealthTab
import com.yusufteker.healthtrack.app.FoodDashboardSection
import com.yusufteker.healthtrack.app.WeightDashboardSection
import com.yusufteker.healthtrack.app.WorkoutDashboardSection
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

/**
 * Bottom sheet allowing users to customize:
 * 1. Bottom navigation tab order (1st tab becomes the app's start screen).
 * 2. Food, Workout, and Weight dashboard card order and optional card visibility.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayoutCustomizationBottomSheet(
    tabOrder: List<HealthTab>,
    foodSectionOrder: List<FoodDashboardSection>,
    hiddenFoodSections: Set<FoodDashboardSection>,
    workoutSectionOrder: List<WorkoutDashboardSection>,
    hiddenWorkoutSections: Set<WorkoutDashboardSection>,
    weightSectionOrder: List<WeightDashboardSection>,
    hiddenWeightSections: Set<WeightDashboardSection>,
    onMoveTab: (index: Int, delta: Int) -> Unit,
    onMoveFoodSection: (index: Int, delta: Int) -> Unit,
    onToggleFoodSectionVisibility: (FoodDashboardSection) -> Unit,
    onMoveWorkoutSection: (index: Int, delta: Int) -> Unit,
    onToggleWorkoutSectionVisibility: (WorkoutDashboardSection) -> Unit,
    onMoveWeightSection: (index: Int, delta: Int) -> Unit,
    onToggleWeightSectionVisibility: (WeightDashboardSection) -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        LayoutCustomizationSheetContent(
            tabOrder = tabOrder,
            foodSectionOrder = foodSectionOrder,
            hiddenFoodSections = hiddenFoodSections,
            workoutSectionOrder = workoutSectionOrder,
            hiddenWorkoutSections = hiddenWorkoutSections,
            weightSectionOrder = weightSectionOrder,
            hiddenWeightSections = hiddenWeightSections,
            onMoveTab = onMoveTab,
            onMoveFoodSection = onMoveFoodSection,
            onToggleFoodSectionVisibility = onToggleFoodSectionVisibility,
            onMoveWorkoutSection = onMoveWorkoutSection,
            onToggleWorkoutSectionVisibility = onToggleWorkoutSectionVisibility,
            onMoveWeightSection = onMoveWeightSection,
            onToggleWeightSectionVisibility = onToggleWeightSectionVisibility,
            onResetDefaults = onResetDefaults
        )
    }
}

private enum class ScreenLayoutTab(
    val titleTr: String,
    val titleEn: String
) {
    FOOD("Yemek", "Food"),
    WORKOUT("Spor", "Workout"),
    WEIGHT("Kilo", "Weight")
}

@Composable
fun LayoutCustomizationSheetContent(
    tabOrder: List<HealthTab>,
    foodSectionOrder: List<FoodDashboardSection>,
    hiddenFoodSections: Set<FoodDashboardSection>,
    workoutSectionOrder: List<WorkoutDashboardSection>,
    hiddenWorkoutSections: Set<WorkoutDashboardSection>,
    weightSectionOrder: List<WeightDashboardSection>,
    hiddenWeightSections: Set<WeightDashboardSection>,
    onMoveTab: (index: Int, delta: Int) -> Unit,
    onMoveFoodSection: (index: Int, delta: Int) -> Unit,
    onToggleFoodSectionVisibility: (FoodDashboardSection) -> Unit,
    onMoveWorkoutSection: (index: Int, delta: Int) -> Unit,
    onToggleWorkoutSectionVisibility: (WorkoutDashboardSection) -> Unit,
    onMoveWeightSection: (index: Int, delta: Int) -> Unit,
    onToggleWeightSectionVisibility: (WeightDashboardSection) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.14f)
    var selectedScreenTab by remember { mutableStateOf(ScreenLayoutTab.FOOD) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearFocusOnTap()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = str("Ekran & Menü Düzeni", "Screen & Menu Layout"),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(onClick = onResetDefaults) {
                Text(
                    text = str("Sıfırla", "Reset"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = HealthColors.Primary
                )
            }
        }

        // Section 1: Bottom Navigation Order
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = str("Alt Menü Sıralaması", "Bottom Menu Order"),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = str(
                    "İlk sıradaki sekme uygulamanın açılış ekranı olur.",
                    "The first tab becomes your app's start screen."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(2.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    tabOrder.forEachIndexed { index, tab ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        if (index == 0) {
                                            HealthColors.Primary.copy(alpha = 0.14f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tab.layoutIcon(),
                                    contentDescription = null,
                                    tint = if (index == 0) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = tab.localizedTitle(lang),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (index == 0) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = HealthColors.Primary.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = str("Açılış", "Start"),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = HealthColors.Primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            ReorderArrows(
                                canMoveUp = index > 0,
                                canMoveDown = index < tabOrder.lastIndex,
                                onMoveUp = { onMoveTab(index, -1) },
                                onMoveDown = { onMoveTab(index, 1) }
                            )
                        }
                        if (index < tabOrder.lastIndex) {
                            HorizontalDivider(
                                color = dividerColor,
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Screen Card Order & Visibility (Food / Workout / Weight)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = str("Ekran Kart Sırası", "Screen Card Order"),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = str(
                    "Kartların sırasını değiştir veya isteğe bağlı kartları gizle.",
                    "Reorder cards or hide optional cards."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 3-tab pill selector: Yemek / Spor / Kilo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ScreenLayoutTab.entries.forEach { tab ->
                    val isSelected = selectedScreenTab == tab
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (isSelected) HealthColors.Primary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { selectedScreenTab = tab }
                            .bounceClick()
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = str(tab.titleTr, tab.titleEn),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (isSelected) HealthColors.OnPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    when (selectedScreenTab) {
                        ScreenLayoutTab.FOOD -> {
                            foodSectionOrder.forEachIndexed { index, section ->
                                ReorderableSectionRow(
                                    icon = section.layoutIcon(),
                                    title = section.localizedTitle(lang),
                                    subtitle = section.localizedSubtitle(lang),
                                    isHideable = section.isHideable,
                                    isHidden = section in hiddenFoodSections,
                                    canMoveUp = index > 0,
                                    canMoveDown = index < foodSectionOrder.lastIndex,
                                    onToggleVisibility = { onToggleFoodSectionVisibility(section) },
                                    onMoveUp = { onMoveFoodSection(index, -1) },
                                    onMoveDown = { onMoveFoodSection(index, 1) }
                                )
                                if (index < foodSectionOrder.lastIndex) {
                                    HorizontalDivider(
                                        color = dividerColor,
                                        thickness = 0.5.dp,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                }
                            }
                        }

                        ScreenLayoutTab.WORKOUT -> {
                            workoutSectionOrder.forEachIndexed { index, section ->
                                ReorderableSectionRow(
                                    icon = section.layoutIcon(),
                                    title = section.localizedTitle(lang),
                                    subtitle = section.localizedSubtitle(lang),
                                    isHideable = section.isHideable,
                                    isHidden = section in hiddenWorkoutSections,
                                    canMoveUp = index > 0,
                                    canMoveDown = index < workoutSectionOrder.lastIndex,
                                    onToggleVisibility = { onToggleWorkoutSectionVisibility(section) },
                                    onMoveUp = { onMoveWorkoutSection(index, -1) },
                                    onMoveDown = { onMoveWorkoutSection(index, 1) }
                                )
                                if (index < workoutSectionOrder.lastIndex) {
                                    HorizontalDivider(
                                        color = dividerColor,
                                        thickness = 0.5.dp,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                }
                            }
                        }

                        ScreenLayoutTab.WEIGHT -> {
                            weightSectionOrder.forEachIndexed { index, section ->
                                ReorderableSectionRow(
                                    icon = section.layoutIcon(),
                                    title = section.localizedTitle(lang),
                                    subtitle = section.localizedSubtitle(lang),
                                    isHideable = section.isHideable,
                                    isHidden = section in hiddenWeightSections,
                                    canMoveUp = index > 0,
                                    canMoveDown = index < weightSectionOrder.lastIndex,
                                    onToggleVisibility = { onToggleWeightSectionVisibility(section) },
                                    onMoveUp = { onMoveWeightSection(index, -1) },
                                    onMoveDown = { onMoveWeightSection(index, 1) }
                                )
                                if (index < weightSectionOrder.lastIndex) {
                                    HorizontalDivider(
                                        color = dividerColor,
                                        thickness = 0.5.dp,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ReorderableSectionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isHideable: Boolean,
    isHidden: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggleVisibility: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isHidden) 0.52f else 1f)
            .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isHideable) {
            IconButton(
                onClick = onToggleVisibility,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (isHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (isHidden) {
                        str("Göster", "Show")
                    } else {
                        str("Gizle", "Hide")
                    },
                    tint = if (isHidden) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        HealthColors.Primary
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        ReorderArrows(
            canMoveUp = canMoveUp,
            canMoveDown = canMoveDown,
            onMoveUp = onMoveUp,
            onMoveDown = onMoveDown
        )
    }
}

@Composable
private fun ReorderArrows(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onMoveUp,
            enabled = canMoveUp,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = str("Yukarı taşı", "Move up"),
                tint = if (canMoveUp) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                },
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(
            onClick = onMoveDown,
            enabled = canMoveDown,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = str("Aşağı taşı", "Move down"),
                tint = if (canMoveDown) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                },
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun HealthTab.layoutIcon(): ImageVector = when (this) {
    HealthTab.FOOD -> Icons.Rounded.Restaurant
    HealthTab.WORKOUT -> Icons.Rounded.FitnessCenter
    HealthTab.WEIGHT -> Icons.Rounded.MonitorWeight
    HealthTab.CHALLENGE -> Icons.Rounded.MilitaryTech
}

private fun FoodDashboardSection.layoutIcon(): ImageVector = when (this) {
    FoodDashboardSection.BIO_TELEMETRY -> Icons.Rounded.BatteryChargingFull
    FoodDashboardSection.CALORIE_GAUGE -> Icons.Rounded.DonutLarge
    FoodDashboardSection.MEAL_INPUT -> Icons.Rounded.EditNote
    FoodDashboardSection.HYDRATION_SMART_MEAL -> Icons.Rounded.WaterDrop
    FoodDashboardSection.BENTO_MICROS_WEIGHT -> Icons.Rounded.Biotech
    FoodDashboardSection.FOOD_TABLE -> Icons.AutoMirrored.Rounded.ListAlt
}

private fun WorkoutDashboardSection.layoutIcon(): ImageVector = when (this) {
    WorkoutDashboardSection.STRAIN_HERO -> Icons.Rounded.LocalFireDepartment
    WorkoutDashboardSection.WORKOUT_PROGRAM -> Icons.Rounded.CalendarMonth
    WorkoutDashboardSection.WORKOUT_INPUT -> Icons.Rounded.EditNote
    WorkoutDashboardSection.ACTIVITY_HISTORY -> Icons.Rounded.History
}

private fun WeightDashboardSection.layoutIcon(): ImageVector = when (this) {
    WeightDashboardSection.BIOMASS_HERO -> Icons.Rounded.MonitorWeight
    WeightDashboardSection.BODY_COMPOSITION -> Icons.Rounded.AccessibilityNew
    WeightDashboardSection.WEIGHT_CHART -> Icons.AutoMirrored.Rounded.ShowChart
    WeightDashboardSection.WEIGHT_HISTORY -> Icons.Rounded.History
}
