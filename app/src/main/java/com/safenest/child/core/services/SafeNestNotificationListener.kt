package com.safenest.child.core.services

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.MessageEntity
import com.safenest.child.core.enforcement.KeywordDetector
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SafeNestNotificationListener : NotificationListenerService() {

    @Inject lateinit var supabaseRepo: SupabaseRepository
    @Inject lateinit var db: SafeNestDatabase
    @Inject lateinit var dataStore: DataStoreManager
    @Inject lateinit var keywordDetector: KeywordDetector

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val recentNotifs = LinkedHashSet<String>()

    private val MESSAGING_APPS = setOf(
        "com.whatsapp", "org.telegram.messenger",
        "com.instagram.android", "com.snapchat.android",
        "com.discord", "com.facebook.orca",
        "com.twitter.android", "in.mohalla.app",
        "com.moj.app", "com.zhiliaoapp.musically"
    )

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val pkg = sbn.packageName
        
        // Ignore system packages and the child app itself to avoid feedback loops
        if (pkg == "android" || pkg == "com.android.systemui" || pkg == "com.safenest.child") return
        
        if (sbn.notification.extras == null) return

        if (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val extras = sbn.notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() ?: text

        val content = bigText.ifBlank { text }
        if (content.isBlank()) return

        val isCallNotification = content.contains("voice call", ignoreCase = true) || 
                                 content.contains("video call", ignoreCase = true) ||
                                 content.contains("Incoming call", ignoreCase = true) ||
                                 title.contains("voice call", ignoreCase = true) ||
                                 title.contains("video call", ignoreCase = true)

        val platform = packageToPlatform(pkg)
//         if (SupabaseRepository.isDuplicate(platform, title, content, "received")) return

        serviceScope.launch {
            try {
                val childId = dataStore.getChildIdSync() ?: return@launch

                if (isCallNotification) {
                    val direction = if (content.contains("missed", ignoreCase = true) || title.contains("missed", ignoreCase = true)) {
                        "missed"
                    } else if (content.contains("incoming", ignoreCase = true) || title.contains("incoming", ignoreCase = true)) {
                        "incoming"
                    } else {
                        "ongoing"
                    }
                    
                    db.callDao().insert(
                        com.safenest.child.core.data.local.entity.CallEntity(
                            childId = childId,
                            contactName = title,
                            contactNumber = title,
                            isKnownContact = true,
                            direction = direction,
                            durationSeconds = 0,
                            platform = platform,
                            startTime = sbn.postTime,
                            endTime = sbn.postTime,
                            isUploaded = false
                        )
                    )
                    try {
//                         supabaseRepo.saveCall(
                            mapOf(
                                "contactName" to title,
                                "contactNumber" to title,
                                "isKnownContact" to true,
                                "direction" to direction,
                                "durationSeconds" to 0,
                                "startTime" to sbn.postTime,
                                "endTime" to sbn.postTime,
                                "platform" to platform
                            )
                        )
                    } catch (e: Exception) {
                        Log.w(TAG, "Firebase call upload failed", e)
                    }
                    Log.d(TAG, "Captured $platform call from $title")
                    return@launch
                }

                val flags = keywordDetector.analyzeTextReturnFlags(content)
                val flagsJson = com.google.gson.Gson().toJson(flags)

                db.messageDao().insert(
                    MessageEntity(
                        childId = childId,
                        platform = platform,
                        direction = "received",
                        contactName = title,
                        contactId = title,
                        isKnownContact = false,
                        messageText = content,
                        aiFlags = flagsJson,
                        timestamp = sbn.postTime,
                        isUploaded = false
                    )
                )

                try {
//                     supabaseRepo.saveMessage(
                        mapOf(
                            "platform" to platform,
                            "direction" to "received",
                            "contactName" to title,
                            "contactId" to title,
                            "isKnownContact" to false,
                            "messageText" to content,
                            "aiFlags" to com.google.gson.Gson().fromJson(flagsJson, List::class.java),
                            "isRead" to false,
                            "timestamp" to sbn.postTime
                        )
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "Firebase message upload failed", e)
                }

                if (flags.any { it.severity == "critical" || it.severity == "high" }) {
                    val appLabel = try {
                        val pm = packageManager
                        val info = pm.getApplicationInfo(pkg, 0)
                        pm.getApplicationLabel(info).toString()
                    } catch (e: Exception) {
                        platform
                    }
                    supabaseRepo.createAlert(
                        type = "keyword_detected",
                        severity = "critical",
                        title = "Keyword detected in $appLabel",
                        description = "From $title: ${content.take(100)}",
                        sourceApp = pkg,
//                         sourceData = mapOf(
                            "keyword" to (flags.firstOrNull()?.keyword ?: ""),
                            "platform" to platform,
                            "appName" to appLabel
                        )
                    )
                }

                Log.d(TAG, "Notification captured from $platform: ${content.take(50)}...")
            } catch (e: Exception) {
                Log.e(TAG, "Error processing notification", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
    }

    private fun packageToPlatform(pkg: String): String {
        return when (pkg) {
            "com.whatsapp" -> "whatsapp"
            "org.telegram.messenger" -> "telegram"
            "com.instagram.android" -> "instagram"
            "com.snapchat.android" -> "snapchat"
            "com.discord" -> "discord"
            "com.facebook.orca" -> "messenger"
            "com.twitter.android" -> "twitter"
            "in.mohalla.app" -> "sharechat"
            "com.moj.app" -> "moj"
            "com.zhiliaoapp.musically" -> "tiktok"
            else -> "other"
        }
    }

    companion object {
        private const val TAG = "SafeNestNotificationListener"
    }
}
