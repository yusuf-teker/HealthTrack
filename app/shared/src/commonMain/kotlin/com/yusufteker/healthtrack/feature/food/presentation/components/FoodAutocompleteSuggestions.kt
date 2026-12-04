package com.yusufteker.healthtrack.feature.food.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.CustomFoodItem
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.Micronutrient
import com.yusufteker.healthtrack.core.utils.normalizeSearchText
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.bounceClick

enum class AutocompleteSource(val labelTr: String, val labelEn: String) {
    INVENTORY("Envanter", "Inventory"),
    FREQUENT("Sık", "Frequent"),
    PRESET("Hazır", "Preset");

    fun localizedLabel(language: AppLanguage): String = trEn(labelTr, labelEn, language)
}

data class FoodAutocompleteCandidate(
    val id: String,
    val name: String,
    val portion: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val micronutrients: List<Micronutrient>,
    val iconKey: String?,
    val source: AutocompleteSource
)

fun buildFoodAutocompleteSuggestions(
    query: String,
    customFoods: List<CustomFoodItem>,
    frequentFoods: List<FoodItem>,
    language: AppLanguage
): List<FoodAutocompleteCandidate> {
    val trimmed = query.trim()
    if (trimmed.length < 2 || trimmed.contains(",")) return emptyList()

    val normalizedQuery = normalizeSearchText(trimmed)
    if (normalizedQuery.length < 2) return emptyList()

    val results = mutableListOf<FoodAutocompleteCandidate>()
    val seenNames = mutableSetOf<String>()

    // 1. User's Custom Inventory (highest priority)
    customFoods.forEach { custom ->
        val normName = normalizeSearchText(custom.name)
        val normBrand = normalizeSearchText(custom.brand.orEmpty())
        if ((normName.contains(normalizedQuery) || normBrand.contains(normalizedQuery)) && seenNames.add(normName)) {
            results.add(
                FoodAutocompleteCandidate(
                    id = "auto_custom_${custom.id}",
                    name = custom.name,
                    portion = custom.portionUnit.ifBlank { trEn("1 Porsiyon", "1 Serving", language) },
                    calories = custom.calories,
                    proteinG = custom.proteinG,
                    carbsG = custom.carbsG,
                    fatG = custom.fatG,
                    fiberG = custom.fiberG,
                    micronutrients = custom.micronutrients,
                    iconKey = custom.iconKey,
                    source = AutocompleteSource.INVENTORY
                )
            )
        }
    }

    // 2. Frequent Foods
    frequentFoods.forEach { freq ->
        val normName = normalizeSearchText(freq.name)
        if (normName.contains(normalizedQuery) && seenNames.add(normName)) {
            results.add(
                FoodAutocompleteCandidate(
                    id = "auto_freq_${freq.id.ifBlank { normName }}",
                    name = freq.name,
                    portion = freq.formattedPortion.ifBlank { trEn("1 Porsiyon", "1 Serving", language) },
                    calories = freq.calories,
                    proteinG = freq.proteinG,
                    carbsG = freq.carbsG,
                    fatG = freq.fatG,
                    fiberG = freq.fiberG,
                    micronutrients = freq.micronutrients,
                    iconKey = freq.iconKey,
                    source = AutocompleteSource.FREQUENT
                )
            )
        }
    }

    // 3. Verified Presets
    VERIFIED_FOOD_PRESETS.forEach { preset ->
        val displayName = preset.localizedName(language)
        val normTr = normalizeSearchText(preset.nameTr)
        val normEn = normalizeSearchText(preset.nameEn)
        val tagMatch = preset.tags.any { normalizeSearchText(it).contains(normalizedQuery) }
        if ((normTr.contains(normalizedQuery) || normEn.contains(normalizedQuery) || tagMatch) &&
            seenNames.add(normalizeSearchText(displayName))
        ) {
            results.add(
                FoodAutocompleteCandidate(
                    id = "auto_preset_${preset.id}",
                    name = displayName,
                    portion = "${preset.unitStep} ${preset.localizedUnitLabel(language)}".trim(),
                    calories = preset.baseCalories,
                    proteinG = preset.baseProteinG,
                    carbsG = preset.baseCarbsG,
                    fatG = preset.baseFatG,
                    fiberG = preset.baseFiberG,
                    micronutrients = preset.micronutrients,
                    iconKey = preset.iconKey,
                    source = AutocompleteSource.PRESET
                )
            )
        }
    }

    return results.sortedWith(
        compareBy<FoodAutocompleteCandidate> { candidate ->
            when (candidate.source) {
                AutocompleteSource.INVENTORY -> 0
                AutocompleteSource.FREQUENT -> 1
                AutocompleteSource.PRESET -> 2
            }
        }.thenBy { candidate ->
            if (normalizeSearchText(candidate.name).startsWith(normalizedQuery)) 0 else 1
        }
    ).take(4)
}

@Composable
fun FoodAutocompleteDropdown(
    suggestions: List<FoodAutocompleteCandidate>,
    language: AppLanguage,
    onSelectSuggestion: (FoodAutocompleteCandidate) -> Unit,
    modifier: Modifier = Modifier
) {
    if (suggestions.isEmpty()) return
    val isDark = LocalIsDarkTheme.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) HealthColors.SurfaceContainerHigh.copy(alpha = 0.92f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HealthColors.Primary.copy(alpha = 0.09f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = HealthColors.Primary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = str("Anlık Ekle • 0 AI Kotası", "Instant Add • 0 AI Quota"),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    fontWeight = FontWeight.Bold,
                    color = HealthColors.Primary
                )
            }

            suggestions.forEachIndexed { index, candidate ->
                val badgeColor = when (candidate.source) {
                    AutocompleteSource.INVENTORY -> MaterialTheme.colorScheme.secondary
                    AutocompleteSource.FREQUENT -> HealthColors.Primary
                    AutocompleteSource.PRESET -> Color(0xFF38BDF8)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSuggestion(candidate) }
                        .bounceClick()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (candidate.iconKey != null) {
                            FoodIconBadge(
                                iconKey = candidate.iconKey,
                                size = 24.dp,
                                tint = badgeColor
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(badgeColor)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = candidate.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = badgeColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = candidate.source.localizedLabel(language),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${candidate.portion} · ${candidate.calories} kcal · P ${candidate.proteinG.toInt()}g",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(HealthColors.Primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = str("Ekle", "Add"),
                            tint = HealthColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (index < suggestions.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                    )
                }
            }
        }
    }
}
