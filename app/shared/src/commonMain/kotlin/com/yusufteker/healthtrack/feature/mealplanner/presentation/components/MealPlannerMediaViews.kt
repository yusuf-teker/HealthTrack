package com.yusufteker.healthtrack.feature.mealplanner.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.yusufteker.healthtrack.core.model.GroceryAisle
import com.yusufteker.healthtrack.core.model.IngredientIconCatalog
import com.yusufteker.healthtrack.core.model.IngredientVisualMeta
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.core.model.MealPlannerMediaConfig
import com.yusufteker.healthtrack.core.model.MealRecipe
import com.yusufteker.healthtrack.core.model.SwipeFoodCategory
import com.yusufteker.healthtrack.core.model.SwipeFoodCategoryCatalog
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme

/**
 * Loads a Cloudflare R2 recipe photo via Coil 3 when configured,
 * falling back smoothly to a rich bio-telemetry studio food visual so the UI
 * looks polished even offline or before assets are uploaded to R2.
 */
@Composable
fun RecipeArtwork(
    recipe: MealRecipe,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    emojiSize: TextUnit = 38.sp
) {
    val category = remember(recipe.swipeCategoryId) {
        SwipeFoodCategoryCatalog.all.firstOrNull { it.id == recipe.swipeCategoryId }
    }
    val accent = Color(category?.accentHex ?: 0xFF14B8A6)
    val emoji = category?.emoji ?: "🍽️"
    val remoteUrl = remember(recipe.imagePath, MealPlannerMediaConfig.r2BaseUrl) {
        MealPlannerMediaConfig.resolveMediaUrl(recipe.imagePath)
    }

    StudioMediaBox(
        remoteUrl = remoteUrl,
        contentDescription = recipe.localizedTitle(),
        accentColor = accent,
        fallbackEmoji = emoji,
        emojiSize = emojiSize,
        shape = shape,
        modifier = modifier
    )
}

@Composable
fun SwipeCategoryArtwork(
    category: SwipeFoodCategory,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp)
) {
    val accent = Color(category.accentHex)
    val remoteUrl = remember(category.imagePath, MealPlannerMediaConfig.r2BaseUrl) {
        MealPlannerMediaConfig.resolveMediaUrl(category.imagePath)
    }

    StudioMediaBox(
        remoteUrl = remoteUrl,
        contentDescription = category.localizedTitle(),
        accentColor = accent,
        fallbackEmoji = category.emoji,
        emojiSize = 72.sp,
        shape = shape,
        modifier = modifier
    )
}

@Composable
fun ApplianceArtwork(
    appliance: KitchenAppliance,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp)
) {
    val accent = when (appliance) {
        KitchenAppliance.STOVETOP -> Color(0xFFF59E0B)
        KitchenAppliance.OVEN -> Color(0xFFEF4444)
        KitchenAppliance.AIRFRYER -> Color(0xFF14B8A6)
        KitchenAppliance.BLENDER -> Color(0xFF8B5CF6)
        KitchenAppliance.TOASTER -> Color(0xFFD97706)
        KitchenAppliance.MICROWAVE -> Color(0xFF0EA5E9)
        KitchenAppliance.GRILL_PAN -> Color(0xFFDC2626)
        KitchenAppliance.PRESSURE_COOKER -> Color(0xFF10B981)
        KitchenAppliance.STEAMER -> Color(0xFF38BDF8)
        KitchenAppliance.FOOD_PROCESSOR -> Color(0xFF6366F1)
        KitchenAppliance.WAFFLE_MAKER -> Color(0xFFF97316)
        KitchenAppliance.ELECTRIC_KETTLE -> Color(0xFF06B6D4)
    }
    val remoteUrl = remember(appliance.imagePath, MealPlannerMediaConfig.r2BaseUrl) {
        MealPlannerMediaConfig.resolveMediaUrl(appliance.imagePath)
    }

    StudioMediaBox(
        remoteUrl = remoteUrl,
        contentDescription = appliance.localizedLabel(),
        accentColor = accent,
        fallbackEmoji = appliance.emoji,
        emojiSize = 34.sp,
        shape = shape,
        modifier = modifier
    )
}

/**
 * Compact 36dp ingredient thumbnail used in Recipe Details and Weekly Grocery List.
 * Uses Cloudflare R2 WebP thumbnail if available, with crisp tinted studio icon fallback.
 */
@Composable
fun IngredientThumbIcon(
    iconKey: String,
    aisle: GroceryAisle = GroceryAisle.PANTRY_SPICES,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val meta = remember(iconKey, aisle) { IngredientIconCatalog.resolve(iconKey, aisle) }
    IngredientThumbIcon(meta = meta, size = size, modifier = modifier)
}

@Composable
fun IngredientThumbIcon(
    meta: IngredientVisualMeta,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val accent = Color(meta.accentHex)
    val remoteUrl = remember(meta.r2RelativePath, MealPlannerMediaConfig.r2BaseUrl) {
        if (meta.r2RelativePath.isBlank()) null
        else MealPlannerMediaConfig.resolveMediaUrl(meta.r2RelativePath)
    }
    var imageLoaded by remember(remoteUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(11.dp))
            .background(
                Brush.linearGradient(
                    colors = if (isDark) {
                        listOf(accent.copy(alpha = 0.22f), accent.copy(alpha = 0.08f))
                    } else {
                        listOf(accent.copy(alpha = 0.16f), accent.copy(alpha = 0.06f))
                    }
                )
            )
            .border(
                width = 0.8.dp,
                color = accent.copy(alpha = if (isDark) 0.35f else 0.25f),
                shape = RoundedCornerShape(11.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!imageLoaded) {
            Text(
                text = meta.emoji,
                fontSize = (size.value * 0.52f).sp
            )
        }
        if (remoteUrl != null) {
            AsyncImage(
                model = remoteUrl,
                contentDescription = meta.localizedLabel(),
                contentScale = ContentScale.Crop,
                onSuccess = { imageLoaded = true },
                onError = { imageLoaded = false },
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(11.dp))
            )
        }
    }
}

@Composable
private fun StudioMediaBox(
    remoteUrl: String?,
    contentDescription: String,
    accentColor: Color,
    fallbackEmoji: String,
    emojiSize: TextUnit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    var imageLoaded by remember(remoteUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = if (isDark) {
                        listOf(
                            accentColor.copy(alpha = 0.32f),
                            Color(0xFF141B2D),
                            accentColor.copy(alpha = 0.14f)
                        )
                    } else {
                        listOf(
                            accentColor.copy(alpha = 0.24f),
                            Color(0xFFF8FAFC),
                            accentColor.copy(alpha = 0.10f)
                        )
                    }
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!imageLoaded) {
            // Subtle luxury radial halo behind the emblem
            Box(
                modifier = Modifier
                    .size(if (emojiSize.value >= 60f) 128.dp else 64.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = if (isDark) 0.18f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = fallbackEmoji,
                    fontSize = emojiSize
                )
            }
        }
        if (remoteUrl != null) {
            AsyncImage(
                model = remoteUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                onSuccess = { imageLoaded = true },
                onError = { imageLoaded = false },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
