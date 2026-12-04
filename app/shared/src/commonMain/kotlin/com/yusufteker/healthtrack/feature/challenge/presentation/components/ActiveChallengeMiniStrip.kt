package com.yusufteker.healthtrack.feature.challenge.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Restaurant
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.*
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import kotlinx.coroutines.delay

@Composable
fun ActiveChallengeMiniStrip(
    challenges: List<ChallengeDto>,
    onChallengeClick: (String) -> Unit,
    onDismissed: () -> Unit,
    autoHideDelayMs: Long = 2000L,
    modifier: Modifier = Modifier
) {
    var isVisible by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()
    val isScrolling = listState.isScrollInProgress

    LaunchedEffect(challenges.isNotEmpty(), isScrolling) {
        if (challenges.isEmpty() || isScrolling) return@LaunchedEffect
        delay(autoHideDelayMs)
        isVisible = false
        delay(600L)
        onDismissed()
    }

    AnimatedVisibility(
        visible = isVisible && challenges.isNotEmpty(),
        modifier = modifier.fillMaxWidth(),
        enter = fadeIn(tween(250)) + expandVertically(expandFrom = Alignment.Top, animationSpec = tween(300)),
        exit = slideOutVertically(
            targetOffsetY = { -it / 2 },
            animationSpec = tween(550, easing = FastOutSlowInEasing)
        ) + shrinkVertically(
            shrinkTowards = Alignment.Top,
            animationSpec = tween(550, easing = FastOutSlowInEasing)
        ) + fadeOut(
            animationSpec = tween(450, easing = FastOutSlowInEasing)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(12.dp))
            if (challenges.size == 1) {
                val single = challenges.first()
                ActiveChallengeMiniCard(
                    challenge = single,
                    compact = false,
                    onClick = {
                        onDismissed()
                        onChallengeClick(single.id)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                LazyRow(
                    state = listState,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(challenges, key = { it.id }) { challenge ->
                        ActiveChallengeMiniCard(
                            challenge = challenge,
                            compact = true,
                            onClick = {
                                onDismissed()
                                onChallengeClick(challenge.id)
                            },
                            modifier = Modifier.width(248.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveChallengeMiniCard(
    challenge: ChallengeDto,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val isCoop = challenge.isCoop
    val isWorkout = challenge.typeEnum == ChallengeType.WORKOUT_DAYS
    val accent = when {
        isCoop -> Color(0xFFF59E0B)
        isWorkout -> Color(0xFFF59E0B)
        else -> Color(0xFF10B981)
    }
    val myPart = challenge.myParticipant
    val oppPart = challenge.opponentParticipant
    val myDays = myPart?.currentRoundQualifiedDays ?: 0
    val targetDays = challenge.targetDaysPerWeek

    val titlePart = if (isCoop) {
        challenge.localizedRewardDisplay(lang) ?: challenge.localizedTitle(lang)
    } else if (challenge.isGroup) {
        challenge.localizedTitle(lang)
    } else {
        val oppFirstName = oppPart?.name?.substringBefore(" ")?.ifBlank { oppPart.name } ?: ""
        if (oppFirstName.isNotBlank()) {
            str("$oppFirstName ile ${challenge.typeEnum.localizedTitle(lang)}", "${challenge.typeEnum.localizedTitle(lang)} vs $oppFirstName")
        } else {
            challenge.localizedTitle(lang)
        }
    }

    val scoreLabel = if (isCoop) {
        "%${challenge.coopProgressPercent}"
    } else if (!challenge.isGroup && myPart != null && oppPart != null) {
        "${myPart.roundPoints}-${oppPart.roundPoints}"
    } else {
        "${myPart?.roundPoints ?: 0}p"
    }

    val subtitleText = if (isCoop) {
        val unit = challenge.coopGoalTypeEnum.localizedUnit(lang)
        val remStr = formatChallengeNumber(challenge.coopRemainingValue)
        if (compact) {
            str("Kalan $remStr $unit", "$remStr $unit left")
        } else {
            str(
                "Ortak Hedef • Ödüle $remStr $unit kaldı",
                "Co-op Goal • $remStr $unit left to reward"
            )
        }
    } else if (compact) {
        "$myDays/$targetDays ${str("gün", "d")} • ${str("${challenge.currentRoundNumber}/${challenge.durationWeeks}. Hf", "W${challenge.currentRoundNumber}/${challenge.durationWeeks}")}"
    } else {
        str(
            "Bu hafta $myDays/$targetDays gün • ${challenge.currentRoundNumber}/${challenge.durationWeeks}. Hafta",
            "This week $myDays/$targetDays days • Week ${challenge.currentRoundNumber}/${challenge.durationWeeks}"
        )
    }

    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        borderGradient = listOf(
            accent.copy(alpha = 0.50f),
            HealthColors.PrimaryGlow.copy(alpha = 0.25f)
        ),
        elevation = 4.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 10.dp else 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(accent.copy(alpha = 0.25f), accent.copy(alpha = 0.12f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isWorkout) Icons.Rounded.FitnessCenter else Icons.Rounded.Restaurant,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titlePart,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accent.copy(alpha = 0.16f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = scoreLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        ),
                        color = accent
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
