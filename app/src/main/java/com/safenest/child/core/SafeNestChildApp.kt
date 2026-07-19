package com.safenest.child.core

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.safenest.child.BuildConfig
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SafeNestChildApp : Application() {

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Initializing SafeNest Child Agent...")

        try {
            FirebaseApp.initializeApp(this)
            FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true)

            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
            FirebaseDatabase.getInstance().setPersistenceCacheSizeBytes(5L * 1024 * 1024)

            FirebaseFirestore.getInstance().firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build()

            Log.d(TAG, "Firebase initialized successfully.")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Firebase: ${e.message}")
            FirebaseCrashlytics.getInstance().recordException(e)
        }

        try {
            val cloudinaryConfig = mutableMapOf<String, Any>(
                "cloud_name" to BuildConfig.CLOUDINARY_CLOUD_NAME,
                "api_key" to BuildConfig.CLOUDINARY_API_KEY,
                "api_secret" to BuildConfig.CLOUDINARY_API_SECRET
            )
            com.cloudinary.android.MediaManager.init(this, cloudinaryConfig as Map<String, Any>)
            Log.d(TAG, "Cloudinary initialized successfully.")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Cloudinary: ${e.message}")
            FirebaseCrashlytics.getInstance().recordException(e)
        }

        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)

        val monitoringChannel = NotificationChannel(
            CHANNEL_MONITORING,
            "SafeNest Monitoring",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows active monitoring status"
            setShowBadge(false)
        }

        val alertChannel = NotificationChannel(
            CHANNEL_ALERTS,
            "Parent Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts from your parent"
        }

        val sosChannel = NotificationChannel(
            CHANNEL_SOS,
            "SOS Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Emergency SOS notifications"
        }

        val parentMsgChannel = NotificationChannel(
            CHANNEL_PARENT_MSG,
            "Parent Message",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Messages from your parent"
        }

        manager.createNotificationChannels(
            listOf(monitoringChannel, alertChannel, sosChannel, parentMsgChannel)
        )
    }

    companion object {
        private const val TAG = "SafeNestChildApp"
        const val CHANNEL_MONITORING = "safenest_monitoring"
        const val CHANNEL_ALERTS = "parent_alerts"
        const val CHANNEL_SOS = "sos_alerts"
        const val CHANNEL_PARENT_MSG = "parent_msg"
    }
}
