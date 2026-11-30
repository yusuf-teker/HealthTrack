package com.yusufteker.healthtrack

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ChallengeModelsTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun `round trip serialization of ChallengesOverviewResponseDto and ChallengeDetailDto`() {
        val duel = ChallengeDto(
            id = "ch-1",
            creatorId = 1,
            title = "Haftada 3 Gün Spor",
            type = "WORKOUT_DAYS",
            targetDaysPerWeek = 3,
            minWorkoutMinutes = 20,
            durationWeeks = 4,
            startDate = "2026-11-23",
            endDate = "2026-12-20",
            status = "ACTIVE",
            currentRoundNumber = 2,
            daysRemainingInRound = 4,
            isGroup = false,
            myInviteStatus = "ACCEPTED",
            participants = listOf(
                ChallengeParticipantDto(
                    userId = 1,
                    name = "Yusuf",
                    username = "yusuf",
                    role = "CREATOR",
                    inviteStatus = "ACCEPTED",
                    roundPoints = 1,
                    currentRoundQualifiedDays = 2,
                    isCurrentUser = true
                ),
                ChallengeParticipantDto(
                    userId = 2,
                    name = "Ahmet",
                    username = "ahmet",
                    role = "INVITEE",
                    inviteStatus = "ACCEPTED",
                    roundPoints = 0,
                    currentRoundQualifiedDays = 1,
                    isCurrentUser = false
                )
            )
        )
        val overview = ChallengesOverviewResponseDto(
            activeChallenges = listOf(duel),
            pendingInviteCount = 0
        )

        val encoded = json.encodeToString(overview)
        val decoded = json.decodeFromString<ChallengesOverviewResponseDto>(encoded)
        assertEquals(1, decoded.activeChallenges.size)
        assertEquals(ChallengeType.WORKOUT_DAYS, decoded.activeChallenges.first().typeEnum)
        assertEquals(ChallengeStatus.ACTIVE, decoded.activeChallenges.first().statusEnum)
        assertEquals("Yusuf", decoded.activeChallenges.first().myParticipant?.name)
        assertEquals("Ahmet", decoded.activeChallenges.first().opponentParticipant?.name)

        val detail = ChallengeDetailDto(
            challenge = duel,
            rounds = listOf(
                ChallengeRoundDto(
                    roundNumber = 1,
                    startDate = "2026-11-23",
                    endDate = "2026-11-29",
                    status = "COMPLETED",
                    starUserId = 1,
                    results = listOf(
                        ChallengeRoundParticipantResultDto(
                            userId = 1,
                            name = "Yusuf",
                            qualifiedDays = 4,
                            targetDays = 3,
                            metricValue = 120,
                            earnedPoint = 1,
                            isWeekStar = true
                        )
                    )
                )
            )
        )
        val detailDecoded = json.decodeFromString<ChallengeDetailDto>(json.encodeToString(detail))
        assertEquals(1, detailDecoded.rounds.size)
        assertTrue(detailDecoded.rounds.first().results.first().isWeekStar)
    }

    @Test
    fun `localized rule summary and duration label format properly`() {
        val workoutChallenge = ChallengeDto(
            id = "w-1",
            creatorId = 1,
            title = "Spor",
            type = "WORKOUT_DAYS",
            targetDaysPerWeek = 3,
            minWorkoutMinutes = 25,
            durationWeeks = 4,
            status = "ACTIVE"
        )
        assertEquals("Haftada 3 gün • Min 25 dk spor", workoutChallenge.localizedRuleSummary(AppLanguage.TR))
        assertEquals("3 days/wk • Min 25 min workout", workoutChallenge.localizedRuleSummary(AppLanguage.EN))
        assertEquals("1 Ay (4 Hafta)", workoutChallenge.localizedDurationLabel(AppLanguage.TR))

        val calorieChallenge = ChallengeDto(
            id = "c-1",
            creatorId = 1,
            title = "Kalori",
            type = "CALORIE_LIMIT",
            targetDaysPerWeek = 5,
            calorieTolerancePercent = 10,
            durationWeeks = 52,
            status = "ACTIVE",
            isGroup = true
        )
        assertEquals("Haftada 5 gün • Kalori +%10 esneme", calorieChallenge.localizedRuleSummary(AppLanguage.TR))
        assertEquals("5 days/wk • +10% calorie leeway", calorieChallenge.localizedRuleSummary(AppLanguage.EN))
        assertEquals("1 Yıl (52 Hafta)", calorieChallenge.localizedDurationLabel(AppLanguage.TR))
        assertFalse(workoutChallenge.isGroup)
    }

    @Test
    fun `localizedTitle translates auto generated default titles while preserving custom titles`() {
        val autoWorkout = ChallengeDto(
            id = "w-auto",
            creatorId = 1,
            title = "Haftada 3 Gün Spor (20dk)",
            type = "WORKOUT_DAYS",
            targetDaysPerWeek = 3,
            minWorkoutMinutes = 20,
            durationWeeks = 4,
            status = "ACTIVE"
        )
        assertEquals("Haftada 3 Gün Spor (20 dk)", autoWorkout.localizedTitle(AppLanguage.TR))
        assertEquals("3 Days/Wk Workout (20m)", autoWorkout.localizedTitle(AppLanguage.EN))

        val autoCalorie = ChallengeDto(
            id = "c-auto",
            creatorId = 1,
            title = "Haftada 5 Gün Kalori (%5)",
            type = "CALORIE_LIMIT",
            targetDaysPerWeek = 5,
            calorieTolerancePercent = 5,
            durationWeeks = 4,
            status = "ACTIVE"
        )
        assertEquals("Haftada 5 Gün Kalori (%5)", autoCalorie.localizedTitle(AppLanguage.TR))
        assertEquals("5 Days/Wk Calorie (+5%)", autoCalorie.localizedTitle(AppLanguage.EN))

        val customTitle = autoWorkout.copy(title = "Yaz Fitliği Düellosu")
        assertEquals("Yaz Fitliği Düellosu", customTitle.localizedTitle(AppLanguage.EN))
    }
}
