package com.yusufteker.healthtrack.core.preferences

import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.core.model.DeviceSleepRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Stores wearable / health platform connection state (Health Connect, Apple Health,
 * Huawei Health), sync metadata, and recent device sleep telemetry records.
 */
class DeviceSyncPreferences(
    private val settings: Settings = Settings(),
    private val currentUserIdProvider: () -> Int = { settings.getInt(KEY_USER_ID, 0) }
) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _hasConnectedDeviceFlow = MutableStateFlow(hasConnectedDevice())
    val hasConnectedDeviceFlow: StateFlow<Boolean> = _hasConnectedDeviceFlow.asStateFlow()

    private val _isHuaweiConnectedFlow = MutableStateFlow(isHuaweiConnected())
    val isHuaweiConnectedFlow: StateFlow<Boolean> = _isHuaweiConnectedFlow.asStateFlow()

    private val _sleepRecordsFlow = MutableStateFlow(getSleepRecords())
    val sleepRecordsFlow: StateFlow<List<DeviceSleepRecord>> = _sleepRecordsFlow.asStateFlow()

    // ── Auto Device Sync & Platform Connection State ─────────────────────

    fun isAutoDeviceSyncEnabled(): Boolean = settings.getBoolean(KEY_AUTO_DEVICE_SYNC_ENABLED, true)
    fun setAutoDeviceSyncEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_AUTO_DEVICE_SYNC_ENABLED, enabled)
    }

    fun hasConnectedDevice(): Boolean = settings.getBoolean(KEY_HAS_CONNECTED_DEVICE, false)
    fun setHasConnectedDevice(connected: Boolean) {
        settings.putBoolean(KEY_HAS_CONNECTED_DEVICE, connected)
        _hasConnectedDeviceFlow.value = connected
    }

    fun getLastDeviceSyncMs(): Long = settings.getLong(KEY_LAST_DEVICE_SYNC_MS, 0L)
    fun setLastDeviceSyncMs(ms: Long) {
        settings.putLong(KEY_LAST_DEVICE_SYNC_MS, ms)
    }

    fun getLastDeviceSyncSummary(): String? =
        settings.getStringOrNull(KEY_LAST_DEVICE_SYNC_SUMMARY)?.takeIf { it.isNotBlank() }

    fun setLastDeviceSyncSummary(summary: String?) {
        val clean = summary?.trim()?.takeIf { it.isNotBlank() }
        if (clean != null) {
            settings.putString(KEY_LAST_DEVICE_SYNC_SUMMARY, clean)
        } else {
            settings.remove(KEY_LAST_DEVICE_SYNC_SUMMARY)
        }
    }

    // ── Huawei Health Cloud Sync ─────────────────────────────────────────

    fun isHuaweiConnected(): Boolean = settings.getBoolean(KEY_HUAWEI_CONNECTED, false)
    fun setHuaweiConnected(connected: Boolean) {
        settings.putBoolean(KEY_HUAWEI_CONNECTED, connected)
        _isHuaweiConnectedFlow.value = connected
    }

    fun getLastHuaweiSyncMs(): Long = settings.getLong(KEY_HUAWEI_LAST_SYNC_MS, 0L)
    fun setLastHuaweiSyncMs(ms: Long) {
        settings.putLong(KEY_HUAWEI_LAST_SYNC_MS, ms)
    }

    // ── Sleep Telemetry Cache (Last 14 Days) ─────────────────────────────

    fun getSleepRecords(userId: Int = currentUserIdProvider()): List<DeviceSleepRecord> {
        if (userId == 0) return emptyList()
        val raw = settings.getStringOrNull("${KEY_SLEEP_RECORDS_PREFIX}_$userId") ?: return emptyList()
        return runCatching {
            json.decodeFromString<List<DeviceSleepRecord>>(raw)
        }.getOrDefault(emptyList())
    }

    fun getSleepRecordForDate(
        dateIso: String,
        userId: Int = currentUserIdProvider()
    ): DeviceSleepRecord? {
        if (userId == 0 || dateIso.isBlank()) return null
        return getSleepRecords(userId).firstOrNull { it.date == dateIso }
    }

    fun upsertSleepRecords(
        records: List<DeviceSleepRecord>,
        userId: Int = currentUserIdProvider()
    ) {
        if (userId == 0 || records.isEmpty()) return
        val existingByDate = getSleepRecords(userId).associateBy { it.date }.toMutableMap()
        records.filter { it.date.isNotBlank() && it.totalSleepMinutes > 0 }.forEach { incoming ->
            val prev = existingByDate[incoming.date]
            val merged = if (prev == null) {
                incoming
            } else {
                val preferIncomingDuration = incoming.totalSleepMinutes >= prev.totalSleepMinutes
                val base = if (preferIncomingDuration) incoming else prev
                base.copy(
                    restingHeartRateBpm = incoming.restingHeartRateBpm ?: prev.restingHeartRateBpm,
                    hrvMs = incoming.hrvMs ?: prev.hrvMs,
                    deepMinutes = maxOf(incoming.deepMinutes, prev.deepMinutes),
                    remMinutes = maxOf(incoming.remMinutes, prev.remMinutes),
                    coreMinutes = maxOf(incoming.coreMinutes, prev.coreMinutes),
                    awakeMinutes = maxOf(incoming.awakeMinutes, prev.awakeMinutes),
                    inBedMinutes = maxOf(incoming.inBedMinutes, prev.inBedMinutes)
                )
            }
            existingByDate[incoming.date] = merged
        }
        val sorted = existingByDate.values
            .sortedByDescending { it.date }
            .take(MAX_CACHED_SLEEP_DAYS)
        settings.putString("${KEY_SLEEP_RECORDS_PREFIX}_$userId", json.encodeToString(sorted))
        if (userId == currentUserIdProvider()) {
            _sleepRecordsFlow.value = sorted
        }
    }

    // ── Session Lifecycle Helpers ────────────────────────────────────────

    fun reloadForUser(userId: Int) {
        _sleepRecordsFlow.value = getSleepRecords(userId)
    }

    fun clearUserScopedData() {
        settings.remove(KEY_HAS_CONNECTED_DEVICE)
        settings.remove(KEY_LAST_DEVICE_SYNC_MS)
        settings.remove(KEY_LAST_DEVICE_SYNC_SUMMARY)
        settings.remove(KEY_HUAWEI_CONNECTED)
        settings.remove(KEY_HUAWEI_LAST_SYNC_MS)
        _hasConnectedDeviceFlow.value = false
        _isHuaweiConnectedFlow.value = false
    }

    fun resetInMemoryState() {
        _sleepRecordsFlow.value = emptyList()
    }

    companion object {
        private const val KEY_USER_ID = "ht_user_id"
        private const val MAX_CACHED_SLEEP_DAYS = 14

        private const val KEY_AUTO_DEVICE_SYNC_ENABLED = "ht_auto_device_sync_enabled"
        const val KEY_HAS_CONNECTED_DEVICE = "ht_has_connected_device"
        private const val KEY_LAST_DEVICE_SYNC_MS = "ht_last_device_sync_ms"
        private const val KEY_LAST_DEVICE_SYNC_SUMMARY = "ht_last_device_sync_summary"
        private const val KEY_HUAWEI_CONNECTED = "ht_huawei_connected"
        private const val KEY_HUAWEI_LAST_SYNC_MS = "ht_huawei_last_sync_ms"
        private const val KEY_SLEEP_RECORDS_PREFIX = "ht_device_sleep_records"
    }
}
