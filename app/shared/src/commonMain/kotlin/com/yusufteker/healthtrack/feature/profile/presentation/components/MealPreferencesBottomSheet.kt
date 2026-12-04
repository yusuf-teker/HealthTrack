package com.yusufteker.healthtrack.feature.profile.presentation.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.core.model.MealPreferencesCatalog
import com.yusufteker.healthtrack.feature.food.presentation.components.IngredientPreferencesSection
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPreferencesBottomSheet(
    excludedIngredients: Set<String>,
    favoriteIngredients: Set<String>,
    onToggleExcludedIngredient: (String) -> Unit,
    onAddCustomExcludedIngredient: (String) -> Unit,
    onToggleFavoriteIngredient: (String) -> Unit,
    onAddCustomFavoriteIngredient: (String) -> Unit,
    onDismiss: () -> Unit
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
        MealPreferencesBottomSheetContent(
            excludedIngredients = excludedIngredients,
            favoriteIngredients = favoriteIngredients,
            onToggleExcludedIngredient = onToggleExcludedIngredient,
            onAddCustomExcludedIngredient = onAddCustomExcludedIngredient,
            onToggleFavoriteIngredient = onToggleFavoriteIngredient,
            onAddCustomFavoriteIngredient = onAddCustomFavoriteIngredient,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun MealPreferencesBottomSheetContent(
    excludedIngredients: Set<String>,
    favoriteIngredients: Set<String>,
    onToggleExcludedIngredient: (String) -> Unit,
    onAddCustomExcludedIngredient: (String) -> Unit,
    onToggleFavoriteIngredient: (String) -> Unit,
    onAddCustomFavoriteIngredient: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var customExcludedInput by remember { mutableStateOf("") }
    var customFavoriteInput by remember { mutableStateOf("") }
    val allergyColor = Color(0xFFEF4444)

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                            .background(allergyColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = null,
                            tint = allergyColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = str("Alerji & Beslenme Tercihleri", "Allergies & Food Preferences"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = str(
                                "Menü tarayıcı ve öğün önerilerinde otomatik uygulanır",
                                "Automatically applied in menu scanner & meal suggestions"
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

            IngredientPreferencesSection(
                title = str("🚫 Alerji & Yemediklerim", "🚫 Allergies & Dislikes"),
                subtitle = str(
                    "Menüde uyarı rozeti gösterilir ve önerilerden gizlenir.",
                    "Flagged in menu scanner and hidden from meal suggestions."
                ),
                presets = MealPreferencesCatalog.allergyPresets,
                selectedKeys = excludedIngredients,
                accentColor = allergyColor,
                selectedIcon = Icons.Default.Close,
                inputPlaceholder = str("Örn: Mantar, süt, fıstık...", "e.g., Mushroom, dairy, nuts..."),
                customInput = customExcludedInput,
                onCustomInputChange = { customExcludedInput = it },
                onToggleKey = onToggleExcludedIngredient,
                onSubmitCustom = { raw ->
                    onAddCustomExcludedIngredient(raw)
                    customExcludedInput = ""
                }
            )

            IngredientPreferencesSection(
                title = str("❤️ Favori Malzemeler", "❤️ Favorite Ingredients"),
                subtitle = str(
                    "Seçtiklerinizi içeren öğünler üst sıralarda önerilir.",
                    "Meals with these ingredients appear higher."
                ),
                presets = MealPreferencesCatalog.favoritePresets,
                selectedKeys = favoriteIngredients,
                accentColor = HealthColors.Primary,
                selectedIcon = Icons.Default.Favorite,
                inputPlaceholder = str("Örn: Tavuk, salata, somon...", "e.g., Chicken, salad, salmon..."),
                customInput = customFavoriteInput,
                onCustomInputChange = { customFavoriteInput = it },
                onToggleKey = onToggleFavoriteIngredient,
                onSubmitCustom = { raw ->
                    onAddCustomFavoriteIngredient(raw)
                    customFavoriteInput = ""
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .height(48.dp)
                .bounceClick(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HealthColors.Primary,
                contentColor = Color.White
            )
        ) {
            Text(
                text = str("Tamam", "Done"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
