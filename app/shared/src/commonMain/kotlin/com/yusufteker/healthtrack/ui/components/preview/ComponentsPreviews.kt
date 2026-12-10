package com.yusufteker.healthtrack.ui.components.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.BadgeId
import com.yusufteker.healthtrack.core.model.CelebrationEvent
import com.yusufteker.healthtrack.core.model.CelebrationType
import com.yusufteker.healthtrack.core.model.ChallengeDto
import com.yusufteker.healthtrack.core.model.ChallengeParticipantDto
import com.yusufteker.healthtrack.core.model.DeviceSleepRecord
import com.yusufteker.healthtrack.core.model.FriendHealthProfileDto
import com.yusufteker.healthtrack.core.model.FriendUserDto
import com.yusufteker.healthtrack.core.model.FriendWeightPointDto
import com.yusufteker.healthtrack.core.model.FriendWeightSummaryDto
import com.yusufteker.healthtrack.core.model.FriendWorkoutActivityDto
import com.yusufteker.healthtrack.core.model.MotivationalToastEvent
import com.yusufteker.healthtrack.core.model.SportType
import com.yusufteker.healthtrack.core.model.WidgetTelemetrySnapshot
import com.yusufteker.healthtrack.core.sync.BioTelemetryScoreEngine
import com.yusufteker.healthtrack.core.sync.DailyRecapSnapshot
import com.yusufteker.healthtrack.core.sync.WeeklySummarySnapshot
import com.yusufteker.healthtrack.theme.HealthTrackTheme
import com.yusufteker.healthtrack.ui.components.*

@Preview
@Composable
fun CalorieProgressGaugePreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CalorieProgressGauge(
                consumedCalories = 1750,
                targetCalories = 2200,
                burnedCalories = 380,
                proteinCurrent = 118.0,
                proteinTarget = 145.0,
                carbsCurrent = 185.0,
                carbsTarget = 240.0,
                fatCurrent = 52.0,
                fatTarget = 70.0,
                onEditGoalsClick = {}
            )
        }
    }
}

@Preview
@Composable
fun CalorieProgressGaugeBlueInitialPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CalorieProgressGauge(
                consumedCalories = 650,
                targetCalories = 2200,
                burnedCalories = 150,
                proteinCurrent = 42.0,
                proteinTarget = 145.0,
                carbsCurrent = 70.0,
                carbsTarget = 240.0,
                fatCurrent = 18.0,
                fatTarget = 70.0
            )
        }
    }
}

@Preview
@Composable
fun CalorieProgressGaugeYellowApproachingPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CalorieProgressGauge(
                consumedCalories = 1350,
                targetCalories = 2200,
                burnedCalories = 280,
                proteinCurrent = 90.0,
                proteinTarget = 145.0,
                carbsCurrent = 140.0,
                carbsTarget = 240.0,
                fatCurrent = 42.0,
                fatTarget = 70.0
            )
        }
    }
}

@Preview
@Composable
fun CalorieProgressGaugeExceededRedPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CalorieProgressGauge(
                consumedCalories = 2480,
                targetCalories = 2200,
                burnedCalories = 500,
                proteinCurrent = 165.0,
                proteinTarget = 145.0,
                carbsCurrent = 270.0,
                carbsTarget = 240.0,
                fatCurrent = 82.0,
                fatTarget = 70.0
            )
        }
    }
}

@Preview
@Composable
fun DaysStripSelectorPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            DaysStripSelector(
                selectedDate = "2026-11-06",
                onDateSelected = {},
                onPrevWeek = {},
                onNextWeek = {}
            )
        }
    }
}

@Preview
@Composable
fun DaysStripSelectorLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            DaysStripSelector(
                selectedDate = "2026-11-06",
                onDateSelected = {},
                onPrevWeek = {},
                onNextWeek = {},
                markedDates = setOf("2026-11-02", "2026-11-04", "2026-11-06")
            )
        }
    }
}

