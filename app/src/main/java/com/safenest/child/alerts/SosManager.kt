package com.safenest.child.alerts

import android.annotation.SuppressLint
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.safenest.child.constants.FirebaseConstants
import com.safenest.child.monitoring.location.LocationMonitor
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SosManager @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val locationMonitor: LocationMonitor
) {
    /**
     * Triggers an emergency SOS alert.
     * Grabs the last known location and immediately writes a high-priority document to Firestore.
     * This bypasses the local Room DB buffer and forces an immediate network call.
     * 
     * @param childId The ID of the currently active child.
     */
    @SuppressLint("MissingPermission")
    suspend fun triggerSOS(childId: String): Result<Unit> {
        return try {
            Log.e(TAG, "🚨 SOS INITIATED 🚨")
            
            // 1. Grab the most recent location from the StateFlow
            val currentLocation = locationMonitor.currentLocation.value
            
            if (currentLocation == null) {
                Log.w(TAG, "No location available for SOS payload, sending without location.")
            }
 
            // 2. Build the payload
            val sosPayload = hashMapOf(
                "timestamp" to System.currentTimeMillis(),
                "latitude" to (currentLocation?.latitude ?: 0.0),
                "longitude" to (currentLocation?.longitude ?: 0.0),
                "address" to "",
                "audioUrl" to "",
                "resolvedAt" to null
            )
 
            // 3. Write directly to Firestore
            // Note: In the production environment, a Cloud Function watches this collection.
            // When this document is created, the Cloud Function sends a max-priority FCM 
            // push notification to the Parent's phone to wake it up and sound an alarm.
            firestore.collection(FirebaseConstants.Collections.CHILDREN)
                .document(childId)
                .collection(FirebaseConstants.Collections.SOS)
                .add(sosPayload)
                .await()

            Log.e(TAG, "🚨 SOS PAYLOAD DELIVERED TO FIREBASE 🚨")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to deliver SOS", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "SosManager"
    }
}
