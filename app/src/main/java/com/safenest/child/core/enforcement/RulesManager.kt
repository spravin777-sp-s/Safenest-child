package com.safenest.child.core.enforcement

import android.content.Context
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.CachedRules
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RulesManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository,
    private val dataStore: DataStoreManager,
    private val appBlockerOverlay: AppBlockerOverlay,
    private val db: SafeNestDatabase
) {
    private val limitAlertedPackages = mutableSetOf<String>()
    private var limitAlertDay = ""

    private fun checkAndResetLimitAlerts() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        if (today != limitAlertDay) {
            limitAlertDay = today
            limitAlertedPackages.clear()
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
    private var screenTimeRules: Map<String, Any>? = null
    private var webFilterRules: Map<String, Any>? = null

    suspend fun refreshFromFirebase() {
        try {
            // val (screenTime, webFilter) = supabaseRepo.getRules()
            // screenTimeRules = screenTime
            // webFilterRules = webFilter
            // dataStore.saveRules(screenTime, webFilter)
            Log.d(TAG, "Rules refreshed from Firebase")
        } catch (e: Exception) {
            Log.e(TAG, "Error refreshing rules", e)
            FirebaseCrashlytics.getInstance().recordException(e)
        }
    }

    fun listenForChanges(scope: CoroutineScope) {
        scope.launch {
            try {
                // supabaseRepo.listenForRuleChanges { newRules ->
                //     screenTimeRules = newRules
                //     scope.launch {
                //         try {
                //             dataStore.saveRules(newRules, null)
                //         } catch (e: Exception) {
                //             Log.e(TAG, "Error saving rules to DataStore", e)
                //         }
                //     }
                //     Log.d(TAG, "Screen time rules updated from listener")
                // }
            } catch (e: Exception) {
                Log.e(TAG, "Error starting rules listener", e)
            }
        }
        scope.launch {
            try {
                // supabaseRepo.listenForWebFilterChanges { newRules ->
                //     webFilterRules = newRules
                //     scope.launch {
                //         try {
                //             dataStore.saveRules(null, newRules)
                //         } catch (e: Exception) {
                //             Log.e(TAG, "Error saving web filter to DataStore", e)
                //         }
                //     }
                //     Log.d(TAG, "Web filter rules updated from listener")
                // }
            } catch (e: Exception) {
                Log.e(TAG, "Error starting web filter listener", e)
            }
        }
    }

    fun checkAndEnforce(packageName: String): Boolean {
        val rules = dataStore.getRulesSync()

        if (rules.masterBlock) {
            appBlockerOverlay.show("All apps are blocked by your parent")
            return true
        }

        if (packageName in rules.blockedApps) {
            appBlockerOverlay.show("$packageName is blocked by your parent")
            return true
        }

        if (rules.bedtimeEnabled && isBedtimeActive(rules)) {
            val allowed = listOf(
                "com.android.phone", "com.android.contacts",
                "com.android.messaging"
            )
            if (packageName !in allowed) {
                appBlockerOverlay.show(
                    "Bedtime mode is active.\nPhone available after ${rules.bedtimeEnd}"
                )
                return true
            }
        }

        if (rules.schoolModeEnabled && isSchoolTime(rules)) {
            if (packageName !in rules.allowedDuringSchool) {
                appBlockerOverlay.show(
                    "School mode is active.\nThis app is not available during school hours"
                )
                return true
            }
        }

        val appLimit = rules.appLimits[packageName]
        if (appLimit != null && appLimit > 0) {
            val todayUsage = getTodayAppUsageSecs(packageName)
            if (todayUsage >= appLimit) {
                checkAndResetLimitAlerts()
                if (packageName !in limitAlertedPackages) {
                    limitAlertedPackages.add(packageName)
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val appLabel = getAppName(packageName)
                            supabaseRepo.createAlert(
                                type = "screen_time_limit",
                                severity = "warning",
                                title = "App Limit Reached",
                                description = "Daily limit reached for $appLabel",
                                sourceApp = packageName,
                                sourceData = org.json.JSONObject(mapOf(
                                    "packageName" to packageName,
                                    "appName" to appLabel,
                                    "limitSeconds" to appLimit
                                ) as Map<*, *>).toString()
                            )
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to create screen time alert", e)
                        }
                    }
                }
                appBlockerOverlay.show(
                    "Daily limit reached for $packageName\nAvailable tomorrow"
                )
                return true
            }
        }

        if (rules.dailyLimitSeconds > 0) {
            val totalToday = getTotalTodayUsageSecs()
            if (totalToday >= rules.dailyLimitSeconds) {
                checkAndResetLimitAlerts()
                val dailyKey = "daily_limit_exceeded"
                if (dailyKey !in limitAlertedPackages) {
                    limitAlertedPackages.add(dailyKey)
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            supabaseRepo.createAlert(
                                type = "screen_time_limit",
                                severity = "warning",
                                title = "Daily Limit Reached",
                                description = "Child has reached the total screen time limit",
                                sourceApp = "system",
                                sourceData = org.json.JSONObject(mapOf(
                                    "packageName" to "system",
                                    "appName" to "System",
                                    "limitSeconds" to rules.dailyLimitSeconds.toLong()
                                ) as Map<*, *>).toString()
                            )
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to create screen time limit alert", e)
                        }
                    }
                }
                appBlockerOverlay.show(
                    "Daily screen time limit reached\nAvailable again tomorrow"
                )
                return true
            }
        }

        return false
    }

    fun isScreenTimeExceeded(dailyUsageSeconds: Long): Boolean {
        val rules = dataStore.getRulesSync()
        return rules.dailyLimitSeconds > 0 && dailyUsageSeconds >= rules.dailyLimitSeconds
    }

    fun isBedtimeActive(): Boolean {
        val rules = dataStore.getRulesSync()
        return isBedtimeActive(rules)
    }

    private fun isBedtimeActive(rules: CachedRules): Boolean {
        if (!rules.bedtimeEnabled) return false
        if (rules.bedtimeStart.isBlank() || rules.bedtimeEnd.isBlank()) return false

        val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        return if (rules.bedtimeStart > rules.bedtimeEnd) {
            now >= rules.bedtimeStart || now < rules.bedtimeEnd
        } else {
            now >= rules.bedtimeStart && now < rules.bedtimeEnd
        }
    }

    private fun isSchoolTime(rules: CachedRules): Boolean {
        if (!rules.schoolModeEnabled) return false
        if (rules.schoolStart.isBlank() || rules.schoolEnd.isBlank()) return false

        val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        return now >= rules.schoolStart && now < rules.schoolEnd
    }

    fun isDomainBlocked(domain: String): Boolean {
        val rules = dataStore.getRulesSync()
        if (domain in rules.blockedDomains) return true
        return rules.blockedDomains.any { blocked ->
            domain.endsWith(".$blocked") || domain == blocked
        }
    }

    fun isCategoryBlocked(category: String): Boolean {
        val blockedCategories = webFilterRules?.get("blockedCategories") as? List<*> ?: return false
        return blockedCategories.any { it.toString().equals(category, ignoreCase = true) }
    }

    fun isAppBlocked(packageName: String): Boolean {
        val rules = dataStore.getRulesSync()
        return rules.masterBlock || packageName in rules.blockedApps
    }

    private fun getTodayAppUsageSecs(packageName: String): Long {
        return try {
            val childId = kotlinx.coroutines.runBlocking { dataStore.getChildIdSync() } ?: return 0L
            val dayStart = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val dayEnd = dayStart + (24 * 60 * 60 * 1000L)
            kotlinx.coroutines.runBlocking {
                db.sessionDao().getAppDailyUsage(childId, packageName, dayStart, dayEnd) ?: 0L
            }
        } catch (e: Exception) {
            0L
        }
    }

    private fun getTotalTodayUsageSecs(): Long {
        return try {
            val childId = kotlinx.coroutines.runBlocking { dataStore.getChildIdSync() } ?: return 0L
            val dayStart = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val dayEnd = dayStart + (24 * 60 * 60 * 1000L)
            kotlinx.coroutines.runBlocking {
                db.sessionDao().getDailyUsage(childId, dayStart, dayEnd) ?: 0L
            }
        } catch (e: Exception) {
            0L
        }
    }

    companion object {
        private const val TAG = "RulesManager"
    }
}
