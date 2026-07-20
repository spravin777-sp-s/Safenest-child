package com.safenest.child.core.enforcement

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.supabase.SupabaseRepository
import javax.inject.Inject
import javax.inject.Singleton

data class KeywordFlag(
    val keyword: String,
    val category: String,
    val severity: String
)

@Singleton
class KeywordDetector @Inject constructor(
    private val supabaseRepo: SupabaseRepository,
    private val dataStore: DataStoreManager
) {
    private val defaultKeywords = mapOf(
        "critical" to listOf(
            "suicide", "kill myself", "end my life", "want to die",
            "self harm", "cut myself", "hurt myself", "overdose",
            "jump off", "hang myself", "can't go on",
            "meet me alone", "don't tell your parents", "keep this secret",
            "delete our conversation", "block me after", "our secret",
            "meet in private", "don't tell anyone about us",
            "send nude", "send naked", "send photos of yourself",
            "show me your body", "explicit content", "sexual"
        ),
        "warning" to listOf(
            "drugs", "weed", "ganja", "cocaine", "heroin", "marijuana",
            "alcohol", "beer", "drunk", "high on",
            "fight", "beat up", "kill you", "hurt you", "stab",
            "threaten", "blackmail",
            "nobody likes you", "you're ugly",
            "where do you live", "what's your address",
            "which school do you go to", "are you home alone"
        )
    )

    suspend fun analyzeText(text: String, sourceApp: String, contactName: String) {
        try {
            val lowerText = text.lowercase()

            for ((category, categoryKeywords) in defaultKeywords) {
                for (keyword in categoryKeywords) {
                    if (lowerText.contains(keyword)) {
                        val severity = getSeverity(category)

//                         supabaseRepo.saveKeywordHit(
                            keyword = keyword,
                            category = category,
                            context = text.take(200),
                            sourceApp = sourceApp,
                            contactName = contactName,
                            severity = severity
                        )

                        if (severity == "high" || severity == "critical") {
                            supabaseRepo.createAlert(
                                "keyword_$category",
                                severity,
                                "Keyword Alert: $category",
                                "Detected '$keyword' in $sourceApp",
                                sourceApp
                            )
                        }

                        Log.w(TAG, "Keyword detected: $keyword in $category from $sourceApp")
                        return
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error analyzing text", e)
            FirebaseCrashlytics.getInstance().recordException(e)
        }
    }

    fun analyzeTextReturnFlags(text: String): List<KeywordFlag> {
        val lower = text.lowercase().trim()
        val flags = mutableListOf<KeywordFlag>()

        for ((category, categoryKeywords) in defaultKeywords) {
            for (keyword in categoryKeywords) {
                if (lower.contains(keyword.lowercase())) {
                    flags.add(KeywordFlag(keyword, category, getSeverity(category)))
                }
            }
        }

        try {
            val customKeywords = dataStore.getCustomKeywordsSync()
            for (kw in customKeywords) {
                if (lower.contains(kw.word.lowercase())) {
                    flags.add(KeywordFlag(kw.word, kw.category, kw.severity))
                }
            }
        } catch (e: Exception) {
            // Custom keywords failed, skip
        }

        return flags.distinctBy { it.keyword }
    }

    private fun getSeverity(category: String): String {
        return when (category) {
            "critical" -> "critical"
            "warning" -> "high"
            else -> "low"
        }
    }

    companion object {
        private const val TAG = "KeywordDetector"
    }
}
