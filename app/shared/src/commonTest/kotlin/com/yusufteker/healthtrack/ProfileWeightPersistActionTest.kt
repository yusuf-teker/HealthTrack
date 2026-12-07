package com.yusufteker.healthtrack

import com.yusufteker.healthtrack.core.model.WeightEntry
import com.yusufteker.healthtrack.feature.profile.presentation.ProfileWeightPersistAction
import com.yusufteker.healthtrack.feature.profile.presentation.resolveProfileWeightPersistAction
import kotlin.test.Test
import kotlin.test.assertEquals

class ProfileWeightPersistActionTest {

    @Test
    fun autoSaveWithoutWeightModificationAndNoTodayEntry_doesNotCreateWeightEntry() {
        val pastWeights = listOf(
            WeightEntry(
                id = "w_1",
                userId = 1,
                date = "2026-12-01",
                weightKg = 80.0,
                targetWeightKg = 75.0
            )
        )

        val action = resolveProfileWeightPersistAction(
            hasUserModifiedWeight = false,
            ensureInitialWeight = false,
            existingWeights = pastWeights,
            targetWeightKg = 75.0
        )

        assertEquals(ProfileWeightPersistAction.NONE, action)
    }

    @Test
    fun autoSaveWithEmptyWeightsAndEnsureInitialFalse_doesNotCreateWeightEntry() {
        val action = resolveProfileWeightPersistAction(
            hasUserModifiedWeight = false,
            ensureInitialWeight = false,
            existingWeights = emptyList(),
            targetWeightKg = 70.0
        )

        assertEquals(ProfileWeightPersistAction.NONE, action)
    }

    @Test
    fun autoSaveWhenTargetWeightChanged_updatesLatestTargetOnly() {
        val pastWeights = listOf(
            WeightEntry(
                id = "w_1",
                userId = 1,
                date = "2026-12-01",
                weightKg = 80.0,
                targetWeightKg = 75.0
            ),
            WeightEntry(
                id = "w_2",
                userId = 1,
                date = "2026-12-05",
                weightKg = 79.2,
                targetWeightKg = 75.0
            )
        )

        val action = resolveProfileWeightPersistAction(
            hasUserModifiedWeight = false,
            ensureInitialWeight = false,
            existingWeights = pastWeights,
            targetWeightKg = 73.5
        )

        assertEquals(ProfileWeightPersistAction.UPDATE_LATEST_TARGET_ONLY, action)
    }

    @Test
    fun explicitInitialSaveWithEmptyWeights_createsInitialTodayWeight() {
        val action = resolveProfileWeightPersistAction(
            hasUserModifiedWeight = false,
            ensureInitialWeight = true,
            existingWeights = emptyList(),
            targetWeightKg = 70.0
        )

        assertEquals(ProfileWeightPersistAction.UPSERT_TODAY_WEIGHT, action)
    }

    @Test
    fun userModifiedWeight_upsertsTodayWeight() {
        val pastWeights = listOf(
            WeightEntry(
                id = "w_1",
                userId = 1,
                date = "2026-12-01",
                weightKg = 80.0,
                targetWeightKg = 75.0
            )
        )

        val action = resolveProfileWeightPersistAction(
            hasUserModifiedWeight = true,
            ensureInitialWeight = false,
            existingWeights = pastWeights,
            targetWeightKg = 75.0
        )

        assertEquals(ProfileWeightPersistAction.UPSERT_TODAY_WEIGHT, action)
    }
}
