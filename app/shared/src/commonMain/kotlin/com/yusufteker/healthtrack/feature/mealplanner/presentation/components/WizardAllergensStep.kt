package com.yusufteker.healthtrack.feature.mealplanner.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.core.model.MealPreferencesCatalog
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

private val ExcludeRed = Color(0xFFEF4444)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WizardAllergensStep(
    excludedIngredients: Set<String>,
    onToggleExcluded: (String) -> Unit,
    onAddCustomExcluded: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    var customInput by remember { mutableStateOf("") }
    val presetIds = remember { MealPreferencesCatalog.allergyPresets.map { it.id }.toSet() }
    val customSelected = remember(excludedIngredients) {
        excludedIngredients.filterNot { it in presetIds }.sorted()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = str("Alerjenler & Yemediklerin 🚫", "Allergies & Dislikes 🚫"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (excludedIngredients.isNotEmpty()) {
                    str(
                        "Önceki seçimlerin otomatik yüklendi (${excludedIngredients.size} hariç). İstersen düzenleyebilir veya yenilerini ekleyebilirsin.",
                        "Your previous selections are pre-filled (${excludedIngredients.size} excluded). Adjust anytime."
                    )
                } else {
                    str(
                        "Burada seçtiklerin haftalık yemek planında ve alışveriş listesinde kesinlikle yer almaz.",
                        "Anything selected here is strictly excluded from your weekly plan and grocery list."
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Preset Allergens & Dislikes Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = str("Yaygın Alerjen & Malzemeler", "Common Allergens & Dislikes"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val orderedPresets = remember(excludedIngredients) {
                    MealPreferencesCatalog.allergyPresets.sortedByDescending { it.id in excludedIngredients }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    orderedPresets.forEach { preset ->
                        val selected = preset.id in excludedIngredients
                        AllergenChip(
                            label = "${preset.emoji} ${preset.localizedLabel(language)}",
                            selected = selected,
                            onClick = { onToggleExcluded(preset.id) }
                        )
                    }
                    customSelected.forEach { customKey ->
                        AllergenChip(
                            label = MealPreferencesCatalog.localizedLabel(customKey, language),
                            selected = true,
                            onClick = { onToggleExcluded(customKey) }
                        )
                    }
                }
            }
        }

        // Custom Exclude Input Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = null,
                        tint = ExcludeRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = str("Özel Malzeme Hariç Tut", "Exclude Custom Ingredient"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = { customInput = it },
                        placeholder = {
                            Text(
                                text = str("Örn: Soğan, sarımsak, patlıcan...", "e.g., Onion, garlic, eggplant..."),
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
                                    onAddCustomExcluded(customInput)
                                    customInput = ""
                                }
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    FilledIconButton(
                        onClick = {
                            if (customInput.isNotBlank()) {
                                onAddCustomExcluded(customInput)
                                customInput = ""
                            }
                        },
                        enabled = customInput.isNotBlank(),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = ExcludeRed,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.size(48.dp).bounceClick()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = str("Ekle", "Add")
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun AllergenChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) ExcludeRed.copy(alpha = 0.16f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = if (selected) BorderStroke(1.2.dp, ExcludeRed.copy(alpha = 0.7f)) else null,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .bounceClick()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = ExcludeRed,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) ExcludeRed else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
