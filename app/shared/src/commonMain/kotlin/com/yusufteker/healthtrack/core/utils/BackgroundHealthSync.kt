package com.yusufteker.healthtrack.core.utils

/**
 * Coordinates OS-level background health telemetry synchronization so widgets stay fresh
 * even when HealthTrack is not actively open.
 */
expect object BackgroundHealthSyncController {
    fun syncSchedule(enabled: Boolean)
}
