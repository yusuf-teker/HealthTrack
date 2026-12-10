package com.yusufteker.healthtrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yusufteker.healthtrack.core.model.ChallengeDto
import com.yusufteker.healthtrack.core.model.ChallengeType
import com.yusufteker.healthtrack.core.model.localizedTitle
import com.yusufteker.healthtrack.core.model.myParticipant
import com.yusufteker.healthtrack.core.model.opponentParticipant
import com.yusufteker.healthtrack.core.model.typeEnum
import com.yusufteker.healthtrack.core.sync.DailyRecapCategory
import com.yusufteker.healthtrack.core.sync.DailyRecapSnapshot
import com.yusufteker.healthtrack.core.sync.DailyRecapTone
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt

/**
 * Daily yesterday evaluation popup shown at most once per calendar day on first app launch.
 * Separates feedback into two clear categories: Nutrition (Beslenme) and Workout (Spor).
 */
@Composable
fun DailyRecapPopupDialog(
    recap: DailyRecapSnapshot,
    onOpenWorkoutClick: () -> Unit,
    onDismiss: () -> Unit,
    activeChallenges: List<ChallengeDto> = emptyList(),
    onOpenChallengeClick: ((String) -> Unit)? = null,
    onDisableDailyRecap: (() -> Unit)? = null
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val showWorkoutCta = recap.workout.tone != DailyRecapTone.POSITIVE

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .imePadding()
                .clearFocusOnTap(),
            shape = RoundedCornerShape(28.dp),
            color = if (isDark) Color(0xFF0E1422) else HealthColors.SurfaceLight,
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        HealthColors.Primary.copy(alpha = 0.50f),
                        Color.White.copy(alpha = if (isDark) 0.14f else 0.55f),
                        HealthColors.PrimaryGlow.copy(alpha = 0.35f)
                    )
                )
            ),
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            HealthColors.Primary.copy(alpha = 0.25f),
                                            HealthColors.PrimaryGlow.copy(alpha = 0.16f)
                                        )
                                    )
                                )
                                .border(
                                    1.dp,
                                    HealthColors.Primary.copy(alpha = 0.38f),
                                    RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = null,
                                tint = HealthColors.PrimaryGlow,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = str("Dünün Değerlendirmesi", "Yesterday's Recap"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = recap.localizedYesterdayLabel(lang),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = HealthColors.PrimaryGlow
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(30.dp).bounceClick()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = str("Kapat", "Close"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Category 1: Nutrition
                DailyRecapCategoryCard(
                    categoryTitle = str("Beslenme", "Nutrition"),
                    icon = Icons.Rounded.Restaurant,
                    category = recap.nutrition,
                    isDark = isDark
                )

                // Category 2: Workout
                DailyRecapCategoryCard(
                    categoryTitle = str("Spor", "Workout"),
                    icon = Icons.Rounded.FitnessCenter,
                    category = recap.workout,
                    isDark = isDark
                )

                // Ultra-compact active challenges row (takes only ~44dp vertical space)
                if (activeChallenges.isNotEmpty()) {
                    DailyRecapChallengesRow(
                        challenges = activeChallenges,
                        isDark = isDark,
                        onChallengeClick = { challengeId ->
                            onOpenChallengeClick?.invoke(challengeId)
                        }
                    )
                }

                // Action Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HealthColors.Primary,
                            contentColor = HealthColors.OnPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .bounceClick()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = str("Güne Başla", "Start My Day"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    if (showWorkoutCta) {
                        OutlinedButton(
                            onClick = onOpenWorkoutClick,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .bounceClick()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = str("Spor Sekmesine Git", "Go to Workouts"),
                                color = HealthColors.Primary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    if (onDisableDailyRecap != null) {
                        TextButton(
                            onClick = onDisableDailyRecap,
                            modifier = Modifier
                                .fillMaxWidth()
                                .bounceClick()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = str("Tekrar gösterme", "Don't show again"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyRecapCategoryCard(
    categoryTitle: String,
    icon: ImageVector,
    category: DailyRecapCategory,
    isDark: Boolean
) {
    val lang = appLang()
    val accent = when (category.tone) {
        DailyRecapTone.POSITIVE -> Color(0xFF10B981)
        DailyRecapTone.WARNING -> Color(0xFFF59E0B)
        DailyRecapTone.NEUTRAL -> Color(0xFF38BDF8)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isDark) Color(0xFF131B2E) else HealthColors.SurfaceVariantLight.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, accent.copy(alpha = if (isDark) 0.34f else 0.42f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = categoryTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = category.localizedBadge(lang),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = category.localizedHeadline(lang),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = category.localizedMessage(lang),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.10f)
            ) {
                Text(
                    text = category.localizedMetricLabel(lang),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyRecapChallengesRow(
    challenges: List<ChallengeDto>,
    isDark: Boolean,
    onChallengeClick: (String) -> Unit
) {
    if (challenges.size == 1) {
        val single = challenges.first()
        DailyRecapChallengeChip(
            challenge = single,
            isDark = isDark,
            compact = false,
            onClick = { onChallengeClick(single.id) },
            modifier = Modifier.fillMaxWidth()
        )
    } else {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(challenges, key = { it.id }) { challenge ->
                DailyRecapChallengeChip(
                    challenge = challenge,
                    isDark = isDark,
                    compact = true,
                    onClick = { onChallengeClick(challenge.id) },
                    modifier = Modifier.width(215.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyRecapChallengeChip(
    challenge: ChallengeDto,
    isDark: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val isWorkout = challenge.typeEnum == ChallengeType.WORKOUT_DAYS
    val accent = if (isWorkout) Color(0xFFF59E0B) else Color(0xFF10B981)
    val myPart = challenge.myParticipant
    val oppPart = challenge.opponentParticipant
    val myDays = myPart?.currentRoundQualifiedDays ?: 0
    val targetDays = challenge.targetDaysPerWeek

    val titlePart = if (challenge.isGroup) {
        challenge.localizedTitle(lang)
    } else {
        val oppFirstName = oppPart?.name?.substringBefore(" ")?.ifBlank { oppPart.name } ?: ""
        if (oppFirstName.isNotBlank()) {
            strFmt("{0} ile {1}", "{1} vs {0}", oppFirstName, challenge.typeEnum.localizedTitle(lang))
        } else {
            challenge.localizedTitle(lang)
        }
    }

    val scoreLabel = if (!challenge.isGroup && myPart != null && oppPart != null) {
        "${myPart.roundPoints}-${oppPart.roundPoints}"
    } else {
        "${myPart?.roundPoints ?: 0}p"
    }

    val inlineLabel = if (compact) {
        "$titlePart • $myDays/$targetDays${str("g", "d")}"
    } else {
        "$titlePart • $myDays/$targetDays ${str("gün", "d")}"
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) Color(0xFF131B2E) else HealthColors.SurfaceVariantLight.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, accent.copy(alpha = if (isDark) 0.34f else 0.42f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isWorkout) Icons.Rounded.FitnessCenter else Icons.Rounded.Restaurant,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp)
                )
            }

            Text(
                text = inlineLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accent.copy(alpha = 0.16f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = scoreLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        ),
                        color = accent,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
