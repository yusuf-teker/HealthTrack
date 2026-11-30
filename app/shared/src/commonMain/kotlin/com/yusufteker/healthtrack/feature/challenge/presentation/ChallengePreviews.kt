package com.yusufteker.healthtrack.feature.challenge.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yusufteker.healthtrack.core.model.*
import com.yusufteker.healthtrack.theme.HealthTrackTheme

private val sampleWorkoutDuel = ChallengeDto(
    id = "ch_duel_1",
    creatorId = 1,
    title = "Haftada 3 Gün Spor (20 dk)",
    type = "WORKOUT_DAYS",
    targetDaysPerWeek = 3,
    minWorkoutMinutes = 20,
    durationWeeks = 4,
    startDate = "2026-11-16",
    endDate = "2026-12-13",
    status = "ACTIVE",
    currentRoundNumber = 3,
    daysRemainingInRound = 4,
    isGroup = false,
    myInviteStatus = "ACCEPTED",
    participants = listOf(
        ChallengeParticipantDto(
            userId = 1,
            name = "Yusuf Teker",
            username = "yusuf",
            role = "CREATOR",
            inviteStatus = "ACCEPTED",
            roundPoints = 2,
            weekStars = 1,
            currentRoundQualifiedDays = 2,
            isCurrentUser = true,
            currentRoundDays = listOf(
                ChallengeDayProgressDto("2026-11-30", 1, isQualified = true, isFuture = false, 35, 20),
                ChallengeDayProgressDto("2026-12-01", 2, isQualified = false, isFuture = false, 0, 20),
                ChallengeDayProgressDto("2026-12-02", 3, isQualified = true, isFuture = false, 25, 20),
                ChallengeDayProgressDto("2026-12-03", 4, isQualified = false, isFuture = true, 0, 20),
                ChallengeDayProgressDto("2026-12-04", 5, isQualified = false, isFuture = true, 0, 20),
                ChallengeDayProgressDto("2026-12-05", 6, isQualified = false, isFuture = true, 0, 20),
                ChallengeDayProgressDto("2026-12-06", 7, isQualified = false, isFuture = true, 0, 20)
            )
        ),
        ChallengeParticipantDto(
            userId = 2,
            name = "Ahmet Yılmaz",
            username = "ahmet",
            role = "INVITEE",
            inviteStatus = "ACCEPTED",
            roundPoints = 1,
            weekStars = 1,
            currentRoundQualifiedDays = 1,
            isCurrentUser = false,
            currentRoundDays = listOf(
                ChallengeDayProgressDto("2026-11-30", 1, isQualified = true, isFuture = false, 22, 20),
                ChallengeDayProgressDto("2026-12-01", 2, isQualified = false, isFuture = false, 10, 20),
                ChallengeDayProgressDto("2026-12-02", 3, isQualified = false, isFuture = false, 0, 20),
                ChallengeDayProgressDto("2026-12-03", 4, isQualified = false, isFuture = true, 0, 20),
                ChallengeDayProgressDto("2026-12-04", 5, isQualified = false, isFuture = true, 0, 20),
                ChallengeDayProgressDto("2026-12-05", 6, isQualified = false, isFuture = true, 0, 20),
                ChallengeDayProgressDto("2026-12-06", 7, isQualified = false, isFuture = true, 0, 20)
            )
        )
    )
)

private val sampleGroupCalorie = ChallengeDto(
    id = "ch_grp_1",
    creatorId = 3,
    title = "Temiz Beslenme Ekibi",
    type = "CALORIE_LIMIT",
    targetDaysPerWeek = 5,
    calorieTolerancePercent = 5,
    durationWeeks = 4,
    status = "ACTIVE",
    currentRoundNumber = 2,
    daysRemainingInRound = 5,
    isGroup = true,
    myInviteStatus = "ACCEPTED",
    participants = listOf(
        ChallengeParticipantDto(userId = 1, name = "Yusuf Teker", roundPoints = 1, currentRoundQualifiedDays = 3, isCurrentUser = true, inviteStatus = "ACCEPTED"),
        ChallengeParticipantDto(userId = 3, name = "Elif Kaya", roundPoints = 1, currentRoundQualifiedDays = 4, isCurrentUser = false, inviteStatus = "ACCEPTED"),
        ChallengeParticipantDto(userId = 4, name = "Mert Demir", roundPoints = 0, currentRoundQualifiedDays = 2, isCurrentUser = false, inviteStatus = "ACCEPTED")
    )
)

private val sampleInvite = ChallengeDto(
    id = "ch_inv_1",
    creatorId = 2,
    title = "Sabah Koşusu Düellosu",
    type = "WORKOUT_DAYS",
    targetDaysPerWeek = 4,
    minWorkoutMinutes = 25,
    durationWeeks = 4,
    status = "PENDING",
    note = "Kaybeden pazar kahvesini ısmarlar ☕",
    myInviteStatus = "PENDING",
    participants = listOf(
        ChallengeParticipantDto(userId = 2, name = "Ahmet Yılmaz", role = "CREATOR", inviteStatus = "ACCEPTED"),
        ChallengeParticipantDto(userId = 1, name = "Yusuf Teker", role = "INVITEE", inviteStatus = "PENDING", isCurrentUser = true)
    )
)

private val populatedOverview = ChallengesOverviewResponseDto(
    pendingInvites = listOf(sampleInvite),
    activeChallenges = listOf(sampleWorkoutDuel, sampleGroupCalorie),
    completedChallenges = listOf(
        sampleWorkoutDuel.copy(
            id = "ch_done_1",
            title = "Ekim Spor Seri Yarışı",
            status = "COMPLETED",
            winnerUserId = 1
        )
    ),
    champions = listOf(
        ChallengeChampionDto(
            rank = 1,
            userId = 1,
            name = "Yusuf Teker",
            championshipsWon = 4,
            totalRoundPoints = 14,
            totalWeekStars = 7,
            totalChallengesCompleted = 6,
            isCurrentUser = true
        ),
        ChallengeChampionDto(
            rank = 2,
            userId = 2,
            name = "Ahmet Yılmaz",
            championshipsWon = 2,
            totalRoundPoints = 11,
            totalWeekStars = 4,
            totalChallengesCompleted = 5
        )
    ),
    headToHead = listOf(
        FriendChallengeH2HDto(
            friendUserId = 2,
            name = "Ahmet Yılmaz",
            totalChallengesTogether = 5,
            duelWins = 3,
            duelLosses = 1,
            duelTies = 1,
            myTotalRoundPoints = 11,
            friendTotalRoundPoints = 8
        )
    ),
    pendingInviteCount = 1
)

@Preview
@Composable
fun ChallengeScreenDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        ChallengeScreen(
            state = ChallengeState(
                userId = 1,
                selectedSection = ChallengeTabSection.ACTIVE,
                overview = populatedOverview
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun ChallengeScreenLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        ChallengeScreen(
            state = ChallengeState(
                userId = 1,
                selectedSection = ChallengeTabSection.ACTIVE,
                overview = populatedOverview
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun ChallengeScreenChampionsDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        ChallengeScreen(
            state = ChallengeState(
                userId = 1,
                selectedSection = ChallengeTabSection.CHAMPIONS,
                overview = populatedOverview
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun ChallengeScreenEmptyDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        ChallengeScreen(
            state = ChallengeState(
                userId = 1,
                selectedSection = ChallengeTabSection.ACTIVE,
                overview = ChallengesOverviewResponseDto()
            ),
            onIntent = {}
        )
    }
}
