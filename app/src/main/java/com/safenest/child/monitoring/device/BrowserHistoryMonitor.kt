package com.safenest.child.monitoring.device

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.WebHistoryEntity
import com.safenest.child.core.firebase.FirebaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BrowserHistoryMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseRepo: FirebaseRepository,
    private val db: SafeNestDatabase,
    private val dataStore: DataStoreManager
) {
    private val CHROME_BOOKMARKS_URI = Uri.parse("content://com.android.chrome.browser/bookmarks")

    fun start(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            try {
                readChromeHistory()
            } catch (e: SecurityException) {
                Log.w(TAG, "Chrome history content provider is restricted. Relying on Accessibility Service URLs.")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to read Chrome history database", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    private suspend fun readChromeHistory() {
        val contentResolver = context.contentResolver
        val projection = arrayOf("url", "title", "date", "visits")
        val cursor: Cursor? = contentResolver.query(
            CHROME_BOOKMARKS_URI,
            projection,
            "bookmark = 0",
            null,
            "date DESC LIMIT 50"
        )

        val childId = dataStore.getChildIdSync() ?: return

        cursor?.use { c ->
            val urlIdx = c.getColumnIndex("url")
            val titleIdx = c.getColumnIndex("title")
            val dateIdx = c.getColumnIndex("date")

            var count = 0
            while (c.moveToNext()) {
                val url = if (urlIdx >= 0) c.getString(urlIdx) else ""
                val title = if (titleIdx >= 0) c.getString(titleIdx) else ""
                val date = if (dateIdx >= 0) c.getLong(dateIdx) else System.currentTimeMillis()

                if (url.isNotBlank()) {
                    val domain = Uri.parse(url).host ?: ""
                    db.webHistoryDao().insert(
                        WebHistoryEntity(
                            childId = childId,
                            url = url,
                            domain = domain,
                            title = title,
                            isBlocked = false,
                            browser = "chrome",
                            timestamp = date
                        )
                    )
                    count++
                }
            }
            Log.d(TAG, "Successfully read and buffered $count Chrome history items.")
        }
    }

    companion object {
        private const val TAG = "BrowserHistoryMonitor"
    }
}