@Preview
@Composable
fun HealthDatePickerDialogDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        HealthDatePickerDialog(
            selectedDate = "2026-11-06",
            onDateSelected = {},
            onDismiss = {},
            markedDates = setOf("2026-11-02", "2026-11-04", "2026-11-06", "2026-11-10")
        )
    }
}

@Preview
@Composable
fun HealthDatePickerDialogLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        HealthDatePickerDialog(
            selectedDate = "2026-11-06",
            onDateSelected = {},
            onDismiss = {},
            markedDates = setOf("2026-11-02", "2026-11-04", "2026-11-06", "2026-11-10")
        )
    }
}

@Preview
@Composable
fun GlassCardPreview() {
    HealthTrackTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    GradientText(
                        text = "Bioluminescent GlassCard",
                        style = TextStyle(fontSize = 18.sp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Smoked obsidian background with luxury glowing neon cyan/emerald border accents.",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun HealthBrandLogoDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(Color(0xFF0B0F19))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            HealthBrandLogo(size = 64.dp)
        }
    }
}

@Preview
@Composable
fun PlusActionIconsPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        Row(
            modifier = Modifier
                .background(Color(0xFF0B0F19))
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ForkSpoonPlusIcon(
                modifier = Modifier.size(36.dp),
                tint = Color(0xFF0DF2A6)
            )
            CrossedBarbellPlusIcon(
                modifier = Modifier.size(36.dp),
                tint = Color(0xFFF97316)
            )
        }
    }
}

@Preview
@Composable
fun PlusActionIconsPreviewLight() {
    HealthTrackTheme(darkTheme = false) {
        Row(
            modifier = Modifier
                .background(Color(0xFFF8FAFC))
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ForkSpoonPlusIcon(
                modifier = Modifier.size(36.dp),
                tint = Color(0xFF007A55)
            )
            CrossedBarbellPlusIcon(
                modifier = Modifier.size(36.dp),
                tint = Color(0xFFC2410C)
            )
        }
    }
}

@Preview
@Composable
fun HealthBrandLogoLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .background(Color(0xFFF8FAFC))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            HealthBrandLogo(size = 64.dp)
        }
    }
}

@Preview
@Composable
fun ShimmeringStreakPillDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Row(
            modifier = Modifier
                .background(Color(0xFF0B0F19))
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ShimmeringStreakPill(streakDays = 0, isActiveToday = false, level = 1, onClick = {})
            ShimmeringStreakPill(streakDays = 5, isActiveToday = true, level = 3, onClick = {})
            ShimmeringStreakPill(streakDays = 16, isActiveToday = true, level = 8, onClick = {})
        }
    }
}

