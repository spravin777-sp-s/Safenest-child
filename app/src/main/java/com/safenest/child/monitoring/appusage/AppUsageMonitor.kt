package com.safenest.child.monitoring.appusage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.SessionEntity
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppUsageMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository,
    private val db: SafeNestDatabase,
    private val dataStore: DataStoreManager
) {
    private var pollingJob: Job? = null
    private var scope: CoroutineScope? = null
    private var lastEventTime = System.currentTimeMillis() - 60000
    private var currentForegroundApp: String? = null
    private var currentForegroundStartTime: Long = 0

    fun startTracking(coroutineScope: CoroutineScope? = null) {
        scope = coroutineScope
        lastEventTime = System.currentTimeMillis() - 30000

        pollingJob = scope?.launch(Dispatchers.IO) {
            while (isActive) {
                try {
                    pollUsageEvents()
                } catch (e: Exception) {
                    Log.e(TAG, "Error polling usage", e)
                    FirebaseCrashlytics.getInstance().recordException(e)
                }
                delay(30000)
            }
        }
    }

    private suspend fun pollUsageEvents() {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val startTime = lastEventTime

        // 1. Get raw events for SessionEntity tracking (graphs)
        val events = usageStatsManager.queryEvents(startTime, endTime)
        val event = UsageEvents.Event()
        val appSessions = mutableMapOf<String, Long>()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val packageName = event.packageName

            if (packageName == context.packageName) continue

            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    currentForegroundApp = packageName
                    currentForegroundStartTime = event.timeStamp
                    appSessions[packageName] = event.timeStamp
                }
                UsageEvents.Event.ACTIVITY_PAUSED -> {
                    val startTimeMs = appSessions.remove(packageName) ?: continue
                    val durationMs = event.timeStamp - startTimeMs

                    if (durationMs > 1000) {
                        saveSessionToRoom(packageName, startTimeMs, event.timeStamp, durationMs / 1000)
                    }

                    if (currentForegroundApp == packageName) {
                        currentForegroundApp = null
                        currentForegroundStartTime = 0
                    }
                }
            }
        }

        lastEventTime = endTime

        // 2. Query exact daily aggregates from the OS for the Pie Chart
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        val startOfDay = cal.timeInMillis

        val stats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startOfDay, endTime)
        val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date(startOfDay))
        
        for (stat in stats) {
            if (stat.totalTimeInForeground > 1000 && stat.packageName != context.packageName) {
                try {
                    val appName = getAppName(stat.packageName)
                    val category = getAppCategory(stat.packageName)
                    supabaseRepo.setDailyUsage(
                        dateStr,
                        stat.packageName,
                        appName,
                        stat.totalTimeInForeground / 1000,
                        category
                    )
                } catch (e: Exception) {
                    // Ignore write failures
                }
            }
        }
    }

    private suspend fun saveSessionToRoom(packageName: String, startTime: Long, endTime: Long, durationSeconds: Long) {
        try {
            val childId = dataStore.getChildIdSync() ?: return
            val appName = getAppName(packageName)
            db.sessionDao().insert(
                SessionEntity(
                    childId = childId,
                    packageName = packageName,
                    appName = appName,
                    startTime = startTime,
                    endTime = endTime,
                    durationSeconds = durationSeconds,
                    isUploaded = false
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error saving session", e)
        }
    }

    private fun getAppName(packageName: String): String {
        return try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            packageName
        }
    }

    private fun getAppCategory(packageName: String): String {
        return when {
            packageName.contains("youtube") || packageName.contains("tiktok") || 
            packageName.contains("instagram") || packageName.contains("snapchat") ||
            packageName.contains("facebook") || packageName.contains("twitter") ||
            packageName.contains("reddit") || packageName.contains("netflix") ||
            packageName.contains("spotify") || packageName.contains("primevideo") -> "social"
            packageName.contains("chrome") || packageName.contains("firefox") ||
            packageName.contains("browser") || packageName.contains("sbrowser") ||
            packageName.contains("opera") || packageName.contains("edge") -> "browser"
            packageName.contains("whatsapp") || packageName.contains("telegram") ||
            packageName.contains("messenger") || packageName.contains("discord") ||
            packageName.contains("signal") || packageName.contains("viber") ||
            packageName.contains("slack") -> "messaging"
            packageName.contains("phone") || packageName.contains("dialer") ||
            packageName.contains("contacts") -> "communication"
            packageName.contains("camera") || packageName.contains("gallery") ||
            packageName.contains("photos") || packageName.contains("video") -> "media"
            packageName.contains("maps") || packageName.contains("navigation") ||
            packageName.contains("location") -> "navigation"
            packageName.contains("play") || packageName.contains("store") ||
            packageName.contains("app") -> "system"
            packageName.contains("settings") || packageName.contains("launcher") ||
            packageName.contains("home") -> "system"
            else -> "other"
        }
    }

    fun stopTracking() {
        pollingJob?.cancel()
        pollingJob = null
    }

    companion object {
        private const val TAG = "AppUsageMonitor"
    }
}
