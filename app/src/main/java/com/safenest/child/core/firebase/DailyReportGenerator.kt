package com.safenest.child.core.firebase

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.supabase.SupabaseRepository
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.CallEntity
import com.safenest.child.core.data.local.entity.MessageEntity
import com.safenest.child.core.data.local.entity.SessionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailyReportGenerator @Inject constructor(
    private val supabaseRepo: SupabaseRepository,
    private val db: SafeNestDatabase,
    private val dataStore: DataStoreManager
) {
    suspend fun generateAndSave(date: String? = null) = withContext(Dispatchers.IO) {
        try {
            val reportDate = date ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val startOfDay = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(reportDate)?.time ?: System.currentTimeMillis()
            val endOfDay = startOfDay + 86400000L

            // Screen time
            val sessions = db.sessionDao().getSessionsBetween(startOfDay, endOfDay)
            val totalScreenSeconds = sessions.sumOf { it.durationSeconds.toInt() }

            // Messages
            val messages = db.messageDao().getMessagesBetween(startOfDay, endOfDay)
            val totalMessages = messages.size

            // Calls
            val calls = db.callDao().getCallsBetween(startOfDay, endOfDay)
            val totalCalls = calls.size

            // Alerts (from Firebase - read count)
            val totalAlerts = 0 // Would need Firebase read

            // Locations visited (unique addresses)
            val locations = db.locationDao().getLocationsBetween(startOfDay, endOfDay)
            val locationsVisited = locations.mapNotNull { it.address }.distinct().size

            // Sites visited (unique domains)
            val webHistory = db.webHistoryDao().getEntriesBetween(startOfDay, endOfDay)
            val sitesVisited = webHistory.mapNotNull { it.domain }.distinct().size

            // Simple wellness score (screen time based)
            val screenHours = totalScreenSeconds / 3600.0
            val wellnessScore = when {
                screenHours <= 2 -> 100
                screenHours <= 4 -> 80
                screenHours <= 6 -> 60
                screenHours <= 8 -> 40
                else -> 20
            }

            // Flagged searches
            val searches = db.searchDao().getPendingUploads(1000) // Or a new DAO method. Wait, let's use all data we can get
            val flaggedSearches = searches.filter { it.isFlagged && it.timestamp in startOfDay..endOfDay }

            // Blocked sites
            val blockedSites = webHistory.filter { it.isBlocked }.mapNotNull { it.domain }

            // Device Events (App limits, etc)
            val events = db.eventDao().getPendingUploads(1000).filter { it.timestamp in startOfDay..endOfDay }
            val blockEvents = events.filter { it.type.contains("block", true) || it.type.contains("limit", true) }

            // Generate summary
            var aiSummary = ""
            val apiKey = com.safenest.child.BuildConfig.GEMINI_API_KEY
            if (apiKey.isNotEmpty()) {
                try {
                    val generativeModel = com.google.ai.client.generativeai.GenerativeModel(
                        modelName = "gemini-pro",
                        apiKey = apiKey
                    )
                    
                    val prompt = """
                        You are a strict but caring parental control AI. Given the following child's device usage data for today, write a single concise paragraph (max 4 sentences) summarizing their digital behavior and pointing out any concerns. Do not use markdown. Do not include greetings. Do not mention or ask for photos, videos, or audio data.
                        - Screen Time: ${totalScreenSeconds / 60} minutes
                        - Messages (SMS): $totalMessages
                        - Calls: $totalCalls
                        - Distinct Locations Visited: $locationsVisited
                        - Flagged/Concerning Searches: ${flaggedSearches.joinToString { it.query }}
                        - Blocked Sites Attempted: ${blockedSites.joinToString()}
                        - Limit Enforcement Events: ${blockEvents.size}
                    """.trimIndent()

                    val response = generativeModel.generateContent(prompt)
                    aiSummary = response.text?.trim() ?: ""
                } catch (e: Exception) {
                    Log.e(TAG, "Gemini API failed", e)
                }
            }
            
            if (aiSummary.isEmpty()) {
                aiSummary = buildString {
                    append("Here is the daily behavioral analysis for your child. ")
                    
                    if (totalScreenSeconds > 4 * 3600) {
                        append("Screen time has been quite high today, totaling over ${totalScreenSeconds / 3600} hours. ")
                    } else {
                        append("Screen time is within a healthy range (${totalScreenSeconds / 60} mins). ")
                    }

                    if (flaggedSearches.isNotEmpty()) {
                        append("Warning: We detected ${flaggedSearches.size} concerning search queries today (e.g., '${flaggedSearches.first().query}'). ")
                    } else {
                        append("No concerning searches were made today. ")
                    }

                    if (blockedSites.isNotEmpty()) {
                        append("Your child attempted to visit blocked websites ${blockedSites.size} times, including ${blockedSites.first()}. ")
                    }

                    if (blockEvents.isNotEmpty()) {
                        append("App usage limits were enforced ${blockEvents.size} times today. ")
                    }

                    append("Communication activity showed $totalMessages messages and $totalCalls calls. ")
                    append("Overall location pattern remained standard with $locationsVisited distinct places visited.")
                }
            }

            // Recommendations
            val recommendations = mutableListOf<Map<String, String>>()
            if (screenHours > 4) {
                recommendations.add(mapOf(
                    "title" to "Reduce Screen Time",
                    "description" to "Your child spent ${totalScreenSeconds / 60} minutes on screen today.",
                    "priority" to "medium"
                ))
            }
            if (totalMessages > 100) {
                recommendations.add(mapOf(
                    "title" to "High Message Volume",
                    "description" to "Your child sent/received $totalMessages messages today.",
                    "priority" to "low"
                ))
            }

//             supabaseRepo.saveDailyReport(
                date = reportDate,
                wellnessScore = wellnessScore,
                totalScreenSeconds = totalScreenSeconds,
                totalMessages = totalMessages,
                totalCalls = totalCalls,
                totalAlerts = totalAlerts,
                locationsVisited = locationsVisited,
                sitesVisited = sitesVisited,
                aiSummary = aiSummary,
                recommendations = recommendations
            )

            Log.d(TAG, "Daily report generated for $reportDate")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate daily report", e)
            FirebaseCrashlytics.getInstance().recordException(e)
        }
    }

    companion object {
        private const val TAG = "DailyReportGenerator"
    }
}
