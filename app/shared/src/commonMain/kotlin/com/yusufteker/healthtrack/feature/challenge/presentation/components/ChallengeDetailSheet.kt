package com.yusufteker.healthtrack.feature.challenge.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.yusufteker.healthtrack.core.model.*
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.feature.challenge.presentation.ChallengeIntent
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt
import com.yusufteker.healthtrack.ui.components.AvatarImage
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.GradientText
import kotlinx.coroutines.delay

private data class ChallengeProofPhotoViewerState(
    val participant: ChallengeParticipantDto,
    val day: ChallengeDayProgressDto
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeDetailSheet(
    detail: ChallengeDetailDto,
    isNudging: Boolean,
    isLeaving: Boolean,
    isClaimingReward: Boolean = false,
    isUploadingPhoto: Boolean = false,
    uploadingPhotoDate: String? = null,
    nudgeUnlockAtMs: Long? = null,
    onIntent: (ChallengeIntent) -> Unit,
    onRequestCameraProof: (date: String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        ChallengeDetailSheetContent(
            detail = detail,
            isNudging = isNudging,
            isLeaving = isLeaving,
            isClaimingReward = isClaimingReward,
            isUploadingPhoto = isUploadingPhoto,
            uploadingPhotoDate = uploadingPhotoDate,
            nudgeUnlockAtMs = nudgeUnlockAtMs,
            onIntent = onIntent,
            onRequestCameraProof = onRequestCameraProof,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun ChallengeDetailSheetContent(
    detail: ChallengeDetailDto,
    isNudging: Boolean,
    isLeaving: Boolean,
    isClaimingReward: Boolean = false,
    isUploadingPhoto: Boolean = false,
    uploadingPhotoDate: String? = null,
    nudgeUnlockAtMs: Long? = null,
    onIntent: (ChallengeIntent) -> Unit,
    onRequestCameraProof: (date: String) -> Unit = {},
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val isDark = LocalIsDarkTheme.current
    val todayIso = remember { getTodayIso() }
    val ch = detail.challenge
    val isCoop = ch.isCoop
    val isWorkout = ch.typeEnum == ChallengeType.WORKOUT_DAYS
    val supportsProofPhotos = isWorkout || isCoop
    val accent = when {
        isCoop -> Color(0xFF10B981)
        isWorkout -> Color(0xFFF59E0B)
        else -> Color(0xFF10B981)
    }
    var showLeaveConfirm by remember { mutableStateOf(false) }
    var viewingProof by remember { mutableStateOf<ChallengeProofPhotoViewerState?>(null) }

    viewingProof?.let { proof ->
        ChallengeProofPhotoDialog(
            participant = proof.participant,
            day = proof.day,
            onDismiss = { viewingProof = null }
        )
    }

    var nowMs by remember(nudgeUnlockAtMs) { mutableStateOf(currentTimeMillis()) }
    LaunchedEffect(nudgeUnlockAtMs) {
        while (nudgeUnlockAtMs != null && nudgeUnlockAtMs > nowMs) {
            val remaining = nudgeUnlockAtMs - nowMs
            delay(if (remaining <= 65_000L) 1_000L else 15_000L)
            nowMs = currentTimeMillis()
        }
    }
    val remainingCooldownMs = ((nudgeUnlockAtMs ?: 0L) - nowMs).coerceAtLeast(0L)
    val isOnCooldown = remainingCooldownMs > 0L

    if (showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirm = false },
            modifier = Modifier.imePadding(),
            title = {
                Text(
                    text = if (ch.statusEnum == ChallengeStatus.PENDING) {
                        str("Daveti İptal Et", "Cancel Invite")
                    } else {
                        str("Challenge'dan Ayrıl", "Leave Challenge")
                    }
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = str(
                            "Bu challenge'dan ayrılmak istediğine emin misin? Eğer 2'den az katılımcı kalırsa challenge sonlandırılır.",
                            "Are you sure you want to leave? If fewer than 2 accepted participants remain, the challenge will be cancelled."
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveConfirm = false
                        onIntent(ChallengeIntent.OnLeaveOrCancelChallenge(ch.id))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(str("Evet, Ayrıl", "Yes, Leave"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveConfirm = false }) {
                    Text(str("Vazgeç", "Cancel"))
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                GradientText(
                    text = ch.localizedPrimaryHeading(lang),
                    colors = listOf(accent, HealthColors.PrimaryGlow),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                )
                val headerSubtitle = when {
                    isCoop -> "${ch.coopGoalTypeEnum.localizedTitle(lang)} • ${ch.localizedDurationLabel(lang)}"
                    ch.localizedSecondaryRuleSubtitle(lang) != null -> "${ch.localizedRuleSummary(lang)} • ${ch.localizedDurationLabel(lang)}"
                    else -> ch.localizedDurationLabel(lang)
                }
                Text(
                    text = headerSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, contentDescription = str("Kapat", "Close"))
            }
        }

        // Status & Week Progress Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = accent.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (ch.statusEnum) {
                        ChallengeStatus.ACTIVE -> if (isCoop) {
                            strFmt("🤝 Ortak Hedef • %{0}", "🤝 Co-op Goal • {0}%", ch.coopProgressPercent)
                        } else {
                            strFmt("{0}/{1}. Hafta", "Week {0}/{1}", ch.currentRoundNumber, ch.durationWeeks)
                        }
                        ChallengeStatus.COMPLETED -> if (isCoop) {
                            if (ch.coopSucceeded) str("🎉 Hedefe Ulaşıldı!", "🎉 Goal Achieved!")
                            else str("Süre Doldu", "Time Ended")
                        } else str("Tamamlandı 🏆", "Completed 🏆")
                        else -> ch.statusEnum.localizedTitle(lang)
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent
                )
                if (ch.statusEnum == ChallengeStatus.ACTIVE) {
                    val daysLeft = if (isCoop) ch.daysRemainingTotal else ch.daysRemainingInRound
                    Text(
                        text = if (isCoop) {
                            strFmt("{0} gün kaldı", "{0}d left", daysLeft)
                        } else {
                            strFmt("Bu turda {0} gün kaldı", "{0}d left in round", daysLeft)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (ch.statusEnum == ChallengeStatus.COMPLETED && !isCoop) {
                    val winnerName = ch.participants.firstOrNull { it.userId == ch.winnerUserId }?.name
                    Text(
                        text = when {
                            ch.isTie -> str("Ortak Şampiyonluk 🤝", "Shared Victory 🤝")
                            winnerName != null -> strFmt("Şampiyon: {0}", "Champion: {0}", winnerName)
                            else -> ""
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFACC15)
                    )
                }
            }
        }

        // Prominent Reward & Penalty Stakes Card
        val rewardDisplay = ch.localizedRewardDisplay(lang)
        val penaltyDisplay = ch.penaltyTitle?.trim()?.takeIf { it.isNotBlank() }
        if (rewardDisplay != null || penaltyDisplay != null) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                borderGradient = listOf(Color(0xFFFACC15).copy(alpha = 0.65f), accent.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (rewardDisplay != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = str("🏆 ÖDÜL:", "🏆 REWARD:"),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = Color(0xFFFACC15)
                            )
                            Text(
                                text = rewardDisplay,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    if (penaltyDisplay != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = str("😈 CEZA:", "😈 STAKES:"),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = Color(0xFFFB7185)
                            )
                            Text(
                                text = penaltyDisplay,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (ch.statusEnum == ChallengeStatus.COMPLETED && (ch.coopSucceeded || !isCoop) && rewardDisplay != null) {
                        if (ch.rewardClaimedAt != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = str("🎉 Ödül Kutlandı ✓", "🎉 Reward Celebrated ✓"),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF10B981),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = { onIntent(ChallengeIntent.OnClaimReward(ch.id)) },
                                enabled = !isClaimingReward,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFF59E0B),
                                    contentColor = Color.Black
                                )
                            ) {
                                if (isClaimingReward) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.Black)
                                } else {
                                    Text(
                                        text = str("🎉 Ödülü Kutladık ✓", "🎉 Mark Reward Celebrated ✓"),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Co-op Progress & Team Contributions Showcase
        val acceptedParticipants = ch.participants.filter { it.inviteStatus == "ACCEPTED" }
        if (isCoop) {
            val unit = ch.coopGoalTypeEnum.localizedUnit(lang)
            val progressFrac = (ch.coopProgressPercent / 100f).coerceIn(0f, 1f)
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = str("Takım Toplamı", "Team Total"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${formatChallengeNumber(ch.coopCurrentValue)} / ${formatChallengeNumber(ch.coopTargetValue)} $unit",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (ch.coopRemainingValue > 0) {
                                    strFmt("Ödüle kalan: {0} {1}", "{0} {1} left to reward", formatChallengeNumber(ch.coopRemainingValue), unit)
                                } else {
                                    str("Hedef tamamlandı! 🎉", "Goal completed! 🎉")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                        Text(
                            text = "%${ch.coopProgressPercent}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = accent
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progressFrac },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = accent,
                        trackColor = accent.copy(alpha = 0.16f)
                    )

                    Text(
                        text = str("Takım Katkıları", "Team Contributions"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    acceptedParticipants.forEach { p ->
                        val shareFrac = (p.coopContributionPercent / 100f).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AvatarImage(
                                    profileImageUrl = p.profileImageUrl,
                                    fallbackInitial = p.name,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = if (p.isCurrentUser) "${p.name} (${str("Sen", "You")})" else p.name,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatChallengeNumber(p.coopContributionValue)} $unit (${p.coopContributionPercent}%)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (p.isCurrentUser) accent else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            LinearProgressIndicator(
                                progress = { shareFrac },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = if (p.isCurrentUser) accent else HealthColors.PrimaryGlow,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            )
                        }
                    }
                }
            }
        }

        if (!ch.note.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "💬 ${ch.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Current Round 7-Day Matrix (Both Competitive & Co-op active challenges)
        if (ch.statusEnum == ChallengeStatus.ACTIVE && acceptedParticipants.any { it.currentRoundDays.isNotEmpty() }) {
            val canShowSideBySide = acceptedParticipants.size in 2..4
            var useVerticalColumns by remember(ch.id, acceptedParticipants.size) { mutableStateOf(canShowSideBySide) }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = str("Bu Haftanın Günlük Takibi", "This Week's 7-Day Tracker"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    if (canShowSideBySide) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ) {
                            Row(
                                modifier = Modifier.padding(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (useVerticalColumns) accent.copy(alpha = 0.22f) else Color.Transparent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { useVerticalColumns = true }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ViewColumn,
                                        contentDescription = str("Yan yana görünüm", "Side-by-side view"),
                                        tint = if (useVerticalColumns) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .padding(horizontal = 7.dp, vertical = 4.dp)
                                            .size(16.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (!useVerticalColumns) accent.copy(alpha = 0.22f) else Color.Transparent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { useVerticalColumns = false }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ViewAgenda,
                                        contentDescription = str("Liste görünümü", "List view"),
                                        tint = if (!useVerticalColumns) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .padding(horizontal = 7.dp, vertical = 4.dp)
                                            .size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (supportsProofPhotos) {
                    Text(
                        text = str(
                            "📸 Günlük tik için spor + anlık kamera fotoğrafı gerekir. Güne dokunup ekleyebilir veya fotoyu görebilirsin.",
                            "📸 Both a workout and a live camera photo are required. Tap a day to snap or view the photo."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (canShowSideBySide && useVerticalColumns) {
                val maxDays = acceptedParticipants.maxOfOrNull { it.currentRoundDays.take(7).size } ?: 0
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Participant Column Headers (up to 4 side by side)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Spacer(modifier = Modifier.width(26.dp))
                            acceptedParticipants.forEach { p ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (p.isCurrentUser) accent.copy(alpha = if (isDark) 0.14f else 0.10f)
                                            else Color.Transparent
                                        )
                                        .padding(horizontal = 3.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    AvatarImage(
                                        profileImageUrl = p.profileImageUrl,
                                        fallbackInitial = p.name,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Text(
                                        text = if (p.isCurrentUser) str("Sen", "You") else p.name.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (isCoop) {
                                            "${p.currentRoundQualifiedDays}✓"
                                        } else {
                                            "${p.currentRoundQualifiedDays}/${ch.targetDaysPerWeek}${str("g", "d")} • ${p.roundPoints}p"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (p.hasMetCurrentRoundTarget && !isCoop) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Vertical Days Rows (G1..G7)
                        for (dayIdx in 0 until maxDays) {
                            val dayNumber = acceptedParticipants.firstNotNullOfOrNull {
                                it.currentRoundDays.getOrNull(dayIdx)?.dayIndex
                            } ?: (dayIdx + 1)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strFmt("G{0}", "D{0}", dayNumber),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(26.dp)
                                )
                                acceptedParticipants.forEach { p ->
                                    val day = p.currentRoundDays.getOrNull(dayIdx)
                                    if (day != null) {
                                        ChallengeDetailDayCell(
                                            participant = p,
                                            day = day,
                                            todayIso = todayIso,
                                            accent = accent,
                                            supportsProofPhotos = supportsProofPhotos,
                                            isUploadingPhoto = isUploadingPhoto,
                                            uploadingPhotoDate = uploadingPhotoDate,
                                            showDayLabel = false,
                                            onViewPhoto = { viewingProof = ChallengeProofPhotoViewerState(p, day) },
                                            onRequestCameraProof = { onRequestCameraProof(day.date) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                acceptedParticipants.forEach { p ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AvatarImage(
                                    profileImageUrl = p.profileImageUrl,
                                    fallbackInitial = p.name,
                                    modifier = Modifier.size(34.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (p.isCurrentUser) "${p.name} (${str("Sen", "You")})" else p.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isCoop) {
                                            strFmt("Bu hafta {0} tikli gün", "{0} checked days this week", p.currentRoundQualifiedDays)
                                        } else {
                                            strFmt("{0}/{1} gün • Toplam {2} tur puanı", "{0}/{1} days • {2} round pts", p.currentRoundQualifiedDays, ch.targetDaysPerWeek, p.roundPoints)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (p.hasMetCurrentRoundTarget && !isCoop) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!isCoop && p.hasMetCurrentRoundTarget) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFF10B981).copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = str("Hedef ✓", "Target ✓"),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF10B981),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                p.currentRoundDays.forEach { day ->
                                    ChallengeDetailDayCell(
                                        participant = p,
                                        day = day,
                                        todayIso = todayIso,
                                        accent = accent,
                                        supportsProofPhotos = supportsProofPhotos,
                                        isUploadingPhoto = isUploadingPhoto,
                                        uploadingPhotoDate = uploadingPhotoDate,
                                        showDayLabel = true,
                                        onViewPhoto = { viewingProof = ChallengeProofPhotoViewerState(p, day) },
                                        onRequestCameraProof = { onRequestCameraProof(day.date) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Round History Timeline
        if (detail.rounds.isNotEmpty()) {
            Text(
                text = str("Haftalık Tur Geçmişi", "Weekly Round History"),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                detail.rounds.sortedByDescending { it.roundNumber }.forEach { round ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strFmt("{0}. Hafta", "Week {0}", round.roundNumber),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                                )
                                Text(
                                    text = "${round.startDate} → ${round.endDate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            round.results.forEach { res ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = res.name,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                        if (res.isWeekStar) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = Color(0xFFFACC15),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = str(
                                            "${res.qualifiedDays}/${res.targetDays} gün • ${if (res.earnedPoint > 0) "+1 puan ✓" else "0 puan"}",
                                            "${res.qualifiedDays}/${res.targetDays}d • ${if (res.earnedPoint > 0) "+1 pt ✓" else "0 pts"}"
                                        ),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (res.earnedPoint > 0) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Actions (Nudge / Leave)
        if (ch.statusEnum == ChallengeStatus.ACTIVE || ch.statusEnum == ChallengeStatus.PENDING) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (ch.statusEnum == ChallengeStatus.ACTIVE) {
                    Button(
                        onClick = { onIntent(ChallengeIntent.OnNudgeChallenge(ch.id)) },
                        enabled = !isNudging && !isOnCooldown,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color.Black,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        if (isNudging) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else if (isOnCooldown) {
                            val remainingText = formatNudgeCooldownRemaining(remainingCooldownMs, lang)
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strFmt("{0} sonra", "In {0}", remainingText),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isCoop) str("Keep Going Dürt", "Keep Going") else str("Dürt", "Nudge"),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                OutlinedButton(
                    onClick = { showLeaveConfirm = true },
                    enabled = !isLeaving,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Rounded.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (ch.statusEnum == ChallengeStatus.PENDING) str("İptal Et", "Cancel") else str("Ayrıl", "Leave"),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ChallengeDetailDayCell(
    participant: ChallengeParticipantDto,
    day: ChallengeDayProgressDto,
    todayIso: String,
    accent: Color,
    supportsProofPhotos: Boolean,
    isUploadingPhoto: Boolean,
    uploadingPhotoDate: String?,
    showDayLabel: Boolean,
    onViewPhoto: () -> Unit,
    onRequestCameraProof: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isToday = !day.isFuture && day.date == todayIso
    val isMissedPast = !day.isFuture && !day.isQualified && day.date < todayIso
    val isPartialProgress = supportsProofPhotos && !day.isFuture && !day.isQualified && (day.hasWorkout || day.hasPhoto)
    val isTodayActionable = participant.isCurrentUser && supportsProofPhotos && isToday
    val hasViewablePhoto = day.hasPhoto && !day.photoUrl.isNullOrBlank()
    val isUploadingThisDay = participant.isCurrentUser && isUploadingPhoto && uploadingPhotoDate == day.date
    val isClickable = !isUploadingThisDay && (hasViewablePhoto || isTodayActionable)

    val bg = when {
        day.isQualified -> Color(0xFF10B981).copy(alpha = 0.20f)
        isPartialProgress -> Color(0xFFF59E0B).copy(alpha = 0.18f)
        isMissedPast -> Color(0xFFEF4444).copy(alpha = 0.14f)
        isToday -> accent.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .then(
                if (isTodayActionable && !day.isQualified) {
                    Modifier.border(
                        width = 1.dp,
                        color = accent.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(10.dp)
                    )
                } else {
                    Modifier
                }
            )
            .then(
                if (isClickable) {
                    Modifier.clickable {
                        if (hasViewablePhoto) {
                            onViewPhoto()
                        } else if (isTodayActionable) {
                            onRequestCameraProof()
                        }
                    }
                } else {
                    Modifier
                }
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (showDayLabel) {
            Text(
                text = strFmt("G{0}", "D{0}", day.dayIndex),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier.size(30.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                isUploadingThisDay -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = accent
                    )
                }
                hasViewablePhoto -> {
                    var thumbState by remember(day.photoUrl) {
                        mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty)
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (thumbState !is AsyncImagePainter.State.Success) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        AsyncImage(
                            model = day.photoUrl,
                            contentDescription = str("Antrenman fotoğrafı", "Workout proof photo"),
                            contentScale = ContentScale.Crop,
                            onState = { thumbState = it },
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    width = 1.5.dp,
                                    color = if (day.isQualified) Color(0xFF10B981) else Color(0xFFF59E0B),
                                    shape = RoundedCornerShape(8.dp)
                                )
                        )
                        if (day.isQualified) {
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(9.dp)
                                )
                            }
                        }
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    day.isQualified -> Color(0xFF10B981)
                                    isPartialProgress -> Color(0xFFF59E0B).copy(alpha = 0.25f)
                                    isMissedPast -> Color(0xFFEF4444)
                                    day.isFuture -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                    else -> Color.Transparent
                                }
                            )
                            .then(
                                if (isToday && !day.isQualified) {
                                    Modifier.border(1.5.dp, accent.copy(alpha = 0.75f), CircleShape)
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            day.isQualified -> Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            isTodayActionable -> Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = str("Fotoğraf çek", "Take photo"),
                                tint = if (day.hasWorkout) Color(0xFFF59E0B) else accent,
                                modifier = Modifier.size(13.dp)
                            )
                            isMissedPast -> Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
        Text(
            text = when {
                day.isFuture -> "·"
                supportsProofPhotos && isTodayActionable && !day.hasPhoto && day.hasWorkout -> str("Foto!", "Snap!")
                supportsProofPhotos && day.hasPhoto && !day.hasWorkout && !isMissedPast -> str("Spor!", "Log!")
                supportsProofPhotos -> "${day.actualValue}${str("dk", "m")}"
                day.actualValue > 0 -> "${day.actualValue}"
                else -> "0"
            },
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = when {
                day.isQualified -> Color(0xFF10B981)
                isPartialProgress -> Color(0xFFF59E0B)
                isMissedPast -> Color(0xFFEF4444)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1
        )
    }
}

@Composable
private fun ChallengeProofPhotoDialog(
    participant: ChallengeParticipantDto,
    day: ChallengeDayProgressDto,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AvatarImage(
                        profileImageUrl = participant.profileImageUrl,
                        fallbackInitial = participant.name,
                        modifier = Modifier.size(36.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (participant.isCurrentUser) {
                                "${participant.name} (${str("Sen", "You")})"
                            } else {
                                participant.name
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${day.date} • ${day.actualValue}/${day.targetValue} ${str("dk", "min")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = str("Kapat", "Close"))
                    }
                }

                var photoRetryNonce by remember(day.photoUrl) { mutableStateOf(0) }
                var fullPhotoState by remember(day.photoUrl, photoRetryNonce) {
                    mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty)
                }
                val photoModel = remember(day.photoUrl, photoRetryNonce) {
                    val base = day.photoUrl
                    if (base.isNullOrBlank() || photoRetryNonce == 0) {
                        base
                    } else {
                        val sep = if (base.contains("?")) "&" else "?"
                        "${base}${sep}retry=$photoRetryNonce"
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = photoModel,
                        contentDescription = str("Antrenman kanıt fotoğrafı", "Workout proof photo"),
                        contentScale = ContentScale.Crop,
                        onState = { fullPhotoState = it },
                        modifier = Modifier.fillMaxSize()
                    )
                    when (fullPhotoState) {
                        is AsyncImagePainter.State.Loading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp
                            )
                        }
                        is AsyncImagePainter.State.Error -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = str("Fotoğraf yüklenemedi", "Could not load photo"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(onClick = { photoRetryNonce++ }) {
                                    Text(str("Tekrar Dene", "Retry"))
                                }
                            }
                        }
                        else -> Unit
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (day.isQualified) {
                            Color(0xFF10B981).copy(alpha = 0.92f)
                        } else {
                            Color(0xFFF59E0B).copy(alpha = 0.92f)
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (day.isQualified) {
                                str("Spor + Foto ✓", "Workout + Photo ✓")
                            } else {
                                str("Spor kaydı bekleniyor", "Waiting for workout log")
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (day.isQualified) Color.White else Color.Black,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
