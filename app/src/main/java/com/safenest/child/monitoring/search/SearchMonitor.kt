package com.safenest.child.monitoring.search

import android.content.Context
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.SearchEntity
import com.safenest.child.core.enforcement.KeywordDetector
import com.safenest.child.core.firebase.FirebaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.net.URLDecoder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseRepo: FirebaseRepository,
    private val db: SafeNestDatabase,
    private val dataStore: DataStoreManager,
    private val keywordDetector: KeywordDetector
) {
    private var scope: CoroutineScope? = null

    fun start() {
        if (scope == null) {
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        }
    }

    fun processUrl(url: String, packageName: String) {
        val activeScope = scope ?: return
        activeScope.launch {
            try {
                val searchQuery = extractSearchQuery(url, packageName) ?: return@launch

                val platform = detectPlatform(url, packageName)
                val flags = keywordDetector.analyzeTextReturnFlags(searchQuery)
                val isFlagged = flags.isNotEmpty()
                val flagReason = if (isFlagged) flags.joinToString(",") { "${it.category}:${it.keyword}" } else ""

                val childId = dataStore.getChildIdSync() ?: return@launch

                db.searchDao().insert(
                    SearchEntity(
                        childId = childId,
                        query = searchQuery,
                        platform = platform,
                        isFlagged = isFlagged,
                        flagReason = flagReason,
                        timestamp = System.currentTimeMillis(),
                        isUploaded = false
                    )
                )

                try {
                    firebaseRepo.saveSearch(
                        mapOf(
                            "query" to searchQuery,
                            "platform" to platform,
                            "isFlagged" to isFlagged,
                            "flagReason" to flagReason,
                            "timestamp" to System.currentTimeMillis()
                        )
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "Firebase write failed, buffered in Room", e)
                }

                if (isFlagged) {
                    try {
                        firebaseRepo.createAlert(
                            type = "unsafe_search",
                            severity = "warning",
                            title = "Unsafe Search Detected",
                            description = "Search query flagged: \"$searchQuery\"",
                            sourceApp = platform
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to create Firebase alert", e)
                    }
                }

                Log.d(TAG, "Search captured: $searchQuery on $platform (flagged: $isFlagged)")
            } catch (e: Exception) {
                Log.e(TAG, "Error processing search", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    private fun extractSearchQuery(url: String, packageName: String): String? {
        return try {
            when {
                url.contains("google.com/search") -> {
                    val query = url.substringAfter("q=").substringBefore("&")
                    URLDecoder.decode(query, "UTF-8")
                }
                url.contains("youtube.com/results") || url.contains("youtube.com/search") -> {
                    val query = url.substringAfter("search_query=").substringBefore("&")
                    URLDecoder.decode(query, "UTF-8")
                }
                url.contains("bing.com/search") -> {
                    val query = url.substringAfter("q=").substringBefore("&")
                    URLDecoder.decode(query, "UTF-8")
                }
                url.contains("duckduckgo.com") -> {
                    val query = url.substringAfter("q=").substringBefore("&")
                    URLDecoder.decode(query, "UTF-8")
                }
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun detectPlatform(url: String, packageName: String): String {
        return when {
            url.contains("google.com") -> "google"
            url.contains("youtube.com") -> "youtube"
            url.contains("bing.com") -> "bing"
            url.contains("duckduckgo.com") -> "duckduckgo"
            packageName.contains("chrome") -> "chrome"
            packageName.contains("firefox") -> "firefox"
            else -> "browser"
        }
    }

    fun stop() {
        try {
            scope?.cancel()
            scope = null
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping search monitor scope", e)
        }
    }

    companion object {
        private const val TAG = "SearchMonitor"
    }
}
