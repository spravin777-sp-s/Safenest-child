package com.safenest.child.core.services

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.MessageEntity
import com.safenest.child.core.data.local.entity.SearchEntity
import com.safenest.child.core.data.local.entity.WebHistoryEntity
import com.safenest.child.core.enforcement.KeywordDetector
import com.safenest.child.core.enforcement.RulesManager
import com.safenest.child.core.supabase.SupabaseRepository
import com.safenest.child.monitoring.search.SearchMonitor
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.net.URLDecoder
import javax.inject.Inject

@AndroidEntryPoint
class SafeNestAccessibilityService : AccessibilityService() {

    @Inject lateinit var supabaseRepo: SupabaseRepository
    @Inject lateinit var db: SafeNestDatabase
    @Inject lateinit var dataStore: DataStoreManager
    @Inject lateinit var keywordDetector: KeywordDetector
    @Inject lateinit var rulesManager: RulesManager
    @Inject lateinit var searchMonitor: SearchMonitor

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val handler = Handler(Looper.getMainLooper())
    private var lastWhatsAppMsg = ""
    private var lastBrowserUrl = ""

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val packageName = event.packageName?.toString() ?: return
        val eventType = event.eventType

        if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            rulesManager.checkAndEnforce(packageName)
        }

        when {
            packageName == "com.android.settings" -> handleSettingsTamper(event)
            packageName.contains("whatsapp") -> handleWhatsApp(event)
            packageName.contains("telegram") -> handleTelegram(event)
            packageName.contains("instagram") -> handleInstagram(event)
            packageName.contains("messenger") || packageName.contains("facebook.orca") -> handleMessenger(event)
            packageName.contains("twitter") || packageName.contains("x.") -> handleTwitter(event)
            packageName.contains("snapchat") -> handleSnapchat(event)
            packageName.contains("tiktok") || packageName.contains("musically") -> handleTikTok(event)
            packageName.contains("discord") -> handleDiscord(event)
            packageName.contains("chrome") -> handleBrowser(event, packageName)
            packageName.contains("firefox") -> handleBrowser(event, packageName)
            packageName.contains("sbrowser") || packageName.contains("samsung") -> handleBrowser(event, packageName)
        }
    }

    private fun handleSettingsTamper(event: AccessibilityEvent) {
        val root = rootInActiveWindow ?: return
        val text = event.text.joinToString(" ").lowercase()
        
        // Check if looking at SafeNest app info or trying to uninstall
        val isSafeNestAppInfo = text.contains("safenest")
        val isTryingToUninstall = text.contains("uninstall") || text.contains("force stop") || text.contains("deactivate")
        
        if (isSafeNestAppInfo && isTryingToUninstall) {
            Log.w(TAG, "Tampering detected! Blocking uninstallation attempt.")
            
            // Force user to home screen
            performGlobalAction(GLOBAL_ACTION_HOME)
            
            // Log the tamper attempt
            serviceScope.launch {
                try {
                    val childId = dataStore.getChildIdSync() ?: return@launch
                    supabaseRepo.createAlert(
                        type = "agent_tampered",
                        severity = "critical",
                        title = "Tamper Attempt Detected",
                        description = "Child attempted to force stop or uninstall SafeNest.",
                        sourceApp = "system_settings",
//                         sourceData = mapOf("action" to "blocked_uninstallation")
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to log tamper attempt", e)
                }
            }
        }
    }

    private fun handleWhatsApp(event: AccessibilityEvent) {
        try {
            val root = rootInActiveWindow ?: return
            val text = event.text.joinToString(" ")
            if (text.isBlank()) return

            val contactNameNode = root.findAccessibilityNodeInfosByViewId(
                "com.whatsapp:id/conversation_contact_name"
            ).firstOrNull() ?: root.findAccessibilityNodeInfosByViewId(
                "com.whatsapp:id/name"
            ).firstOrNull()

            val contactName = contactNameNode?.text?.toString() ?: ""

            val screenWidth = resources.displayMetrics.widthPixels
            val direction = if (event.text.isNotEmpty()) {
                val node = root.findAccessibilityNodeInfosByText(text).firstOrNull()
                if (node != null) {
                    val bounds = Rect()
                    node.getBoundsInScreen(bounds)
                    if (bounds.centerX() > screenWidth / 2) "sent" else "received"
                } else "received"
            } else "received"

            processMessage(text, "whatsapp", contactName, direction)
        } catch (e: Exception) {
            Log.e(TAG, "WhatsApp handler error", e)
        }
    }

    private fun handleTelegram(event: AccessibilityEvent) {
        val text = event.text.joinToString(" ")
        if (text.isBlank()) return
        processMessage(text, "telegram", "", "received")
    }

    private fun handleInstagram(event: AccessibilityEvent) {
        val text = event.text.joinToString(" ")
        if (text.isBlank()) return
        processMessage(text, "instagram", "", "received")
    }

    private fun handleMessenger(event: AccessibilityEvent) {
        val text = event.text.joinToString(" ")
        if (text.isBlank()) return
        processMessage(text, "messenger", "", "received")
    }

    private fun handleTwitter(event: AccessibilityEvent) {
        val text = event.text.joinToString(" ")
        if (text.isBlank()) return
        processMessage(text, "twitter", "", "received")
    }

    private fun handleSnapchat(event: AccessibilityEvent) {
        val text = event.text.joinToString(" ")
        if (text.isBlank()) return
        processMessage(text, "snapchat", "", "received")
    }

    private fun handleTikTok(event: AccessibilityEvent) {
        val text = event.text.joinToString(" ")
        if (text.isBlank()) return
        processMessage(text, "tiktok", "", "received")
    }

    private fun handleDiscord(event: AccessibilityEvent) {
        val text = event.text.joinToString(" ")
        if (text.isBlank()) return
        processMessage(text, "discord", "", "received")
    }

    private fun handleBrowser(event: AccessibilityEvent, browserPkg: String) {
        try {
            val root = rootInActiveWindow ?: return

            val possibleIds = when {
                browserPkg.contains("chrome") -> listOf("com.android.chrome:id/url_bar", "com.android.chrome:id/search_box_text")
                browserPkg.contains("sbrowser") || browserPkg.contains("samsung") -> listOf("com.sec.android.app.sbrowser:id/location_bar_edit_text")
                browserPkg.contains("firefox") -> listOf("org.mozilla.firefox:id/mozac_browser_toolbar_url_view")
                else -> emptyList()
            }

            var urlNode: android.view.accessibility.AccessibilityNodeInfo? = null
            for (id in possibleIds) {
                urlNode = root.findAccessibilityNodeInfosByViewId(id).firstOrNull()
                if (urlNode?.text != null) break
            }
            
            val url = urlNode?.text?.toString() ?: return
            if (url == lastBrowserUrl || url.isBlank() || url.lowercase().contains("search or type url")) return
            lastBrowserUrl = url

            serviceScope.launch {
                try {
                    val childId = dataStore.getChildIdSync() ?: return@launch

                    // If it contains spaces or has no dots, it's likely a direct search query shown in the URL bar
                    if (url.contains(" ") || (!url.contains(".") && !url.startsWith("http"))) {
                        val flags = keywordDetector.analyzeTextReturnFlags(url)
                        val isFlagged = flags.isNotEmpty()
                        val flagReason = if (isFlagged) flags.joinToString(",") { "${it.category}:${it.keyword}" } else ""
                        
                        db.searchDao().insert(
                            SearchEntity(
                                childId = childId,
                                query = url,
                                platform = "browser_search",
                                isFlagged = isFlagged,
                                flagReason = flagReason,
                                timestamp = System.currentTimeMillis(),
                                isUploaded = false
                            )
                        )
                        try {
//                             supabaseRepo.saveSearch(
                                mapOf(
                                    "query" to url,
                                    "platform" to "browser_search",
                                    "isFlagged" to isFlagged,
                                    "flagReason" to flagReason,
                                    "timestamp" to System.currentTimeMillis()
                                )
                            )
                        } catch (e: Exception) {}
                        
                        if (isFlagged) {
                            supabaseRepo.createAlert(
                                type = "unsafe_search", severity = "warning",
                                title = "Unsafe Search Detected", description = "Search query flagged: \"$url\"", sourceApp = browserPkg
                            )
                        }
                        return@launch
                    }

                    val fullUrl = if (!url.startsWith("http")) "https://$url" else url
                    val domain = Uri.parse(fullUrl).host ?: return@launch

                    val isBlocked = rulesManager.isDomainBlocked(domain)
                    if (isBlocked) {
                        performGlobalAction(GLOBAL_ACTION_BACK)
                        handler.post {
                            android.widget.Toast.makeText(
                                this@SafeNestAccessibilityService, "This website is blocked by your parent",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                        return@launch
                    }

                    db.webHistoryDao().insert(
                        WebHistoryEntity(
                            childId = childId,
                            url = fullUrl,
                            domain = domain,
                            title = "",
                            category = categorizeUrl(domain),
                            isBlocked = false,
                            browser = browserPkg,
                            timestamp = System.currentTimeMillis(),
                            isUploaded = false
                        )
                    )

                    searchMonitor.processUrl(fullUrl, browserPkg)
                } catch (e: Exception) {
                    Log.e(TAG, "Browser handler error", e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Browser handler error", e)
        }
    }

    private fun categorizeUrl(domain: String): String {
        return when {
            domain.contains("youtube") || domain.contains("netflix") || domain.contains("hotstar") -> "entertainment"
            domain.contains("instagram") || domain.contains("facebook") || domain.contains("twitter") || domain.contains("tiktok") -> "social"
            domain.contains("whatsapp") || domain.contains("telegram") || domain.contains("messenger") -> "communication"
            domain.contains("google.com") || domain.contains("bing.com") || domain.contains("duckduckgo.com") -> "search"
            domain.contains("github") || domain.contains("stackoverflow") || domain.contains("developer") -> "development"
            else -> "other"
        }
    }

    private fun processMessage(text: String, platform: String, contactName: String, direction: String) {
        try {
            if (text.isBlank() || text.length < 2) return

//             if (SupabaseRepository.isDuplicate(platform, contactName, text, direction)) return

            serviceScope.launch {
                try {
                    val childId = dataStore.getChildIdSync() ?: return@launch

                    val flags = keywordDetector.analyzeTextReturnFlags(text)
                    val flagsJson = com.google.gson.Gson().toJson(flags)

                    db.messageDao().insert(
                        MessageEntity(
                            childId = childId,
                            platform = platform,
                            direction = direction,
                            contactName = contactName,
                            contactId = contactName,
                            isKnownContact = contactName.isNotEmpty(),
                            messageText = text,
                            aiFlags = flagsJson,
                            timestamp = System.currentTimeMillis(),
                            isUploaded = false
                        )
                    )

                    try {
//                         supabaseRepo.saveMessage(
                            mapOf(
                                "platform" to platform,
                                "direction" to direction,
                                "contactName" to contactName,
                                "contactId" to contactName,
                                "isKnownContact" to contactName.isNotEmpty(),
                                "messageText" to text,
                                "aiFlags" to flagsJson,
                                "timestamp" to System.currentTimeMillis()
                            )
                        )
                    } catch (e: Exception) {
                        Log.w(TAG, "Firebase write failed, buffered in Room", e)
                    }

                    if (flags.any { it.severity == "critical" || it.severity == "high" }) {
                        supabaseRepo.createAlert(
                            type = "keyword_detected",
                            severity = "critical",
                            title = "Keyword detected in $platform",
                            description = "Detected: ${text.take(100)}",
                            sourceApp = platform,
//                             sourceData = mapOf(
                                "keyword" to (flags.firstOrNull()?.keyword ?: ""),
                                "platform" to platform,
                                "contactName" to contactName
                            )
                        )
                    }

                    Log.d(TAG, "Message captured from $platform: ${text.take(50)}...")
                } catch (e: Exception) {
                    Log.e(TAG, "Error processing message", e)
                    FirebaseCrashlytics.getInstance().recordException(e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in accessibility event", e)
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "Accessibility service interrupted")
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.d(TAG, "Accessibility service connected")
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    companion object {
        private const val TAG = "SafeNestAccessibility"
        var instance: SafeNestAccessibilityService? = null
            private set
        private var lastDedupeKey = ""
    }
}
