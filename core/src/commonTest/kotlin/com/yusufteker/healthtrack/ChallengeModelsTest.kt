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
        assertFalse(autoWorkout.hasCustomTitle)
        assertTrue(customTitle.hasCustomTitle)
        assertEquals("Haftada 3 gün • Min 20 dk spor", autoWorkout.localizedPrimaryHeading(AppLanguage.TR))
        assertEquals(null, autoWorkout.localizedSecondaryRuleSubtitle(AppLanguage.TR))
        assertEquals("Yaz Fitliği Düellosu", customTitle.localizedPrimaryHeading(AppLanguage.TR))
        assertEquals("Haftada 3 gün • Min 20 dk spor", customTitle.localizedSecondaryRuleSubtitle(AppLanguage.TR))
    }

    @Test
    fun `formatNudgeCooldownRemaining formats hours, minutes, and seconds cleanly`() {
        val fiveHours42MinMs = ((5L * 60L) + 42L) * 60_000L
        assertEquals("5s 42dk", formatNudgeCooldownRemaining(fiveHours42MinMs, AppLanguage.TR))
        assertEquals("5h 42m", formatNudgeCooldownRemaining(fiveHours42MinMs, AppLanguage.EN))

        val exactSixHoursMs = 6L * 60L * 60_000L
        assertEquals("6s", formatNudgeCooldownRemaining(exactSixHoursMs, AppLanguage.TR))
        assertEquals("6h", formatNudgeCooldownRemaining(exactSixHoursMs, AppLanguage.EN))

        val fifteenMinsMs = 15L * 60_000L
        assertEquals("15dk", formatNudgeCooldownRemaining(fifteenMinsMs, AppLanguage.TR))
        assertEquals("15m", formatNudgeCooldownRemaining(fifteenMinsMs, AppLanguage.EN))

        val fortyFiveSecsMs = 45_000L
        assertEquals("45sn", formatNudgeCooldownRemaining(fortyFiveSecsMs, AppLanguage.TR))
        assertEquals("45s", formatNudgeCooldownRemaining(fortyFiveSecsMs, AppLanguage.EN))

        assertEquals("", formatNudgeCooldownRemaining(0L, AppLanguage.TR))
    }

    @Test
    fun `coop challenge helpers and backward-compatible json deserialization work`() {
        val legacyJson = """
            {
              "id": "legacy-1",
              "creatorId": 1,
              "title": "Haftada 3 Gün Spor (20dk)",
              "type": "WORKOUT_DAYS",
              "targetDaysPerWeek": 3,
              "status": "ACTIVE"
            }
        """.trimIndent()
        val legacyDto = json.decodeFromString<ChallengeDto>(legacyJson)
        assertFalse(legacyDto.isCoop)
        assertEquals(ChallengeMode.COMPETITIVE, legacyDto.modeEnum)

        val coopDto = ChallengeDto(
            id = "coop-1",
            creatorId = 1,
            title = "",
            type = "WORKOUT_DAYS",
            durationWeeks = 12,
            status = "ACTIVE",
            mode = "COOP",
            coopGoalType = "CALORIES_BURNED",
            coopTargetValue = 100_000,
            coopCurrentValue = 68_400,
            coopProgressPercent = 68,
            rewardEmoji = "✈️",
            rewardTitle = "Kapadokya Tatili",
            penaltyTitle = "En az katkı yapan yemekleri öder"
        )
        assertTrue(coopDto.isCoop)
        assertEquals(31_600, coopDto.coopRemainingValue)
        assertEquals("✈️ Kapadokya Tatili", coopDto.localizedRewardDisplay(AppLanguage.TR))
        assertEquals("Birlikte 100.000 kcal", coopDto.localizedTitle(AppLanguage.TR))
        assertEquals("Together 100.000 kcal", coopDto.localizedTitle(AppLanguage.EN))
        assertEquals("Ortak Hedef: 100.000 kcal • 3 Ay (12 Hafta)", coopDto.localizedCoopRuleSummary(AppLanguage.TR))
    }
}
