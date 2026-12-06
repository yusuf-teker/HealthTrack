package com.yusufteker.healthtrack.feature.mealplanner.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.SwipeFoodCategory
import com.yusufteker.healthtrack.core.model.WeeklyStyleTag
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick
import kotlinx.coroutines.launch
import kotlin.math.abs

private val LikeGreen = Color(0xFF10B981)
private val DislikeRed = Color(0xFFEF4444)

@Composable
fun WizardSwipeDeckStep(
    selectedStyles: Set<WeeklyStyleTag>,
    categories: List<SwipeFoodCategory>,
    currentIndex: Int,
    canUndo: Boolean,
    likedCount: Int,
    dislikedCount: Int,
    hasSavedSwipePreferences: Boolean,
    onToggleStyle: (WeeklyStyleTag) -> Unit,
    onSwipe: (categoryId: String, liked: Boolean) -> Unit,
    onUndo: () -> Unit,
    onResetDeck: () -> Unit,
    onSkipKeepingSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    val isFinished = currentIndex >= categories.size
    val coroutineScope = rememberCoroutineScope()

    val currentCategory = categories.getOrNull(currentIndex)
    val offsetX = remember(currentIndex) { Animatable(0f) }
    val offsetY = remember(currentIndex) { Animatable(0f) }
    var isAnimatingOut by remember(currentIndex) { mutableStateOf(false) }

    fun triggerAnimatedSwipe(liked: Boolean) {
        val cat = currentCategory ?: return
        if (isAnimatingOut) return
        isAnimatingOut = true
        coroutineScope.launch {
            val targetX = if (liked) 1150f else -1150f
            offsetX.animateTo(targetX, animationSpec = tween(durationMillis = 260))
            onSwipe(cat.id, liked)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // ── Header + Skip Saved Shortcut ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = str("Bu Hafta Canın Ne Çekiyor?", "What Sounds Good This Week?"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = str(
                        "Sağa kaydır = Seviyorum ❤️  •  Sola = Sevmiyorum ✕",
                        "Swipe right = Love it ❤️  •  Left = Skip ✕"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (hasSavedSwipePreferences && !isFinished) {
                TextButton(onClick = onSkipKeepingSaved) {
                    Text(
                        text = str("Kayıtlıyla Geç", "Use Saved"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = HealthColors.Primary
                    )
                }
            }
        }

        // ── Weekly Style Horizontal Pills ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WeeklyStyleTag.entries.forEach { tag ->
                val selected = tag in selectedStyles
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) HealthColors.Primary.copy(alpha = 0.18f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) HealthColors.Primary else Color.Transparent
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onToggleStyle(tag) }
                        .bounceClick()
                ) {
                    Text(
                        text = "${tag.emoji} ${tag.localizedLabel(language)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // ── Progress Counter ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (!isFinished) {
                    str(
                        "Kategori ${currentIndex + 1} / ${categories.size}",
                        "Category ${currentIndex + 1} / ${categories.size}"
                    )
                } else {
                    str("Tüm kategoriler tamamlandı!", "All categories reviewed!")
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "❤️ $likedCount",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = LikeGreen
                )
                Text(
                    text = "✕ $dislikedCount",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = DislikeRed
                )
            }
        }

        // ── Swipe Card Stack Area ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            if (isFinished) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(LikeGreen.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = LikeGreen,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                        Text(
                            text = str("Damak Zevkin Haritalandı! ✨", "Your Taste Profile Is Ready! ✨"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = str(
                                "$likedCount sevdiğin kategori öne çıkarılacak, $dislikedCount sevmediğin kategori planından uzak tutulacak.",
                                "$likedCount loved categories will be prioritized, and $dislikedCount disliked ones will be avoided."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onResetDeck,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.bounceClick()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(str("Kartları Baştan Seç", "Re-swipe Deck"))
                        }
                    }
                }
            } else {
                // Render up to 3 stacked cards (back-to-front)
                val visibleCards = categories.drop(currentIndex).take(3).reversed()
                visibleCards.forEachIndexed { reversedIdx, category ->
                    val stackDepth = (visibleCards.size - 1) - reversedIdx
                    val isTopCard = stackDepth == 0

                    key(category.id) {
                        val dragProgress = if (isTopCard) (offsetX.value / 260f).coerceIn(-1f, 1f) else 0f
                        val nextScaleBoost = if (stackDepth == 1) abs(offsetX.value / 260f).coerceIn(0f, 1f) * 0.05f else 0f
                        val cardScale = (1f - stackDepth * 0.05f + nextScaleBoost).coerceAtMost(1f)
                        val cardOffsetY = stackDepth * 14f

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 12.dp)
                                .graphicsLayer {
                                    translationX = if (isTopCard) offsetX.value else 0f
                                    translationY = if (isTopCard) offsetY.value else cardOffsetY
                                    rotationZ = if (isTopCard) (offsetX.value / 24f).coerceIn(-16f, 16f) else 0f
                                    scaleX = cardScale
                                    scaleY = cardScale
                                }
                                .then(
                                    if (isTopCard) {
                                        Modifier.pointerInput(category.id) {
                                            detectDragGestures(
                                                onDragEnd = {
                                                    if (offsetX.value > 180f) {
                                                        triggerAnimatedSwipe(liked = true)
                                                    } else if (offsetX.value < -180f) {
                                                        triggerAnimatedSwipe(liked = false)
                                                    } else {
                                                        coroutineScope.launch {
                                                            launch { offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
                                                            launch { offsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
                                                        }
                                                    }
                                                },
                                                onDragCancel = {
                                                    coroutineScope.launch {
                                                        launch { offsetX.animateTo(0f, spring()) }
                                                        launch { offsetY.animateTo(0f, spring()) }
                                                    }
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    if (!isAnimatingOut) {
                                                        coroutineScope.launch {
                                                            offsetX.snapTo(offsetX.value + dragAmount.x)
                                                            offsetY.snapTo((offsetY.value + dragAmount.y * 0.35f).coerceIn(-90f, 90f))
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            SwipeFoodCategoryCard(
                                category = category,
                                dragProgress = dragProgress,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        // ── Bottom Action Controls (Undo / Dislike / Like) ──
        if (!isFinished) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(enabled = canUndo && !isAnimatingOut, onClick = onUndo)
                        .bounceClick()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = str("Geri Al", "Undo"),
                            tint = if (canUndo) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Dislike Button
                Surface(
                    shape = CircleShape,
                    color = DislikeRed.copy(alpha = 0.16f),
                    border = BorderStroke(1.5.dp, DislikeRed.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isAnimatingOut) { triggerAnimatedSwipe(liked = false) }
                        .bounceClick()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = str("Sevmiyorum", "Dislike"),
                            tint = DislikeRed,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                // Like Button
                Surface(
                    shape = CircleShape,
                    color = LikeGreen.copy(alpha = 0.18f),
                    border = BorderStroke(1.5.dp, LikeGreen.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isAnimatingOut) { triggerAnimatedSwipe(liked = true) }
                        .bounceClick()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = str("Seviyorum", "Like"),
                            tint = LikeGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeFoodCategoryCard(
    category: SwipeFoodCategory,
    dragProgress: Float,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    val likeAlpha = dragProgress.coerceIn(0f, 1f)
    val dislikeAlpha = (-dragProgress).coerceIn(0f, 1f)

    val borderColor = when {
        likeAlpha > 0.1f -> LikeGreen.copy(alpha = 0.4f + likeAlpha * 0.6f)
        dislikeAlpha > 0.1f -> DislikeRed.copy(alpha = 0.4f + dislikeAlpha * 0.6f)
        else -> Color.White.copy(alpha = 0.14f)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .border(BorderStroke(2.dp, borderColor), RoundedCornerShape(28.dp))
    ) {
        // Full-bleed category artwork
        SwipeCategoryArtwork(
            category = category,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxSize()
        )

        // Bottom dark scrim for crisp text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.45f to Color.Transparent,
                        0.72f to Color(0xCC0B0F19),
                        1.0f to Color(0xF50B0F19)
                    )
                )
        )

        // Dynamic LIKE stamp (top-left)
        if (likeAlpha > 0.05f) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LikeGreen.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(20.dp)
                    .alpha(likeAlpha)
                    .scale(0.88f + likeAlpha * 0.14f)
            ) {
                Text(
                    text = str("SEVİYORUM ❤️", "LOVE IT ❤️"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Dynamic DISLIKE stamp (top-right)
        if (dislikeAlpha > 0.05f) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DislikeRed.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .alpha(dislikeAlpha)
                    .scale(0.88f + dislikeAlpha * 0.14f)
            ) {
                Text(
                    text = str("SEVMİYORUM ✕", "SKIP ✕"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Bottom Text Info
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = category.localizedTitle(language),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = category.localizedSubtitle(language),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.84f)
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.12f),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = category.localizedExamples(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