@Preview
@Composable
fun ConfettiCelebrationOverlayDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0B0F19))
        ) {
            ConfettiCelebrationOverlay(
                event = CelebrationEvent(
                    id = "preview_badge",
                    type = CelebrationType.BADGE_UNLOCKED,
                    titleTr = "Rozet Seviyesi Yükseldi!",
                    titleEn = "Badge Leveled Up!",
                    subtitleTr = "Seri Ateşi (Sv. 2/5) • 7 gün hedefine ulaştın!",
                    subtitleEn = "Streak Flame (Lv. 2/5) • Reached 7 days!",
                    xpBonus = 150,
                    badgeId = BadgeId.STREAK_MASTER,
                    badgeStageLevel = 2
                ),
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun ShimmeringAiButtonDarkAndLightPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HealthTrackTheme(darkTheme = true) {
            Column(
                modifier = Modifier
                    .background(Color(0xFF0B0F19))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShimmeringAiButton(
                    text = "AI ile Hesapla (75.0 kg bazlı)",
                    isLoading = false,
                    enabled = true,
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
                ShimmeringAiButton(
                    text = "AI ile Hesapla",
                    isLoading = false,
                    enabled = false,
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        HealthTrackTheme(darkTheme = false) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFF8FAFC))
                    .padding(16.dp)
            ) {
                ShimmeringAiButton(
                    text = "AI ile Hesapla",
                    isLoading = false,
                    enabled = true,
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview
@Composable
fun MotivationalToastHostPreview() {
    val sampleEvent = MotivationalToastEvent(
        id = "preview_workout",
        xpEarned = 30,
        titleTr = "Harika Antrenman! +30 XP",
        titleEn = "Awesome Workout! +30 XP",
        subtitleTr = "Günlük hedefin %82 tamamlandı • Kalan 55 kcal",
        subtitleEn = "82% of daily burn goal done • 55 kcal to go",
        progressFraction = 0.82f,
        accentColorHex = 0xFFF97316
    )
    Column {
        HealthTrackTheme(darkTheme = true) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0B0F19))
                    .padding(bottom = 24.dp)
            ) {
                MotivationalToastHost(event = sampleEvent, onDismiss = {})
            }
        }
        HealthTrackTheme(darkTheme = false) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC))
                    .padding(bottom = 24.dp)
            ) {
                MotivationalToastHost(event = sampleEvent, onDismiss = {})
            }
        }
    }
}

@Preview
@Composable
fun WidgetLivePreviewDarkPreview() {
    val sample = WidgetTelemetrySnapshot.sample(languageCode = "tr", isDarkTheme = true)
    HealthTrackTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF091224))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WidgetLivePreviewMedium(snapshot = sample, onSimulateWaterTap = {})
            WidgetLivePreviewCompact(snapshot = sample, onSimulateWaterTap = {})
        }
    }
}

@Preview
@Composable
fun WidgetLivePreviewLightPreview() {
    val sample = WidgetTelemetrySnapshot.sample(languageCode = "tr", isDarkTheme = false)
    HealthTrackTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFE2EBF7))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WidgetLivePreviewMedium(snapshot = sample, onSimulateWaterTap = {})
            WidgetLivePreviewCompact(snapshot = sample, onSimulateWaterTap = {})
        }
    }
}

@Preview
@Composable
fun WidgetPromoDialogDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WidgetPromoDialog(
            snapshot = WidgetTelemetrySnapshot.sample(languageCode = "tr", isDarkTheme = true),
            supportsOneTapPinning = true,
            isIosPlatform = false,
            onAddWidgetClick = {},
            onDismissForToday = {},
            onDisableDailyReminder = {}
        )
    }
}

@Preview
@Composable
fun WidgetPromoDialogLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WidgetPromoDialog(
            snapshot = WidgetTelemetrySnapshot.sample(languageCode = "en", isDarkTheme = false),
            supportsOneTapPinning = false,
            isIosPlatform = true,
            onAddWidgetClick = {},
            onDismissForToday = {},
            onDisableDailyReminder = {}
        )
    }
}

