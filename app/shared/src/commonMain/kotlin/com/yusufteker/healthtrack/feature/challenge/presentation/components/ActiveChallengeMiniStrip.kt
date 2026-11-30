package com.yusufteker.healthtrack.feature.challenge.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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

@Composable
fun ActiveChallengeMiniStrip(
    challenge: ChallengeDto,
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
            str("$oppFirstName ile ${challenge.typeEnum.localizedTitle(lang)}", "${challenge.typeEnum.localizedTitle(lang)} vs $oppFirstName")
        } else {
            challenge.localizedTitle(lang)
        }
    }

    val scoreLabel = if (!challenge.isGroup && myPart != null && oppPart != null) {
        "${myPart.roundPoints}-${oppPart.roundPoints}"
    } else {
        "${myPart?.roundPoints ?: 0}p"
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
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
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                    text = str(
                        "Bu hafta $myDays/$targetDays gün • ${challenge.currentRoundNumber}/${challenge.durationWeeks}. Hafta",
                        "This week $myDays/$targetDays days • Week ${challenge.currentRoundNumber}/${challenge.durationWeeks}"
                    ),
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
