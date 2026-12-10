package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import com.yusufteker.healthtrack.core.model.EquipmentInventory
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.UserBiometrics
import com.yusufteker.healthtrack.core.model.WorkoutExperienceLevel
import com.yusufteker.healthtrack.core.model.WorkoutProgramDuration
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt
import com.yusufteker.healthtrack.ui.components.GlassCard
import kotlin.math.roundToInt

private val WorkoutCheckGreen = Color(0xFF10B981)

private data class WorkoutGeneratingRowData(
    val label: String,
    val value: String
)

@Composable
fun WorkoutPlanGeneratingStep(
    completedSteps: Int,
    biometrics: UserBiometrics,
    fitnessGoal: FitnessGoal,
    experienceLevel: WorkoutExperienceLevel,
    duration: WorkoutProgramDuration,
    daysPerWeek: Int,
    sessionMinutes: Int,
    inventory: EquipmentInventory,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    val pulseTransition = rememberInfiniteTransition(label = "workoutGenPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "workoutPulseScale"
    )

    val bodySummary = buildString {
        append("${biometrics.safeWeightKg.roundToInt()} kg")
        append(" • ${biometrics.safeAge} ${str("yaş", "y")}")
        biometrics.bodyFatPercent?.let { fat ->
            append(" • %${((fat * 10).roundToInt() / 10.0)} ${str("yağ", "fat")}")
        }
        biometrics.effectiveMusclePercent?.let { muscle ->
            append(" • %${muscle.roundToInt()} ${str("kas", "muscle")}")
        }
    }

    val gearCount = inventory.combinedEquipment().size
    val jointModeText = if (biometrics.needsJointProtection) {
        strFmt("{0} ekipman • Eklem Dostu", "{0} gear • Joint-Safe", gearCount)
    } else {
        strFmt("{0} ekipman • Tam Kapasite", "{0} gear • Full Capacity", gearCount)
    }

    val rows = listOf(
        WorkoutGeneratingRowData(
            label = str("Vücut Profili Analizi", "Body Profile Analysis"),
            value = bodySummary
        ),
        WorkoutGeneratingRowData(
            label = str("Hedef & Seviye", "Goal & Level"),
            value = "${fitnessGoal.localizedTitle(language)} • ${experienceLevel.localizedLabel(language)}"
        ),
        WorkoutGeneratingRowData(
            label = str("Haftalık Gün & Ortam", "Weekly Schedule & Venue"),
            value = "$daysPerWeek ${str("gün", "days")} • $sessionMinutes ${str("dk", "min")} • ${inventory.environment.localizedLabel(language)}"
        ),
        WorkoutGeneratingRowData(
            label = str("Ekipman & Eklem Uyumu", "Gear & Joint Matching"),
            value = jointModeText
        ),
        WorkoutGeneratingRowData(
            label = str("Kişisel Ağırlık & Progresyon", "Personal Loads & Overload"),
            value = "${duration.localizedLabel(language)} • ${str("Kg & Yakım Ölçeği", "Load & Burn Scale")}"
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
        Box(
            modifier = Modifier
                .size(84.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            HealthColors.Primary.copy(alpha = 0.28f),
                            WorkoutCheckGreen.copy(alpha = 0.18f)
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
            text = str("Antrenman Programın Hazırlanıyor", "Building Your Workout Program"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = str(
                "Vücut kompozisyonun, yaşın, hedefin ve ekipmanlarına göre kişisel hareketler, başlangıç ağırlıkları ve kalori yakımı hesaplanıyor...",
                "Calculating exercises, starting weights, and burn telemetry tailored to your body composition, age, goal, and gear..."
            ),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (biometrics.needsJointProtection) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = WorkoutCheckGreen.copy(alpha = 0.16f)
            ) {
                Text(
                    text = str("🛡️ Eklem Dostu Akıllı Seçim Aktif", "🛡️ Joint-Friendly Smart Selection Active"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = WorkoutCheckGreen,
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
                                            fadeOut(tween(150))
                                        )
                                    },
                                    label = "workoutRowIcon_$index"
                                ) { phase ->
                                    when (phase) {
                                        2 -> Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(WorkoutCheckGreen),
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
                                            modifier = Modifier.size(22.dp),
                                            strokeWidth = 2.5.dp,
                                            color = HealthColors.Primary
                                        )
                                        else -> Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                                                )
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = row.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isDone || isActive) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isDone || isActive) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = row.value,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDone) {
                                        WorkoutCheckGreen
                                    } else if (isActive) {
                                        HealthColors.Primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (index < rows.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
                        )
                    }
                }
            }
        }
    }
}
