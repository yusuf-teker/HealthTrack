package com.yusufteker.healthtrack.feature.mealplanner.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import kotlin.math.roundToInt

private val CheckGreen = Color(0xFF10B981)

private data class GeneratingChecklistRowData(
    val label: String,
    val value: String
)

@Composable
fun PlanGeneratingStep(
    completedSteps: Int,
    fitnessGoal: FitnessGoal,
    dailyProteinTargetG: Double,
    dailyCalorieTarget: Int,
    totalWeeklyMeals: Int,
    servingsCount: Int,
    selectedAppliances: Set<KitchenAppliance>,
    preferSeasonalProduce: Boolean = false,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    val pulseTransition = rememberInfiniteTransition(label = "genPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val kitchenSummary = if (selectedAppliances.isEmpty()) {
        str("Pişirmesiz", "No-Cook")
    } else {
        val names = selectedAppliances.take(3).map { it.localizedLabel(language) }
        val extra = if (selectedAppliances.size > 3) " +${selectedAppliances.size - 3}" else ""
        names.joinToString(", ") + extra
    }

    val rows = listOf(
        GeneratingChecklistRowData(
            label = str("Hedef", "Goal"),
            value = fitnessGoal.localizedTitle(language)
        ),
        GeneratingChecklistRowData(
            label = str("Günlük Protein", "Daily Protein"),
            value = "${dailyProteinTargetG.roundToInt()} gr"
        ),
        GeneratingChecklistRowData(
            label = str("Günlük Kalori (1 kişi)", "Daily Calories (1 pers.)"),
            value = "$dailyCalorieTarget kcal"
        ),
        GeneratingChecklistRowData(
            label = str("Haftalık Öğün Sayısı", "Weekly Meals"),
            value = "$totalWeeklyMeals ${str("öğün", "meals")}"
        ),
        GeneratingChecklistRowData(
            label = str("Porsiyon / Kişi", "Servings"),
            value = "$servingsCount ${str("kişi", if (servingsCount == 1) "person" else "people")}"
        ),
        GeneratingChecklistRowData(
            label = str("Mutfak Aletleri", "Kitchen Gear"),
            value = kitchenSummary
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Glowing animated emblem
        Box(
            modifier = Modifier
                .size(84.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            HealthColors.Primary.copy(alpha = 0.28f),
                            CheckGreen.copy(alpha = 0.18f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = HealthColors.Primary,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = str("Haftalık Planın Hazırlanıyor", "Crafting Your Weekly Plan"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = str(
                "Hedeflerine, sevdiğin lezzetlere ve mutfak aletlerine göre 7 günlük dengeli menü hesaplanıyor...",
                "Balancing 7 days of meals around your macros, tastes, and kitchen gear..."
            ),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (preferSeasonalProduce) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = CheckGreen.copy(alpha = 0.16f)
            ) {
                Text(
                    text = str("🌿 Mevsimsel Tarifler Aktif", "🌿 Seasonal Produce Priority"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CheckGreen,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                rows.forEachIndexed { index, row ->
                    val isDone = completedSteps > index
                    val isActive = completedSteps == index

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.size(26.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedContent(
                                    targetState = when {
                                        isDone -> 2
                                        isActive -> 1
                                        else -> 0
                                    },
                                    transitionSpec = {
                                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.6f)).togetherWith(
                                            androidx.compose.animation.fadeOut(tween(150))
                                        )
                                    },
                                    label = "rowIcon_$index"
                                ) { phase ->
                                    when (phase) {
                                        2 -> Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(CheckGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        1 -> CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.4.dp,
                                            color = HealthColors.Primary
                                        )
                                        else -> Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                        )
                                    }
                                }
                            }

                            Text(
                                text = row.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isDone || isActive) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isDone || isActive) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        AnimatedVisibility(
                            visible = isDone || isActive,
                            enter = fadeIn(tween(240))
                        ) {
                            Text(
                                text = row.value,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDone) CheckGreen else HealthColors.Primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 10.dp)
                            )
                        }
                    }

                    if (index < rows.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                        )
                    }
                }
            }
        }
    }
}
