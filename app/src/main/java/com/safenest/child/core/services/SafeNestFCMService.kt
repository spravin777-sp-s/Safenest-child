package com.safenest.child.core.services

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.safenest.child.core.commands.CommandExecutor
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@AndroidEntryPoint
class SafeNestFCMService : FirebaseMessagingService() {

    @Inject lateinit var commandExecutor: CommandExecutor
    @Inject lateinit var supabaseRepo: SupabaseRepository
    @Inject lateinit var dataStore: DataStoreManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token refreshed: $token")

        serviceScope.launch {
            try {
//                 supabaseRepo.updateChildProfile(mapOf("fcmToken" to token))
            } catch (e: Exception) {
                Log.e(TAG, "Failed to update FCM token", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        Log.d(TAG, "FCM message received: ${message.data}")

        val alertType = message.data["alertType"]
        if (alertType == "chat_message") {
            val text = message.data["text"] ?: "New message from parent"
            showChatNotification(text)
            return
        }

        val commandType = message.data["commandType"] ?: return
        val commandId = message.data["commandId"] ?: return
        val paramsJson = message.data["params"] ?: "{}"

        val params = try {
            val json = JSONObject(paramsJson)
            json.keys().asSequence().associateWith { json.get(it) }
        } catch (e: Exception) {
            emptyMap<String, Any>()
        }

        serviceScope.launch {
            try {
                supabaseRepo.updateCommandStatus(commandId, "received")
                commandExecutor.execute(commandId, commandType, params)
            } catch (e: Exception) {
                Log.e(TAG, "Command execution failed", e)
                FirebaseCrashlytics.getInstance().recordException(e)
                supabaseRepo.updateCommandStatus(
                    commandId, "failed",
//                     mapOf("error" to (e.message ?: "Unknown error"))
                )
            }
        }
    }

    private fun showChatNotification(text: String) {
        val notificationManager = getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val channelId = "chat_notifications"
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(channelId, "Chat Messages", android.app.NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val intent = android.content.Intent(this, com.safenest.child.presentation.ui.ChildChatActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = android.app.PendingIntent.getActivity(this, 0, intent, android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE)

        val notification = androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setContentTitle("New Message")
            .setContentText(text)
            .setSmallIcon(com.safenest.child.R.mipmap.ic_launcher)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notification)
    }

    companion object {
        private const val TAG = "SafeNestFCM"
    }
}
