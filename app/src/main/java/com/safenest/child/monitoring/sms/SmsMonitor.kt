package com.safenest.child.monitoring.sms

import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import android.provider.Telephony
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.gson.Gson
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.MessageEntity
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
class SmsMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository,
    private val db: SafeNestDatabase,
    private val dataStore: DataStoreManager,
    private val keywordDetector: KeywordDetector
) {
    private var contentObserver: ContentObserver? = null
    private var lastMessageId = 0L
    private var scope: CoroutineScope? = null

    fun start() {
        Log.d(TAG, "Starting SMS Monitor...")
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        lastMessageId = getLastMessageId()

        contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                super.onChange(selfChange, uri)
                processNewMessages()
            }
        }

        context.contentResolver.registerContentObserver(
            Telephony.Sms.CONTENT_URI,
            true,
            contentObserver!!
        )
    }

    private fun processNewMessages() {
        val cursor: Cursor? = context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            null,
            "${Telephony.Sms._ID} > ?",
            arrayOf(lastMessageId.toString()),
            "${Telephony.Sms._ID} ASC"
        )

        cursor?.use {
            while (it.moveToNext()) {
                val id = it.getLong(it.getColumnIndexOrThrow(Telephony.Sms._ID))
                val address = it.getString(it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)) ?: ""
                val body = it.getString(it.getColumnIndexOrThrow(Telephony.Sms.BODY)) ?: ""
                val date = it.getLong(it.getColumnIndexOrThrow(Telephony.Sms.DATE))
                val type = it.getInt(it.getColumnIndexOrThrow(Telephony.Sms.TYPE))

                if (id > lastMessageId) {
                    lastMessageId = id
                    saveSmsMessage(address, body, date, type)
                }
            }
        }
    }

    private fun saveSmsMessage(address: String, body: String, date: Long, type: Int) {
        scope?.launch {
            try {
                val childId = dataStore.getChildIdSync() ?: return@launch
                val direction = if (type == Telephony.Sms.MESSAGE_TYPE_SENT) "sent" else "received"

                val contactName = resolveContactName(address)
                val isKnown = contactName != address
                val flags = keywordDetector.analyzeTextReturnFlags(body)
                val flagsJson = Gson().toJson(flags)
                if (SupabaseRepository.isDuplicate("sms", address, body, direction)) return@launch

                db.messageDao().insert(
                    MessageEntity(
                        childId = childId,
                        platform = "sms",
                        direction = direction,
                        contactName = contactName,
                        contactId = address,
                        isKnownContact = isKnown,
                        messageText = body,
                        aiFlags = flagsJson,
                        timestamp = date,
                        isUploaded = false
                    )
                )

                try {
                    supabaseRepo.saveMessage(
                        mapOf(
                            "platform" to "sms",
                            "direction" to direction,
                            "contactName" to contactName,
                            "contactId" to address,
                            "isKnownContact" to isKnown,
                            "messageText" to body,
                            "aiFlags" to flagsJson,
                            "timestamp" to date
                        )
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "Firebase write failed, buffered in Room", e)
                }

                // Raise parent alert if critical keyword found
                if (flags.any { it.severity == "critical" }) {
                    try {
                        supabaseRepo.createAlert(
                            type = "keyword_detected",
                            severity = "critical",
                            title = "Critical keyword in SMS",
                            description = "From $contactName: ${body.take(100)}",
                            sourceApp = "sms",
                            sourceData = mapOf(
                                "keyword" to (flags.firstOrNull()?.keyword ?: ""),
                                "contactName" to contactName,
                                "contactId" to address
                            )
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to create Firebase alert", e)
                    }
                }

                // Sync contact info to Firestore contacts list
                try {
                    supabaseRepo.upsertContact(contactName, address, isKnown, "sms")
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to upsert contact in Firebase", e)
                }

                Log.d(TAG, "SMS saved: $direction from $contactName")
            } catch (e: Exception) {
                Log.e(TAG, "Error saving SMS", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    private fun resolveContactName(phoneNumber: String): String {
        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_CONTACTS)
            != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return phoneNumber
        }
        return try {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(phoneNumber)
            )
            val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)
            val cursor = context.contentResolver.query(uri, projection, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    it.getString(0) ?: phoneNumber
                } else phoneNumber
            } ?: phoneNumber
        } catch (e: Exception) {
            phoneNumber
        }
    }

    private fun getLastMessageId(): Long {
        var maxId = 0L
        val cursor = context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(Telephony.Sms._ID),
            null,
            null,
            "${Telephony.Sms._ID} DESC"
        )
        cursor?.use {
            if (it.moveToFirst()) {
                maxId = it.getLong(it.getColumnIndexOrThrow(Telephony.Sms._ID))
            }
        }
        return maxId
    }

    fun stop() {
        contentObserver?.let {
            context.contentResolver.unregisterContentObserver(it)
        }
        contentObserver = null
        scope?.cancel()
        scope = null
    }

    companion object {
        private const val TAG = "SmsMonitor"
    }
}