@Preview
@Composable
fun SportIconsDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Row(
            modifier = Modifier
                .background(Color(0xFF0B0F19))
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SportIcons.SELECTABLE_SPORTS.forEach { sport ->
                val accent = sport.accentColor()
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(accent.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = sport.iconVector(),
                        contentDescription = sport.titleTr,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun SportIconsLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        Row(
            modifier = Modifier
                .background(Color(0xFFF8FAFC))
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SportIcons.SELECTABLE_SPORTS.forEach { sport ->
                val accent = sport.accentColor()
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(accent.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = sport.iconVector(),
                        contentDescription = sport.titleTr,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun SportProgressPopupDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0B0F19))
        ) {
            ConfettiCelebrationOverlay(
                event = CelebrationEvent(
                    id = "preview_tennis_progress",
                    type = CelebrationType.SPORT_PROGRESS,
                    titleTr = "Tenis Ustası • Sv. 2 İlerlemesi",
                    titleEn = "Tennis Ace • Lv. 2 Progress",
                    subtitleTr = "Seviye 2 (Gümüş Madalya) için 1/3 tamamlandı • 2 antrenman kaldı!",
                    subtitleEn = "1/3 completed toward Lv. 2 (Silver Medal) • 2 left!",
                    xpBonus = 30,
                    badgeId = BadgeId.SPORT_TENNIS,
                    badgeStageLevel = 1,
                    nextStageLevel = 2,
                    progressCurrent = 1,
                    progressTarget = 3,
                    previousProgressFraction = 0f,
                    targetProgressFraction = 1f / 3f,
                    showConfetti = false
                ),
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun SportMedalUnlockedLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
        ) {
            ConfettiCelebrationOverlay(
                event = CelebrationEvent(
                    id = "preview_tennis_lv2",
                    type = CelebrationType.BADGE_UNLOCKED,
                    titleTr = "Yeni Madalya Kazandın! • Sv. 2",
                    titleEn = "Medal Upgraded! • Lv. 2",
                    subtitleTr = "Tenis Ustası Sv. 2 (Gümüş Madalya) açıldı! 3/3 tamamlandı.",
                    subtitleEn = "Tennis Ace Lv. 2 (Silver Medal) unlocked! 3/3 completed.",
                    xpBonus = 150,
                    badgeId = BadgeId.SPORT_TENNIS,
                    badgeStageLevel = 2,
                    nextStageLevel = 2,
                    progressCurrent = 3,
                    progressTarget = 3,
                    previousProgressFraction = 2f / 3f,
                    targetProgressFraction = 1f,
                    showConfetti = true
                ),
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun HealthToastDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0B0F19))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HealthToastPill(
                message = "Değişiklikler kaydedildi.",
                type = ToastType.SUCCESS,
                onDismiss = {}
            )
            HealthToastPill(
                message = "Planora uygulaması cihazınızda yüklü değil.",
                type = ToastType.ERROR,
                onDismiss = {}
            )
            HealthToastPill(
                message = "Spora teşvik sıklığı: Haftada 3 gün olarak ayarlandı.",
                type = ToastType.INFO,
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun HealthToastLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF8FAFC))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HealthToastPill(
                message = "Değişiklikler kaydedildi.",
                type = ToastType.SUCCESS,
                onDismiss = {}
            )
            HealthToastPill(
                message = "Planora uygulaması cihazınızda yüklü değil.",
                type = ToastType.ERROR,
                onDismiss = {}
            )
            HealthToastPill(
                message = "Spora teşvik sıklığı: Haftada 3 gün olarak ayarlandı.",
                type = ToastType.INFO,
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun WeeklySummaryPopupDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WeeklySummaryPopupDialog(
            summary = WeeklySummarySnapshot.sample(),
            onOpenAnalyticsClick = {},
            onDismiss = {},
            onDisableWeeklySummary = {}
        )
    }
}

@Preview
@Composable
fun WeeklySummaryPopupLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WeeklySummaryPopupDialog(
            summary = WeeklySummarySnapshot.sample(),
            onOpenAnalyticsClick = {},
            onDismiss = {},
            onDisableWeeklySummary = {}
        )
    }
}

@Preview
@Composable
fun DailyRecapPopupOverAndInactiveDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        DailyRecapPopupDialog(
            recap = DailyRecapSnapshot.sampleOverAndInactive(),
            onOpenWorkoutClick = {},
            onDismiss = {},
            onDisableDailyRecap = {}
        )
    }
}

@Preview
@Composable
fun DailyRecapPopupOverAndInactiveLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        DailyRecapPopupDialog(
            recap = DailyRecapSnapshot.sampleOverAndInactive(),
            onOpenWorkoutClick = {},
            onDismiss = {},
            onDisableDailyRecap = {}
        )
    }
}

