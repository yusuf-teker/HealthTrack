package com.yusufteker.healthtrack

import android.content.Context
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.firebase.messaging.FirebaseMessaging
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope

/**
 * Runtime GMS push token initializer for the Google Play (`gms`) flavor.
 */
object MobileServicesHelper {

    fun isGmsAvailable(context: Context): Boolean = runCatching {
        GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
    }.getOrDefault(false)

    fun isHmsAvailable(context: Context): Boolean = false

    fun hasAgConnectConfig(context: Context): Boolean = false

    fun initializeAgConnectIfPresent(context: Context) {
        // No-op in GMS flavor
    }

    fun refreshPushToken(context: Context, scope: CoroutineScope) {
        val appContext = context.applicationContext
        if (isGmsAvailable(appContext)) {
            runCatching {
                FirebaseMessaging.getInstance().token
                    .addOnSuccessListener { token ->
                        if (!token.isNullOrBlank()) {
                            HealthTrackFirebaseMessagingService.saveFcmToken(appContext, token)
                        }
                    }
                    .addOnFailureListener { err ->
                        Napier.w("FCM token fetch failed: ${err.message}", tag = "FCM")
                    }
            }
        }
    }
}
