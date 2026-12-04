package com.yusufteker.healthtrack.core.utils

actual object BackgroundHealthSyncController {
    actual fun syncSchedule(enabled: Boolean) {
        // WebAssembly targets have no OS background health hub.
    }
}