@Preview
@Composable
fun DailyRecapPopupHealthyAndActiveDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        DailyRecapPopupDialog(
            recap = DailyRecapSnapshot.sampleHealthyAndActive(),
            onOpenWorkoutClick = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
fun DailyRecapPopupHealthyAndActiveLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        DailyRecapPopupDialog(
            recap = DailyRecapSnapshot.sampleHealthyAndActive(),
            onOpenWorkoutClick = {},
            onDismiss = {}
        )
    }
}

private val sampleRecapChallenges = listOf(
    ChallengeDto(
        id = "recap_w_1",
        creatorId = 1,
        title = "Haftada 3 Gün Spor (20 dk)",
        type = "WORKOUT_DAYS",
        targetDaysPerWeek = 3,
        durationWeeks = 4,
        status = "ACTIVE",
        participants = listOf(
            ChallengeParticipantDto(userId = 1, name = "Demo", roundPoints = 1, currentRoundQualifiedDays = 2, isCurrentUser = true),
            ChallengeParticipantDto(userId = 2, name = "Yusuf Teker", roundPoints = 2, currentRoundQualifiedDays = 3, isCurrentUser = false)
        )
    ),
    ChallengeDto(
        id = "recap_c_2",
        creatorId = 3,
        title = "Haftada 5 Gün Kalori",
        type = "CALORIE_LIMIT",
        targetDaysPerWeek = 5,
        durationWeeks = 4,
        status = "ACTIVE",
        isGroup = true,
        participants = listOf(
            ChallengeParticipantDto(userId = 1, name = "Demo", roundPoints = 2, currentRoundQualifiedDays = 4, isCurrentUser = true)
        )
    )
)

@Preview
@Composable
fun DailyRecapPopupWithChallengesDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        DailyRecapPopupDialog(
            recap = DailyRecapSnapshot.sampleHealthyAndActive(),
            activeChallenges = sampleRecapChallenges,
            onOpenChallengeClick = {},
            onOpenWorkoutClick = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
fun DailyRecapPopupWithChallengesLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        DailyRecapPopupDialog(
            recap = DailyRecapSnapshot.sampleHealthyAndActive(),
            activeChallenges = sampleRecapChallenges,
            onOpenChallengeClick = {},
            onOpenWorkoutClick = {},
            onDismiss = {}
        )
    }
}

private val sampleFriendUser = FriendUserDto(
    id = 42,
    name = "Ege Kaya",
    username = "egekaya",
    isFollowedByMe = true
)

private val sampleFriendHealthProfile = FriendHealthProfileDto(
    userId = 42,
    isFriend = true,
    weightSummary = FriendWeightSummaryDto(
        latestWeightKg = 76.4,
        latestWeightDate = "2026-11-28",
        targetWeightKg = 74.0,
        changeLast30DaysKg = -1.6,
        recentWeights = listOf(
            FriendWeightPointDto("2026-11-05", 78.0),
            FriendWeightPointDto("2026-11-11", 77.5),
            FriendWeightPointDto("2026-11-17", 77.1),
            FriendWeightPointDto("2026-11-23", 76.8),
            FriendWeightPointDto("2026-11-28", 76.4)
        )
    ),
    weeklyWorkoutCount = 4,
    weeklyCaloriesBurned = 1840,
    weeklyDurationMinutes = 205,
    streakDays = 6,
    recentActivities = listOf(
        FriendWorkoutActivityDto(
            id = "a1",
            date = "2026-11-28",
            rawText = "Sabah sahilde 40 dk tempolu koşu yaptım",
            sportType = SportType.RUNNING.name,
            caloriesBurned = 460,
            durationMinutes = 40
        ),
        FriendWorkoutActivityDto(
            id = "a2",
            date = "2026-11-26",
            rawText = "Salonda 55 dk üst vücut ağırlık antrenmanı",
            sportType = SportType.FITNESS.name,
            caloriesBurned = 390,
            durationMinutes = 55
        ),
        FriendWorkoutActivityDto(
            id = "a3",
            date = "2026-11-24",
            rawText = "Akşam 60 dk tekli tenis maçı",
            sportType = SportType.TENNIS.name,
            caloriesBurned = 520,
            durationMinutes = 60
        )
    )
)

