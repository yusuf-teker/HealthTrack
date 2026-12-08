package com.yusufteker.healthtrack.feature.challenge.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.*
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.feature.challenge.presentation.components.ChallengeDetailSheet
import com.yusufteker.healthtrack.feature.challenge.presentation.components.CreateChallengeSheet
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.AvatarImage
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.GradientText
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

@Composable
fun ChallengeScreen(
    state: ChallengeState,
    onIntent: (ChallengeIntent) -> Unit,
    onOpenGuestAuth: () -> Unit = {},
    onRequestCameraProof: (challengeId: String, date: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()

    if (state.isCreateSheetOpen) {
        CreateChallengeSheet(
            form = state.form,
            friends = state.friends,
            isLoadingFriends = state.isLoadingFriends,
            isSubmitting = state.isSubmittingCreate,
            errorMessage = state.createError,
            onIntent = onIntent,
            onDismiss = { onIntent(ChallengeIntent.OnDismissCreateSheet) }
        )
    }

    state.selectedDetail?.let { detail ->
        ChallengeDetailSheet(
            detail = detail,
            isNudging = state.isNudging,
            isLeaving = state.isLeavingChallenge,
            isClaimingReward = state.isClaimingReward,
            isUploadingPhoto = state.isUploadingPhoto,
            uploadingPhotoDate = state.uploadingPhotoDate,
            nudgeUnlockAtMs = state.nudgeUnlockAtByChallengeId[detail.challenge.id],
            onIntent = onIntent,
            onRequestCameraProof = { date -> onRequestCameraProof(detail.challenge.id, date) },
            onDismiss = { onIntent(ChallengeIntent.OnDismissDetail) }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clearFocusOnTap()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    GradientText(
                        text = str("Challenge", "Challenges"),
                        colors = HealthColors.GradientPrimary,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                    )
                    Text(
                        text = str(
                            "Ortak hedefler, 1v1 düello & grup yarışmaları",
                            "Co-op goals, 1v1 duels & group competitions"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!state.isGuest) {
                        IconButton(
                            onClick = { onIntent(ChallengeIntent.OnRefresh) },
                            enabled = !state.isRefreshing,
                            modifier = Modifier.bounceClick()
                        ) {
                            if (state.isRefreshing) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = str("Yenile", "Refresh"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .bounceClick()
                                .clickable { onIntent(ChallengeIntent.OnOpenCreateSheet()) },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Brush.horizontalGradient(HealthColors.GradientPrimary))
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = HealthColors.OnPrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = str("Yeni", "New"),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = HealthColors.OnPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (state.isGuest) {
                GuestChallengeCard(onOpenGuestAuth = onOpenGuestAuth)
                return@Column
            }

            // Single sleek 2-pill switcher (Aktif | Şampiyonlar)
            val pendingCount = state.overview?.pendingInviteCount ?: 0
            ChallengeSectionSwitcher(
                selected = state.selectedSection,
                pendingCount = pendingCount,
                isDark = isDark,
                onSelect = { onIntent(ChallengeIntent.OnSectionSelected(it)) }
            )

            if (state.isLoading && state.overview == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                val overview = state.overview ?: ChallengesOverviewResponseDto()
                when (state.selectedSection) {
                    ChallengeTabSection.ACTIVE -> {
                        ActiveChallengesSection(
                            overview = overview,
                            pendingActionIds = state.pendingActionChallengeIds,
                            onIntent = onIntent,
                            isDark = isDark
                        )
                    }
                    ChallengeTabSection.CHAMPIONS -> {
                        ChampionsAndHistorySection(
                            overview = overview,
                            onIntent = onIntent,
                            isDark = isDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (state.isLoadingDetail) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun GuestChallengeCard(onOpenGuestAuth: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = Color(0xFFFACC15),
                modifier = Modifier.size(42.dp)
            )
            Text(
                text = str("Arkadaşlarınla Challenge Başlat", "Challenge Your Friends"),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )
            Text(
                text = str(
                    "Spor ve kalori disiplini yarışmalarına katılmak, haftalık puanlar toplamak ve şampiyonlar listesine girmek için giriş yap.",
                    "Sign in to create 1v1 or group fitness & nutrition challenges, earn weekly points, and climb the Champions board."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onOpenGuestAuth,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(str("Giriş Yap / Hesap Oluştur", "Sign In / Create Account"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ChallengeSectionSwitcher(
    selected: ChallengeTabSection,
    pendingCount: Int,
    isDark: Boolean,
    onSelect: (ChallengeTabSection) -> Unit
) {
    val lang = appLang()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) Color(0xFF131B2E) else Color(0xFFE8EEF5),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ChallengeTabSection.entries.forEach { sec ->
                val isSelected = sec == selected
                val bg = if (isSelected) {
                    Brush.horizontalGradient(HealthColors.GradientPrimary)
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .bounceClick()
                        .clickable { onSelect(sec) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (sec == ChallengeTabSection.ACTIVE) Icons.Rounded.FitnessCenter else Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = if (isSelected) HealthColors.OnPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = sec.localizedTitle(lang),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                            ),
                            color = if (isSelected) HealthColors.OnPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (sec == ChallengeTabSection.ACTIVE && pendingCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFEF4444)
                            ) {
                                Text(
                                    text = "$pendingCount",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveChallengesSection(
    overview: ChallengesOverviewResponseDto,
    pendingActionIds: Set<String>,
    onIntent: (ChallengeIntent) -> Unit,
    isDark: Boolean
) {
    val lang = appLang()
    val running = overview.activeChallenges.filter { it.statusEnum == ChallengeStatus.ACTIVE }
    val sentPending = overview.activeChallenges.filter { it.statusEnum == ChallengeStatus.PENDING }

    if (overview.pendingInvites.isNotEmpty()) {
        Text(
            text = str("Gelen Davetler (${overview.pendingInvites.size})", "Incoming Invites (${overview.pendingInvites.size})"),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
        )
        overview.pendingInvites.forEach { invite ->
            IncomingInviteCard(
                challenge = invite,
                isBusy = pendingActionIds.contains(invite.id),
                onAccept = { onIntent(ChallengeIntent.OnRespondInvite(invite.id, true)) },
                onDecline = { onIntent(ChallengeIntent.OnRespondInvite(invite.id, false)) }
            )
        }
    }

    if (running.isNotEmpty()) {
        Text(
            text = str("Devam Edenler", "Active Challenges"),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
        )
        running.forEach { ch ->
            when {
                ch.isCoop -> CoopChallengeCard(
                    challenge = ch,
                    isDark = isDark,
                    onClick = { onIntent(ChallengeIntent.OnOpenDetail(ch.id)) }
                )
                ch.isGroup -> GroupChallengeCard(
                    challenge = ch,
                    isDark = isDark,
                    onClick = { onIntent(ChallengeIntent.OnOpenDetail(ch.id)) }
                )
                else -> DuelChallengeCard(
                    challenge = ch,
                    isDark = isDark,
                    onClick = { onIntent(ChallengeIntent.OnOpenDetail(ch.id)) }
                )
            }
        }
    }

    if (sentPending.isNotEmpty()) {
        Text(
            text = str("Yanıt Bekleyen Davetlerim", "Awaiting Response"),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        sentPending.forEach { ch ->
            SentPendingChallengeCard(
                challenge = ch,
                isBusy = pendingActionIds.contains(ch.id),
                onCancel = { onIntent(ChallengeIntent.OnLeaveOrCancelChallenge(ch.id)) }
            )
        }
    }

    if (overview.pendingInvites.isEmpty() && running.isEmpty() && sentPending.isEmpty()) {
        EmptyChallengeState(onIntent = onIntent, lang = lang)
    }
}

@Composable
private fun IncomingInviteCard(
    challenge: ChallengeDto,
    isBusy: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val lang = appLang()
    val creator = challenge.participants.firstOrNull { it.userId == challenge.creatorId }
    val isWorkout = challenge.typeEnum == ChallengeType.WORKOUT_DAYS
    val accent = if (isWorkout) Color(0xFFF59E0B) else Color(0xFF10B981)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderGradient = listOf(accent.copy(alpha = 0.65f), HealthColors.PrimaryGlow.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AvatarImage(
                    profileImageUrl = creator?.profileImageUrl,
                    fallbackInitial = creator?.name ?: "?",
                    modifier = Modifier.size(40.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = challenge.localizedTitle(lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = str(
                            "${creator?.name ?: "Arkadaşın"} seni davet etti • ${challenge.localizedDurationLabel(lang)}",
                            "${creator?.name ?: "Friend"} invited you • ${challenge.localizedDurationLabel(lang)}"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (challenge.isGroup) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFA855F7).copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = str("Grup", "Group"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFA855F7),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.12f)
            ) {
                Text(
                    text = challenge.localizedRuleSummary(lang),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            ChallengeStakesBanner(challenge = challenge)

            if (!challenge.note.isNullOrBlank()) {
                Text(
                    text = "💬 \"${challenge.note}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDecline,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(str("Reddet", "Decline"))
                }
                Button(
                    onClick = onAccept,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(str("Kabul Et", "Accept"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DuelChallengeCard(
    challenge: ChallengeDto,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val lang = appLang()
    val isWorkout = challenge.typeEnum == ChallengeType.WORKOUT_DAYS
    val accent = if (isWorkout) Color(0xFFF59E0B) else Color(0xFF10B981)
    val me = challenge.myParticipant
    val opp = challenge.opponentParticipant

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderGradient = listOf(accent.copy(alpha = 0.45f), HealthColors.PrimaryGlow.copy(alpha = 0.25f)),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Meta Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isWorkout) Icons.Rounded.FitnessCenter else Icons.Rounded.Restaurant,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Column {
                        Text(
                            text = challenge.localizedTitle(lang),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = challenge.localizedRuleSummary(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = str(
                            "${challenge.currentRoundNumber}/${challenge.durationWeeks}.H • ${challenge.daysRemainingInRound}g",
                            "W${challenge.currentRoundNumber}/${challenge.durationWeeks} • ${challenge.daysRemainingInRound}d"
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Stakes Showcase (Reward / Penalty)
            ChallengeStakesBanner(challenge = challenge)

            // VS Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ParticipantDuelColumn(
                    participant = me,
                    targetDays = challenge.targetDaysPerWeek,
                    accent = accent,
                    isDark = isDark,
                    modifier = Modifier.weight(1f)
                )

                Column(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${me?.roundPoints ?: 0} - ${opp?.roundPoints ?: 0}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = str("TUR SKORU", "ROUND PTS"),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                ParticipantDuelColumn(
                    participant = opp,
                    targetDays = challenge.targetDaysPerWeek,
                    accent = accent,
                    isDark = isDark,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ParticipantDuelColumn(
    participant: ChallengeParticipantDto?,
    targetDays: Int,
    accent: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        AvatarImage(
            profileImageUrl = participant?.profileImageUrl,
            fallbackInitial = participant?.name ?: "?",
            modifier = Modifier.size(44.dp)
        )
        Text(
            text = if (participant?.isCurrentUser == true) {
                str("Sen", "You")
            } else {
                participant?.name?.substringBefore(" ") ?: "—"
            },
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        val done = participant?.currentRoundQualifiedDays ?: 0
        Text(
            text = "$done/$targetDays ${str("gün", "d")}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (done >= targetDays) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant
        )
        // Mini day indicators (7 days: green ✓ / red ✕ / today ring / future dot)
        val days = participant?.currentRoundDays.orEmpty()
        if (days.isNotEmpty()) {
            ChallengeMiniDayIndicatorsRow(
                days = days,
                accent = accent,
                isDark = isDark
            )
        }
    }
}

@Composable
private fun ChallengeMiniDayIndicatorsRow(
    days: List<ChallengeDayProgressDto>,
    accent: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val todayIso = remember { getTodayIso() }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        days.take(7).forEach { d ->
            val isMissedPast = !d.isFuture && !d.isQualified && d.date < todayIso
            val isTodayPending = !d.isFuture && !d.isQualified && d.date == todayIso
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            d.isQualified -> Color(0xFF10B981)
                            isMissedPast -> Color(0xFFEF4444)
                            d.isFuture -> if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0)
                            else -> Color.Transparent
                        }
                    )
                    .then(
                        if (isTodayPending) {
                            Modifier.border(1.2.dp, accent.copy(alpha = 0.7f), CircleShape)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    d.isQualified -> Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(9.dp)
                    )
                    isMissedPast -> Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(9.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupChallengeCard(
    challenge: ChallengeDto,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val lang = appLang()
    val isWorkout = challenge.typeEnum == ChallengeType.WORKOUT_DAYS
    val accent = if (isWorkout) Color(0xFFF59E0B) else Color(0xFF10B981)
    val accepted = challenge.participants.filter { it.inviteStatus == "ACCEPTED" }
    val displayRows = accepted.take(5).let { top5 ->
        val me = accepted.firstOrNull { it.isCurrentUser }
        if (me != null && top5.none { it.userId == me.userId }) top5 + me else top5
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderGradient = listOf(Color(0xFFA855F7).copy(alpha = 0.50f), accent.copy(alpha = 0.30f)),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xFFA855F7).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Group,
                            contentDescription = null,
                            tint = Color(0xFFA855F7),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Column {
                        Text(
                            text = challenge.localizedTitle(lang),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = challenge.localizedRuleSummary(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFA855F7).copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "${accepted.size} ${str("Kişi", "Players")} • ${challenge.currentRoundNumber}/${challenge.durationWeeks}.H",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFA855F7),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            ChallengeStakesBanner(challenge = challenge)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                displayRows.forEach { p ->
                    val rank = accepted.indexOfFirst { it.userId == p.userId } + 1
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (p.isCurrentUser) {
                            accent.copy(alpha = if (isDark) 0.14f else 0.10f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "#$rank",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                color = if (rank == 1) Color(0xFFFACC15) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            AvatarImage(
                                profileImageUrl = p.profileImageUrl,
                                fallbackInitial = p.name,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (p.isCurrentUser) "${p.name} (${str("Sen", "You")})" else p.name,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (p.currentRoundDays.isNotEmpty()) {
                                    ChallengeMiniDayIndicatorsRow(
                                        days = p.currentRoundDays,
                                        accent = accent,
                                        isDark = isDark
                                    )
                                }
                            }
                            Text(
                                text = "${p.currentRoundQualifiedDays}/${challenge.targetDaysPerWeek} ${str("gün", "d")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (p.hasMetCurrentRoundTarget) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = accent.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "${p.roundPoints}p",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SentPendingChallengeCard(
    challenge: ChallengeDto,
    isBusy: Boolean,
    onCancel: () -> Unit
) {
    val lang = appLang()
    val invitees = challenge.participants.filter { !it.isCurrentUser }
    val names = invitees.joinToString(", ") { it.name.substringBefore(" ") }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = challenge.localizedTitle(lang),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = str(
                        "Beklenen: $names • ${challenge.localizedDurationLabel(lang)}",
                        "Waiting on: $names • ${challenge.localizedDurationLabel(lang)}"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(onClick = onCancel, enabled = !isBusy) {
                Text(str("İptal", "Cancel"), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun EmptyChallengeState(
    onIntent: (ChallengeIntent) -> Unit,
    lang: com.yusufteker.healthtrack.core.i18n.AppLanguage
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = Color(0xFFFACC15),
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = str("Henüz aktif challenge'ın yok", "No active challenges yet"),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )
            Text(
                text = str(
                    "Bir veya birden fazla arkadaşını davet et; her hafta puan topla, serini ateşle!",
                    "Invite one or more friends, earn weekly round points, and crown the Champion!"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onIntent(
                            ChallengeIntent.OnOpenCreateSheet(
                                presetMode = ChallengeMode.COOP,
                                presetCoopGoalType = CoopGoalType.CALORIES_BURNED,
                                presetCoopTarget = 25_000,
                                presetWeeks = 4
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = str("🤝 25K Ortak", "🤝 25K Co-op"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = {
                        onIntent(
                            ChallengeIntent.OnOpenCreateSheet(
                                presetMode = ChallengeMode.COMPETITIVE,
                                presetType = ChallengeType.WORKOUT_DAYS,
                                presetDays = 3,
                                presetMinutes = 20,
                                presetWeeks = 4
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = str("3 Gün Spor", "3d Workout"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = {
                        onIntent(
                            ChallengeIntent.OnOpenCreateSheet(
                                presetMode = ChallengeMode.COMPETITIVE,
                                presetType = ChallengeType.CALORIE_LIMIT,
                                presetDays = 5,
                                presetTolerance = 5,
                                presetWeeks = 4
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = str("5 Gün Kalori", "5d Calorie"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ChampionsAndHistorySection(
    overview: ChallengesOverviewResponseDto,
    onIntent: (ChallengeIntent) -> Unit,
    isDark: Boolean
) {
    val lang = appLang()

    // 1. Challenge Şampiyonları (Hall of Fame)
    Text(
        text = str("Challenge Şampiyonları", "Challenge Champions"),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
    )
    if (overview.champions.isEmpty()) {
        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
            Text(
                text = str(
                    "Tamamlanan ilk challenge'dan sonra şampiyonlar podyumu burada açılır.",
                    "The Champions podium unlocks after your first completed challenge."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            overview.champions.take(10).forEach { champ ->
                val medalColor = when (champ.rank) {
                    1 -> Color(0xFFFACC15)
                    2 -> Color(0xFFCBD5E1)
                    3 -> Color(0xFFCD7F32)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    borderGradient = if (champ.rank == 1) {
                        listOf(Color(0xFFFACC15).copy(alpha = 0.6f), HealthColors.PrimaryGlow.copy(alpha = 0.25f))
                    } else null,
                    elevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = when (champ.rank) {
                                1 -> "🥇"
                                2 -> "🥈"
                                3 -> "🥉"
                                else -> "#${champ.rank}"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = medalColor
                        )
                        AvatarImage(
                            profileImageUrl = champ.profileImageUrl,
                            fallbackInitial = champ.name,
                            modifier = Modifier.size(38.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (champ.isCurrentUser) "${champ.name} (${str("Sen", "You")})" else champ.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = str(
                                    "${champ.totalRoundPoints} tur puanı • ${champ.totalWeekStars} hafta yıldızı",
                                    "${champ.totalRoundPoints} round pts • ${champ.totalWeekStars} week stars"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = medalColor.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MilitaryTech,
                                    contentDescription = null,
                                    tint = medalColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${champ.championshipsWon}🏆",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = medalColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 2. Arkadaş Karnesi (Head-to-Head)
    if (overview.headToHead.isNotEmpty()) {
        Text(
            text = str("Arkadaş Karnesi (H2H)", "Head-to-Head Records"),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            overview.headToHead.forEach { h2h ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AvatarImage(
                            profileImageUrl = h2h.profileImageUrl,
                            fallbackInitial = h2h.name,
                            modifier = Modifier.size(38.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = h2h.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = str(
                                    "${h2h.totalChallengesTogether} challenge • Skor ${h2h.myTotalRoundPoints}-${h2h.friendTotalRoundPoints}",
                                    "${h2h.totalChallengesTogether} challenges • Pts ${h2h.myTotalRoundPoints}-${h2h.friendTotalRoundPoints}"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isDark) Color(0xFF172033) else Color(0xFFEAF0F7)
                        ) {
                            Text(
                                text = str(
                                    "${h2h.duelWins}G - ${h2h.duelLosses}M - ${h2h.duelTies}B",
                                    "${h2h.duelWins}W - ${h2h.duelLosses}L - ${h2h.duelTies}T"
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // 3. Geçmiş Challenge'lar
    if (overview.completedChallenges.isNotEmpty()) {
        Text(
            text = str("Tamamlanan Challenge'lar", "Completed Challenges"),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            overview.completedChallenges.forEach { ch ->
                val winner = ch.participants.firstOrNull { it.userId == ch.winnerUserId }
                val meWon = !ch.isTie && ch.winnerUserId == ch.myParticipant?.userId
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = 2.dp,
                    onClick = { onIntent(ChallengeIntent.OnOpenDetail(ch.id)) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (meWon) Color(0xFFFACC15) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ch.localizedRewardDisplay(lang) ?: ch.localizedTitle(lang),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (ch.isCoop) {
                                    "${formatChallengeNumber(ch.coopCurrentValue)}/${formatChallengeNumber(ch.coopTargetValue)} ${ch.coopGoalTypeEnum.localizedUnit(lang)} • %${ch.coopProgressPercent}"
                                } else {
                                    "${ch.localizedDurationLabel(lang)} • ${ch.localizedRuleSummary(lang)}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val coopWon = ch.isCoop && ch.coopSucceeded
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (meWon || coopWon) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Text(
                                text = when {
                                    ch.isCoop && ch.coopSucceeded && ch.rewardClaimedAt != null -> str("Kutlandı ✓", "Celebrated ✓")
                                    ch.isCoop && ch.coopSucceeded -> str("Ödül Açıldı 🎉", "Unlocked 🎉")
                                    ch.isCoop -> str("Kaçtı 😈", "Missed 😈")
                                    ch.isTie -> str("Berabere", "Tie")
                                    meWon -> str("Kazandın 🏆", "Won 🏆")
                                    winner != null -> winner.name.substringBefore(" ")
                                    else -> str("Bitti", "Done")
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (meWon || coopWon) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChallengeStakesBanner(
    challenge: ChallengeDto,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val rewardDisplay = challenge.localizedRewardDisplay(lang)
    val penaltyDisplay = challenge.penaltyTitle?.trim()?.takeIf { it.isNotBlank() }
    if (rewardDisplay == null && penaltyDisplay == null) return

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF59E0B).copy(alpha = 0.11f),
        border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.30f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (rewardDisplay != null) {
                Text(
                    text = "${str("🏆 ÖDÜL:", "🏆 REWARD:")} $rewardDisplay",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFFFACC15),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (penaltyDisplay != null) {
                Text(
                    text = "${str("😈 Ceza:", "😈 Stakes:")} $penaltyDisplay",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFFFB7185),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CoopChallengeCard(
    challenge: ChallengeDto,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val gold = Color(0xFFFACC15)
    val emerald = Color(0xFF10B981)
    val unit = challenge.coopGoalTypeEnum.localizedUnit(lang)
    val progressFrac = (challenge.coopProgressPercent / 100f).coerceIn(0f, 1f)
    val accepted = challenge.participants.filter { it.inviteStatus == "ACCEPTED" }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        borderGradient = listOf(gold.copy(alpha = 0.60f), emerald.copy(alpha = 0.45f)),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = emerald.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = str("🤝 ORTAK HEDEF", "🤝 CO-OP GOAL"),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = emerald,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "${accepted.size} ${str("Kişi", "Players")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (challenge.daysRemainingTotal > 0) {
                    Text(
                        text = str("${challenge.daysRemainingTotal} gün kaldı", "${challenge.daysRemainingTotal}d left"),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Prominent Reward Showcase or Fallback Title
            val rewardDisplay = challenge.localizedRewardDisplay(lang)
            val penaltyDisplay = challenge.penaltyTitle?.trim()?.takeIf { it.isNotBlank() }
            if (rewardDisplay != null || penaltyDisplay != null) {
                ChallengeStakesBanner(challenge = challenge)
            } else {
                Text(
                    text = challenge.localizedTitle(lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Progress Bar + Numbers
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "${formatChallengeNumber(challenge.coopCurrentValue)} / ${formatChallengeNumber(challenge.coopTargetValue)} $unit",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "%${challenge.coopProgressPercent}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = emerald
                    )
                }
                LinearProgressIndicator(
                    progress = { progressFrac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = emerald,
                    trackColor = emerald.copy(alpha = 0.16f)
                )
            }

            // Remaining Callout + Team Share Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (challenge.coopRemainingValue > 0) {
                        str(
                            "🔥 Ödüle kalan: ${formatChallengeNumber(challenge.coopRemainingValue)} $unit",
                            "🔥 Left: ${formatChallengeNumber(challenge.coopRemainingValue)} $unit"
                        )
                    } else {
                        str("🎉 Ödül Kilidi Açıldı!", "🎉 Reward Unlocked!")
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (challenge.coopRemainingValue > 0) Color(0xFFF59E0B) else emerald
                )

                val shareSummary = accepted.take(2).joinToString(" · ") { p ->
                    val label = if (p.isCurrentUser) trEn("Sen", "You", lang) else p.name.substringBefore(" ")
                    "$label %${p.coopContributionPercent}"
                }
                if (shareSummary.isNotBlank()) {
                    Text(
                        text = shareSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
