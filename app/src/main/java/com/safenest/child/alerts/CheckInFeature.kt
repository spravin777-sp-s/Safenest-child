package com.safenest.child.alerts

import android.content.Context
import android.location.Geocoder
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.supabase.SupabaseRepository
import com.safenest.child.monitoring.location.LocationMonitor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CheckInFeature @Inject constructor(
    @ApplicationContext private val context: Context,
    private val locationMonitor: LocationMonitor,
    private val supabaseRepo: SupabaseRepository,
    private val dataStore: DataStoreManager
) {
    suspend fun sendCheckIn(message: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Initiating child check-in: $message")
            val childId = dataStore.getChildIdSync() ?: throw Exception("Child ID not set")

            // 1. Get last known location
            val location = locationMonitor.currentLocation.value
            val lat = location?.latitude ?: 0.0
            val lng = location?.longitude ?: 0.0

            // 2. Perform geocoding
            val address = if (location != null) {
                reverseGeocode(lat, lng)
            } else ""

            // 3. Prepare details payload
            val detail = mapOf(
                "message" to message,
                "latitude" to lat,
                "longitude" to lng,
                "address" to address
            )

            // 4. Record device event
            supabaseRepo.//saveDeviceEvent("check_in", detail)

            // 5. Create parents alert notification
            supabaseRepo.createAlert(
                type = "check_in",
                severity = "info",
                title = "Safe Check-In",
                description = "Child checked in: $message",
                sourceApp = "system",
                sourceData = detail
            )

            Log.d(TAG, "Check-in sent successfully.")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Check-in failed", e)
            FirebaseCrashlytics.getInstance().recordException(e)
            Result.failure(e)
        }
    }

    private fun reverseGeocode(lat: Double, lng: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            addresses?.firstOrNull()?.getAddressLine(0) ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    companion object {
        private const val TAG = "CheckInFeature"
    }
}