@Preview
@Composable
fun PlanoraFriendProfileSheetDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            PlanoraFriendProfileSheetContent(
                user = sampleFriendUser,
                isWorkoutTrackingEnabled = true,
                healthProfile = sampleFriendHealthProfile,
                onToggleWorkoutTracking = {},
                onUnfollow = {},
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun PlanoraFriendProfileSheetLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            PlanoraFriendProfileSheetContent(
                user = sampleFriendUser,
                isWorkoutTrackingEnabled = false,
                healthProfile = sampleFriendHealthProfile,
                onToggleWorkoutTracking = {},
                onUnfollow = {},
                onDismiss = {}
            )
        }
    }
}

private val previewHuaweiControls = HuaweiCloudControls(
    isConnected = false,
    needsReauth = false,
    isBusy = false,
    lastSyncSummary = null,
    onConnect = {},
    onSyncNow = {},
    onRequestDisconnect = {}
)

@Preview
@Composable
fun BrandSyncHelperNeutralDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            BrandSyncHelperSection(
                platformName = "Health Connect",
                isDeviceSyncing = false,
                huaweiControls = previewHuaweiControls,
                onOpenHealthSettings = {},
                onSyncDeviceBridge = {},
                onOpenFullGuide = {}
            )
        }
    }
}

@Preview
@Composable
fun BrandSyncHelperAppleExpandedLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            BrandSyncHelperSection(
                platformName = "Apple Sağlık",
                isDeviceSyncing = false,
                huaweiControls = previewHuaweiControls,
                onOpenHealthSettings = {},
                onSyncDeviceBridge = {},
                onOpenFullGuide = {},
                initialSelectedBrand = DeviceSyncBrand.APPLE
            )
        }
    }
}

@Preview
@Composable
fun BrandSyncHelperHuaweiExpandedDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            BrandSyncHelperSection(
                platformName = "Health Connect",
                isDeviceSyncing = false,
                huaweiControls = previewHuaweiControls.copy(isConnected = true),
                onOpenHealthSettings = {},
                onSyncDeviceBridge = {},
                onOpenFullGuide = {},
                initialSelectedBrand = DeviceSyncBrand.HUAWEI
            )
        }
    }
}

@Preview
@Composable
fun DeviceConnectionWizardStep1DarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        DeviceConnectionGuideDialog(
            platformName = "Health Connect",
            onOpenHealthSettings = {},
            onSyncNow = {},
            onDismiss = {},
            huaweiControls = previewHuaweiControls
        )
    }
}

@Preview
@Composable
fun DeviceConnectionWizardStep2HuaweiLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        DeviceConnectionGuideDialog(
            platformName = "Health Connect",
            onOpenHealthSettings = {},
            onSyncNow = {},
            onDismiss = {},
            initialBrand = DeviceSyncBrand.HUAWEI,
            huaweiControls = previewHuaweiControls.copy(
                isConnected = true,
                lastSyncSummary = "Huawei Sağlık verileri zaten güncel."
            )
        )
    }
}

@Preview
@Composable
fun DeviceConnectHintCardWatchDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            DeviceConnectHintCard(
                icon = Icons.Rounded.Watch,
                accentColor = MaterialTheme.colorScheme.primary,
                title = "Akıllı Saatini Bağla",
                description = "Huawei, Apple, Samsung veya Xiaomi saatini bağlayarak adım ve antrenmanlarını otomatik aktarabilirsin.",
                actionLabel = "Saat Bağla",
                onActionClick = {},
                onDismissForever = {}
            )
        }
    }
}

