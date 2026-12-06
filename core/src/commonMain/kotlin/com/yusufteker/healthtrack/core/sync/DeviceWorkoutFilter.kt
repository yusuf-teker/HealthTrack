package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.model.DeviceExerciseCategory
import com.yusufteker.healthtrack.core.model.DeviceHardwareType
import com.yusufteker.healthtrack.core.model.DeviceRecordingMethod
import com.yusufteker.healthtrack.core.model.DeviceWorkoutRecord

/**
 * Filters out passively / auto-detected sessions (such as Google Fit auto-detected phone walks)
 * from being imported as explicit workouts, while preserving all watch-initiated or manually
 * started workouts (running, walking, elliptical, cycling, etc.) and daily step telemetry.
 */
object DeviceWorkoutFilter {

    fun isWearableHardware(deviceType: DeviceHardwareType): Boolean =
        deviceType == DeviceHardwareType.WATCH ||
            deviceType == DeviceHardwareType.FITNESS_BAND ||
            deviceType == DeviceHardwareType.RING ||
            deviceType == DeviceHardwareType.CHEST_STRAP

    fun isGoogleFitSource(sourcePackage: String, sourceName: String = ""): Boolean {
        val pkg = sourcePackage.lowercase()
        val name = sourceName.lowercase()
        return pkg.contains("google.android.apps.fitness") ||
            pkg == "com.google.fit" ||
            pkg.contains("google.ios.fit") ||
            (sourcePackage.isBlank() && name.contains("google fit"))
    }

    fun shouldImportAsExplicitWorkout(record: DeviceWorkoutRecord): Boolean =
        shouldImportAsExplicitWorkout(
            category = record.category,
            sourcePackage = record.sourcePackage,
            sourceName = record.sourceName,
            recordingMethod = record.recordingMethod,
            deviceType = record.deviceType
        )

    fun shouldImportAsExplicitWorkout(
        category: DeviceExerciseCategory,
        sourcePackage: String,
        sourceName: String = "",
        recordingMethod: DeviceRecordingMethod = DeviceRecordingMethod.UNKNOWN,
        deviceType: DeviceHardwareType = DeviceHardwareType.UNKNOWN
    ): Boolean {
        // Daily steps telemetry is stored separately under _steps and never shown as a sport item.
        if (category == DeviceExerciseCategory.DAILY_STEPS) return true

        // Block all automatically detected sessions (Google Fit auto-walk, Samsung Health auto-detect, etc.).
        if (recordingMethod == DeviceRecordingMethod.AUTOMATICALLY_RECORDED) return false

        if (isGoogleFitSource(sourcePackage, sourceName)) {
            if (isWearableHardware(deviceType)) return true
            if (recordingMethod == DeviceRecordingMethod.ACTIVELY_RECORDED ||
                recordingMethod == DeviceRecordingMethod.MANUAL_ENTRY
            ) {
                return true
            }
            // Google Fit with UNKNOWN recordingMethod and non-wearable hardware:
            if (deviceType == DeviceHardwareType.PHONE) return false
            if (category == DeviceExerciseCategory.WALKING || category == DeviceExerciseCategory.OTHER) {
                return false
            }
            // Preserve bridged explicit non-walking sports (e.g., Running, Elliptical, Cycling from Zepp Life -> Fit).
            return true
        }

        // Non-Google Fit sources:
        if (recordingMethod == DeviceRecordingMethod.ACTIVELY_RECORDED ||
            recordingMethod == DeviceRecordingMethod.MANUAL_ENTRY
        ) {
            return true
        }

        if (recordingMethod == DeviceRecordingMethod.UNKNOWN &&
            deviceType == DeviceHardwareType.PHONE &&
            category == DeviceExerciseCategory.WALKING
        ) {
            val pkg = sourcePackage.lowercase()
            if (pkg.contains("shealth") || pkg.contains("samsung") || pkg.contains("fitbit")) {
                return false
            }
        }

        return true
    }
}
