package com.safenest.child.monitoring.clipboard

import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.ClipboardEntity
import com.safenest.child.core.enforcement.KeywordDetector
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClipboardMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository,
    private val db: SafeNestDatabase,
    private val dataStore: DataStoreManager,
    private val keywordDetector: KeywordDetector
) {
    private var clipboardListener: ClipboardManager.OnPrimaryClipChangedListener? = null
    private var clipboardManager: ClipboardManager? = null
    private var lastClipText = ""
    private var scope: CoroutineScope? = null

    fun start() {
        Log.d(TAG, "Starting Clipboard Monitor...")
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboardListener = ClipboardManager.OnPrimaryClipChangedListener {
            processClipboardChange()
        }

        clipboardManager?.addPrimaryClipChangedListener(clipboardListener!!)
    }

    private fun processClipboardChange() {
        try {
            val clip = clipboardManager?.primaryClip ?: return
            if (clip.itemCount == 0) return

            val text = clip.getItemAt(0).text?.toString() ?: return
            if (text == lastClipText || text.isBlank()) return

            lastClipText = text
            val matchesKeywords = keywordDetector.analyzeTextReturnFlags(text).isNotEmpty()
            val isFlagged = containsSensitiveData(text) || matchesKeywords

            scope?.launch {
                try {
                    val childId = dataStore.getChildIdSync() ?: return@launch

                    db.clipboardDao().insert(
                        ClipboardEntity(
                            childId = childId,
                            content = text,
                            sourceApp = "clipboard",
                            isFlagged = isFlagged,
                            timestamp = System.currentTimeMillis(),
                            isUploaded = false
                        )
                    )

                    try {
                        supabaseRepo.saveClipboard(text, "clipboard", isFlagged)
                    } catch (e: Exception) {
                        Log.w(TAG, "Firebase write failed, buffered in Room", e)
                    }

                    if (isFlagged) {
                        try {
                            supabaseRepo.createAlert(
                                type = "sensitive_clipboard",
                                severity = "warning",
                                title = "Sensitive Clipboard Content",
                                description = "Flagged clipboard content: ${text.take(50)}...",
                                sourceApp = "clipboard"
                            )
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to create Firebase alert", e)
                        }
                    }

                    Log.d(TAG, "Clipboard saved: ${text.take(50)}... (flagged: $isFlagged)")
                } catch (e: Exception) {
                    Log.e(TAG, "Error saving clipboard", e)
                    FirebaseCrashlytics.getInstance().recordException(e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error processing clipboard", e)
        }
    }

    private fun containsSensitiveData(text: String): Boolean {
        val creditCardPattern = Regex("\\b\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}\\b")
        val passwordPatterns = listOf(
            Regex("(?i)password\\s*[:=]\\s*\\S+"),
            Regex("(?i)pass\\s*[:=]\\s*\\S+"),
            Regex("(?i)pwd\\s*[:=]\\s*\\S+")
        )

        return creditCardPattern.containsMatchIn(text) ||
                passwordPatterns.any { it.containsMatchIn(text) }
    }

    fun stop() {
        clipboardListener?.let { clipboardManager?.removePrimaryClipChangedListener(it) }
        clipboardListener = null
        scope?.cancel()
        scope = null
    }

    companion object {
        private const val TAG = "ClipboardMonitor"
    }
}
