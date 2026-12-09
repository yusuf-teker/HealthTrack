package com.yusufteker.healthtrack

import com.yusufteker.healthtrack.core.model.EquipmentInventory
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.SharedProgramStatus
import com.yusufteker.healthtrack.core.model.SharedWorkoutProgramDto
import com.yusufteker.healthtrack.core.model.TrainingEnvironment
import com.yusufteker.healthtrack.core.model.WorkoutExperienceLevel
import com.yusufteker.healthtrack.core.model.WorkoutProgramDuration
import com.yusufteker.healthtrack.core.model.toShareRequest
import com.yusufteker.healthtrack.core.sync.WorkoutProgramGenerator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SharedWorkoutProgramModelsTest {

    @Test
    fun shareRoundTripStripsSenderLogsAndPreparesCleanRecipientProgram() {
        val generated = WorkoutProgramGenerator.generateSmartProgram(
            userId = 7,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 4,
            sessionMinutes = 45,
            inventory = EquipmentInventory(environment = TrainingEnvironment.GYM),
            programName = "Haftalık Güç Planım"
        )
        // Simulate sender already logged Day 0
        val senderProgram = generated.copy(
            weeks = generated.weeks.map { w ->
                w.copy(days = w.days.map { d ->
                    if (d.dayIndex == 0) d.copy(loggedDatesIso = setOf("2026-12-09")) else d
                })
            }
        )

        val request = senderProgram.toShareRequest(
            recipientUserIds = listOf(42, 42),
            note = "Bu hafta beraber yapalım!"
        )
        assertEquals(listOf(42), request.recipientUserIds)
        assertEquals("Haftalık Güç Planım", request.programName)
        assertEquals("Bu hafta beraber yapalım!", request.note)
        assertEquals(4, request.daysPerWeek)
        assertTrue(request.exerciseCount > 0)

        val incomingDto = SharedWorkoutProgramDto(
            id = "share_123",
            senderUserId = 7,
            senderName = "Yusuf",
            recipientUserId = 42,
            recipientName = "Ayşe",
            programName = request.programName,
            note = request.note,
            daysPerWeek = request.daysPerWeek,
            exerciseCount = request.exerciseCount,
            environment = request.environment,
            splitType = request.splitType,
            goal = request.goal,
            level = request.level,
            duration = request.duration,
            programJson = request.programJson,
            status = "PENDING",
            createdAt = 1_000L
        )
        assertEquals(SharedProgramStatus.PENDING, incomingDto.parsedStatus)
        assertEquals(TrainingEnvironment.GYM, incomingDto.parsedEnvironment)

        val recipientActive = incomingDto.prepareForRecipient(
            recipientUserId = 42,
            newProgramId = "prog_recipient_1",
            asSavedTemplate = false,
            nowMs = 2_000L
        )
        assertNotNull(recipientActive)
        assertEquals("prog_recipient_1", recipientActive.id)
        assertEquals(42, recipientActive.userId)
        assertEquals("Haftalık Güç Planım", recipientActive.name)
        assertFalse(recipientActive.isSavedTemplate)
        assertTrue(recipientActive.weeks.flatMap { it.days }.all { it.loggedDatesIso.isEmpty() })
        assertEquals(
            senderProgram.weeks.first().days.sumOf { it.exercises.size },
            recipientActive.weeks.first().days.sumOf { it.exercises.size }
        )

        val recipientSaved = incomingDto.prepareForRecipient(
            recipientUserId = 42,
            newProgramId = "prog_recipient_2",
            asSavedTemplate = true,
            nowMs = 3_000L
        )
        assertNotNull(recipientSaved)
        assertTrue(recipientSaved.isSavedTemplate)
    }
}
