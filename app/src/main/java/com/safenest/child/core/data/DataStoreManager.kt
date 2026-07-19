package com.safenest.child.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "safenest_prefs")

@Singleton
class DataStoreManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val gson = Gson()

    private object Keys {
        val CHILD_ID = stringPreferencesKey("child_id")
        val CHILD_NAME = stringPreferencesKey("child_name")
        val PARENT_ID = stringPreferencesKey("parent_id")
        val SETUP_COMPLETE = booleanPreferencesKey("setup_complete")
        val CONSENT_GIVEN = booleanPreferencesKey("consent_given")
        val FCM_TOKEN = stringPreferencesKey("fcm_token")
        val MASTER_BLOCK = booleanPreferencesKey("master_block")
        val INTERNET_BLOCKED = booleanPreferencesKey("internet_blocked")
        val BLOCKED_APPS = stringPreferencesKey("blocked_apps")
        val LAST_SYNC = longPreferencesKey("last_sync")
        val INSIDE_ZONES = stringPreferencesKey("inside_zones")
        val DAILY_LIMIT_SECONDS = intPreferencesKey("daily_limit_seconds")
        val BEDTIME_ENABLED = booleanPreferencesKey("bedtime_enabled")
        val BEDTIME_START = stringPreferencesKey("bedtime_start")
        val BEDTIME_END = stringPreferencesKey("bedtime_end")
        val SCHOOL_MODE_ENABLED = booleanPreferencesKey("school_mode_enabled")
        val SCHOOL_START = stringPreferencesKey("school_start")
        val SCHOOL_END = stringPreferencesKey("school_end")
        val ALLOWED_SCHOOL_APPS = stringPreferencesKey("allowed_school_apps")
        val APP_LIMITS = stringPreferencesKey("app_limits")
        val BLOCKED_DOMAINS = stringPreferencesKey("blocked_domains")
        val SAFESEARCH_ENABLED = booleanPreferencesKey("safesearch_enabled")
        val CUSTOM_KEYWORDS = stringPreferencesKey("custom_keywords")
        val ZONES_CACHE = stringPreferencesKey("zones_cache")
        val CHILD_PIN = stringPreferencesKey("child_pin")
    }

    suspend fun getChildIdSync(): String? {
        return context.dataStore.data.map { it[Keys.CHILD_ID] }.first()
    }

    fun getChildIdBlocking(): String? {
        return try {
            val prefs = runBlocking { context.dataStore.data.first() }
            prefs[Keys.CHILD_ID]
        } catch (e: Exception) {
            null
        }
    }

    suspend fun setChildPin(pin: String) {
        context.dataStore.edit { it[Keys.CHILD_PIN] = pin }
    }

    fun getChildPinSync(): String? {
        return try {
            runBlocking { context.dataStore.data.map { it[Keys.CHILD_PIN] }.first() }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getChildPin(): String? {
        return context.dataStore.data.map { it[Keys.CHILD_PIN] }.first()
    }

    suspend fun saveChildId(childId: String) {
        context.dataStore.edit { it[Keys.CHILD_ID] = childId }
    }

    suspend fun getChildName(): String {
        return context.dataStore.data.map { it[Keys.CHILD_NAME] ?: "" }.first()
    }

    suspend fun saveChildName(name: String) {
        context.dataStore.edit { it[Keys.CHILD_NAME] = name }
    }

    suspend fun getParentId(): String {
        return context.dataStore.data.map { it[Keys.PARENT_ID] ?: "" }.first()
    }

    suspend fun saveParentId(parentId: String) {
        context.dataStore.edit { it[Keys.PARENT_ID] = parentId }
    }

    suspend fun isSetupComplete(): Boolean {
        return context.dataStore.data.map { it[Keys.SETUP_COMPLETE] ?: false }.first()
    }

    suspend fun setSetupComplete(complete: Boolean) {
        context.dataStore.edit { it[Keys.SETUP_COMPLETE] = complete }
    }

    suspend fun isConsentGiven(): Boolean {
        return context.dataStore.data.map { it[Keys.CONSENT_GIVEN] ?: false }.first()
    }

    suspend fun setConsentGiven(given: Boolean) {
        context.dataStore.edit { it[Keys.CONSENT_GIVEN] = given }
    }

    suspend fun getFcmToken(): String {
        return context.dataStore.data.map { it[Keys.FCM_TOKEN] ?: "" }.first()
    }

    suspend fun saveFcmToken(token: String) {
        context.dataStore.edit { it[Keys.FCM_TOKEN] = token }
    }

    suspend fun isMasterBlock(): Boolean {
        return context.dataStore.data.map { it[Keys.MASTER_BLOCK] ?: false }.first()
    }

    suspend fun setMasterBlock(blocked: Boolean) {
        context.dataStore.edit { it[Keys.MASTER_BLOCK] = blocked }
    }

    suspend fun isInternetBlocked(): Boolean {
        return context.dataStore.data.map { it[Keys.INTERNET_BLOCKED] ?: false }.first()
    }

    suspend fun setInternetBlocked(blocked: Boolean) {
        context.dataStore.edit { it[Keys.INTERNET_BLOCKED] = blocked }
    }

    suspend fun getBlockedApps(): List<String> {
        val appsStr = context.dataStore.data.map { it[Keys.BLOCKED_APPS] ?: "" }.first()
        return if (appsStr.isBlank()) emptyList() else appsStr.split(",")
    }

    suspend fun setBlockedApps(apps: List<String>) {
        context.dataStore.edit { it[Keys.BLOCKED_APPS] = apps.joinToString(",") }
    }

    suspend fun getLastSync(): Long {
        return context.dataStore.data.map { it[Keys.LAST_SYNC] ?: 0L }.first()
    }

    suspend fun setLastSync(time: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC] = time }
    }

    suspend fun isInsideZone(zoneId: String): Boolean {
        val zones = context.dataStore.data.map { it[Keys.INSIDE_ZONES] ?: "" }.first()
        return zones.split(",").contains(zoneId)
    }

    suspend fun setInsideZone(zoneId: String, inside: Boolean) {
        context.dataStore.edit { prefs ->
            val zones = (prefs[Keys.INSIDE_ZONES] ?: "").split(",").toMutableList()
            if (inside && zoneId !in zones) zones.add(zoneId)
            if (!inside) zones.remove(zoneId)
            prefs[Keys.INSIDE_ZONES] = zones.filter { it.isNotBlank() }.joinToString(",")
        }
    }

    suspend fun getDailyLimitSeconds(): Int {
        return context.dataStore.data.map { it[Keys.DAILY_LIMIT_SECONDS] ?: 0 }.first()
    }

    suspend fun setDailyLimitSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.DAILY_LIMIT_SECONDS] = seconds }
    }

    suspend fun isBedtimeEnabled(): Boolean {
        return context.dataStore.data.map { it[Keys.BEDTIME_ENABLED] ?: false }.first()
    }

    suspend fun setBedtimeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BEDTIME_ENABLED] = enabled }
    }

    suspend fun getBedtimeStart(): String {
        return context.dataStore.data.map { it[Keys.BEDTIME_START] ?: "" }.first()
    }

    suspend fun setBedtimeStart(time: String) {
        context.dataStore.edit { it[Keys.BEDTIME_START] = time }
    }

    suspend fun getBedtimeEnd(): String {
        return context.dataStore.data.map { it[Keys.BEDTIME_END] ?: "" }.first()
    }

    suspend fun setBedtimeEnd(time: String) {
        context.dataStore.edit { it[Keys.BEDTIME_END] = time }
    }

    suspend fun isSchoolModeEnabled(): Boolean {
        return context.dataStore.data.map { it[Keys.SCHOOL_MODE_ENABLED] ?: false }.first()
    }

    suspend fun setSchoolModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SCHOOL_MODE_ENABLED] = enabled }
    }

    suspend fun getSchoolStart(): String {
        return context.dataStore.data.map { it[Keys.SCHOOL_START] ?: "" }.first()
    }

    suspend fun setSchoolStart(time: String) {
        context.dataStore.edit { it[Keys.SCHOOL_START] = time }
    }

    suspend fun getSchoolEnd(): String {
        return context.dataStore.data.map { it[Keys.SCHOOL_END] ?: "" }.first()
    }

    suspend fun setSchoolEnd(time: String) {
        context.dataStore.edit { it[Keys.SCHOOL_END] = time }
    }

    suspend fun getAllowedSchoolApps(): List<String> {
        val appsStr = context.dataStore.data.map { it[Keys.ALLOWED_SCHOOL_APPS] ?: "" }.first()
        return if (appsStr.isBlank()) emptyList() else appsStr.split(",")
    }

    suspend fun setAllowedSchoolApps(apps: List<String>) {
        context.dataStore.edit { it[Keys.ALLOWED_SCHOOL_APPS] = apps.joinToString(",") }
    }

    suspend fun getAppLimits(): Map<String, Int> {
        val json = context.dataStore.data.map { it[Keys.APP_LIMITS] ?: "{}" }.first()
        return try {
            val type = object : TypeToken<Map<String, Int>>() {}.type
            gson.fromJson(json, type) ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }

    suspend fun setAppLimits(limits: Map<String, Int>) {
        context.dataStore.edit { it[Keys.APP_LIMITS] = gson.toJson(limits) }
    }

    suspend fun getBlockedDomains(): List<String> {
        val json = context.dataStore.data.map { it[Keys.BLOCKED_DOMAINS] ?: "[]" }.first()
        return try {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun setBlockedDomains(domains: List<String>) {
        context.dataStore.edit { it[Keys.BLOCKED_DOMAINS] = gson.toJson(domains) }
    }

    suspend fun isSafeSearchEnabled(): Boolean {
        return context.dataStore.data.map { it[Keys.SAFESEARCH_ENABLED] ?: true }.first()
    }

    suspend fun setSafeSearchEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SAFESEARCH_ENABLED] = enabled }
    }

    suspend fun getCustomKeywords(): List<CustomKeyword> {
        val json = context.dataStore.data.map { it[Keys.CUSTOM_KEYWORDS] ?: "[]" }.first()
        return try {
            val type = object : TypeToken<List<CustomKeyword>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getCustomKeywordsSync(): List<CustomKeyword> {
        return try {
            val prefs = runBlocking { context.dataStore.data.first() }
            val json = prefs[Keys.CUSTOM_KEYWORDS] ?: "[]"
            val type = object : TypeToken<List<CustomKeyword>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun setCustomKeywords(keywords: List<CustomKeyword>) {
        context.dataStore.edit { it[Keys.CUSTOM_KEYWORDS] = gson.toJson(keywords) }
    }

    suspend fun getZonesCache(): List<Map<String, Any>> {
        val json = context.dataStore.data.map { it[Keys.ZONES_CACHE] ?: "[]" }.first()
        return try {
            val type = object : TypeToken<List<Map<String, Any>>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun setZonesCache(zones: List<Map<String, Any>>) {
        context.dataStore.edit { it[Keys.ZONES_CACHE] = gson.toJson(zones) }
    }

    suspend fun saveRules(
        screenTime: Map<String, Any>?,
        webFilter: Map<String, Any>?
    ) {
        if (screenTime != null) {
            (screenTime["dailyLimitSeconds"] as? Number)?.toInt()?.let { setDailyLimitSeconds(it) }
            (screenTime["bedtimeEnabled"] as? Boolean)?.let { setBedtimeEnabled(it) }
            (screenTime["bedtimeStart"] as? String)?.let { setBedtimeStart(it) }
            (screenTime["bedtimeEnd"] as? String)?.let { setBedtimeEnd(it) }
            (screenTime["schoolModeEnabled"] as? Boolean)?.let { setSchoolModeEnabled(it) }
            (screenTime["schoolStart"] as? String)?.let { setSchoolStart(it) }
            (screenTime["schoolEnd"] as? String)?.let { setSchoolEnd(it) }
            @Suppress("UNCHECKED_CAST")
            (screenTime["allowedDuringSchool"] as? List<String>)?.let { setAllowedSchoolApps(it) }
            val rawAppLimits = screenTime["appLimits"] as? Map<String, Any>
            val appLimits = rawAppLimits?.mapValues { (_, v) -> (v as? Number)?.toInt() ?: 0 }
            appLimits?.let { setAppLimits(it) }
            (screenTime["masterBlock"] as? Boolean)?.let { setMasterBlock(it) }
            @Suppress("UNCHECKED_CAST")
            (screenTime["blockedApps"] as? List<String>)?.let { setBlockedApps(it) }
        }
        if (webFilter != null) {
            @Suppress("UNCHECKED_CAST")
            (webFilter["blockedDomains"] as? List<String>)?.let { setBlockedDomains(it) }
            (webFilter["safeSearch"] as? Boolean)?.let { setSafeSearchEnabled(it) }
        }
    }

    fun getRulesSync(): CachedRules {
        return try {
            val prefs = runBlocking { context.dataStore.data.first() }
            CachedRules(
                masterBlock = prefs[Keys.MASTER_BLOCK] ?: false,
                blockedApps = (prefs[Keys.BLOCKED_APPS] ?: "").split(",").filter { it.isNotBlank() },
                internetBlocked = prefs[Keys.INTERNET_BLOCKED] ?: false,
                dailyLimitSeconds = prefs[Keys.DAILY_LIMIT_SECONDS] ?: 0,
                bedtimeEnabled = prefs[Keys.BEDTIME_ENABLED] ?: false,
                bedtimeStart = prefs[Keys.BEDTIME_START] ?: "",
                bedtimeEnd = prefs[Keys.BEDTIME_END] ?: "",
                schoolModeEnabled = prefs[Keys.SCHOOL_MODE_ENABLED] ?: false,
                schoolStart = prefs[Keys.SCHOOL_START] ?: "",
                schoolEnd = prefs[Keys.SCHOOL_END] ?: "",
                allowedDuringSchool = (prefs[Keys.ALLOWED_SCHOOL_APPS] ?: "").split(",").filter { it.isNotBlank() },
                appLimits = try {
                    val type = object : TypeToken<Map<String, Int>>() {}.type
                    gson.fromJson(prefs[Keys.APP_LIMITS] ?: "{}", type) ?: emptyMap()
                } catch (e: Exception) { emptyMap() },
                blockedDomains = try {
                    val type = object : TypeToken<List<String>>() {}.type
                    gson.fromJson(prefs[Keys.BLOCKED_DOMAINS] ?: "[]", type) ?: emptyList()
                } catch (e: Exception) { emptyList() },
                safeSearch = prefs[Keys.SAFESEARCH_ENABLED] ?: true
            )
        } catch (e: Exception) {
            CachedRules()
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }

    private fun <T> runBlocking(block: suspend () -> T): T {
        return kotlinx.coroutines.runBlocking { block() }
    }
}

data class CachedRules(
    val masterBlock: Boolean = false,
    val blockedApps: List<String> = emptyList(),
    val internetBlocked: Boolean = false,
    val dailyLimitSeconds: Int = 0,
    val bedtimeEnabled: Boolean = false,
    val bedtimeStart: String = "",
    val bedtimeEnd: String = "",
    val schoolModeEnabled: Boolean = false,
    val schoolStart: String = "",
    val schoolEnd: String = "",
    val allowedDuringSchool: List<String> = emptyList(),
    val appLimits: Map<String, Int> = emptyMap(),
    val blockedDomains: List<String> = emptyList(),
    val safeSearch: Boolean = true
)

data class CustomKeyword(
    val word: String,
    val category: String = "custom",
    val severity: String = "warning"
)