@Preview
@Composable
fun DeviceConnectHintCardScaleLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            DeviceConnectHintCard(
                icon = Icons.Rounded.Bluetooth,
                accentColor = MaterialTheme.colorScheme.primary,
                title = "Otomatik Tartıl & Eşitle",
                description = "Bluetooth izni vererek Xiaomi tartında tartılırken kilonu otomatik çekebilirsin.",
                actionLabel = "Bluetooth ile Tartıl",
                onActionClick = {},
                onDismissForever = {}
            )
        }
    }
}

private val sampleBioSleep = BioTelemetryScoreEngine.calculateSleepScore(
    DeviceSleepRecord(
        date = "2026-12-04",
        totalSleepMinutes = 462,
        deepMinutes = 86,
        remMinutes = 104,
        coreMinutes = 272,
        awakeMinutes = 18,
        restingHeartRateBpm = 56,
        hrvMs = 64.0,
        sourceName = "Apple Watch"
    )
)

private val sampleBioNutrition = BioTelemetryScoreEngine.calculateNutritionScore(
    consumedCalories = 1860,
    targetCalories = 2100,
    proteinG = 136.0,
    proteinTargetG = 140.0,
    carbsG = 195.0,
    carbsTargetG = 220.0,
    fatG = 58.0,
    fatTargetG = 65.0,
    fiberG = 24.0,
    fiberTargetG = 30.0,
    waterMl = 2100,
    waterTargetMl = 2500
)

private val sampleBioEnergy = BioTelemetryScoreEngine.calculateEnergyBank(
    sleepScore = sampleBioSleep,
    burnedCalories = 320,
    workoutDurationMinutes = 35,
    yesterdayBurnedCalories = 280,
    nutritionScore = sampleBioNutrition,
    waterMl = 2100,
    waterTargetMl = 2500,
    currentHour = 16,
    isToday = true
)

@Preview
@Composable
fun DailyBioTelemetryStripDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            DailyBioTelemetryStrip(
                nutritionScore = sampleBioNutrition,
                energyBank = sampleBioEnergy,
                sleepScore = sampleBioSleep,
                onNutritionScoreClick = {},
                onEnergyBankClick = {},
                onSleepOrStrainClick = {}
            )
        }
    }
}

@Preview
@Composable
fun DailyBioTelemetryStripLightStrainPreview() {
    HealthTrackTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            DailyBioTelemetryStrip(
                nutritionScore = sampleBioNutrition,
                energyBank = sampleBioEnergy.copy(
                    currentBattery = 22,
                    isSleepBacked = false,
                    strainScore = 76
                ),
                sleepScore = null,
                onNutritionScoreClick = {},
                onEnergyBankClick = {},
                onSleepOrStrainClick = {}
            )
        }
    }
}

@Preview
@Composable
fun StrainDetailSheetDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        StrainDetailSheet(
            strainScore = 68,
            burnedCalories = 390,
            workoutDurationMinutes = 42,
            onDismiss = {}
        )
    }
}

@Preview
@Composable
fun NutritionScoreDetailSheetDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        NutritionScoreDetailSheet(breakdown = sampleBioNutrition, onDismiss = {})
    }
}

@Preview
@Composable
fun EnergyBankDetailSheetDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        EnergyBankDetailSheet(snapshot = sampleBioEnergy, onDismiss = {})
    }
}

@Preview
@Composable
fun SleepScoreDetailSheetDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        SleepScoreDetailSheet(sleepScore = sampleBioSleep, onDismiss = {})
    }
}

@Preview
@Composable
fun HealthBrandLoadingAnimationDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            HealthBrandLoadingAnimation(
                size = 112.dp,
                message = "Besin değerleri analiz ediliyor...",
                staticProgress = 0.82f
            )
        }
    }
}

@Preview
@Composable
fun HealthBrandLoadingAnimationLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            HealthBrandLoadingAnimation(
                size = 112.dp,
                message = "Antrenman planı hazırlanıyor...",
                staticProgress = 0.82f
            )
        }
    }
}
