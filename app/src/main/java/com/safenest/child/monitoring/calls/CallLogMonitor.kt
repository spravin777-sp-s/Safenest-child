package com.safenest.child.monitoring.calls

import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.CallEntity
import com.safenest.child.core.firebase.FirebaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallLogMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseRepo: FirebaseRepository,
    private val db: SafeNestDatabase,
    private val dataStore: DataStoreManager
) {
    private var contentObserver: ContentObserver? = null
    private var lastCallId = 0L
    private var scope: CoroutineScope? = null

    fun start() {
        Log.d(TAG, "Starting Call Log Monitor...")
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        lastCallId = getLastCallId()

        contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                super.onChange(selfChange, uri)
                processNewCalls()
            }
        }

        context.contentResolver.registerContentObserver(
            CallLog.Calls.CONTENT_URI,
            true,
            contentObserver!!
        )
    }

    private fun processNewCalls() {
        val cursor: Cursor? = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            null,
            "${CallLog.Calls._ID} > ?",
            arrayOf(lastCallId.toString()),
            "${CallLog.Calls._ID} ASC"
        )

        cursor?.use {
            while (it.moveToNext()) {
                val id = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls._ID))
                val number = it.getString(it.getColumnIndexOrThrow(CallLog.Calls.NUMBER)) ?: ""
                val name = it.getString(it.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)) ?: number
                val type = it.getInt(it.getColumnIndexOrThrow(CallLog.Calls.TYPE))
                val duration = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DURATION))
                val date = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DATE))
                
                // Determine platform from PHONE_ACCOUNT_COMPONENT_NAME
                var platform = "phone"
                val componentIdx = it.getColumnIndex("subscription_component_name") // CallLog.Calls.PHONE_ACCOUNT_COMPONENT_NAME
                if (componentIdx != -1) {
                    val componentName = it.getString(componentIdx)
                    if (componentName != null) {
                        if (componentName.contains("whatsapp", ignoreCase = true)) {
                            platform = "whatsapp"
                        } else if (componentName.contains("telegram", ignoreCase = true)) {
                            platform = "telegram"
                        } else if (componentName.contains("messenger", ignoreCase = true)) {
                            platform = "messenger"
                        } else if (componentName.contains("viber", ignoreCase = true)) {
                            platform = "viber"
                        }
                    }
                }

                if (id > lastCallId) {
                    lastCallId = id
                    saveCallLog(name, number, type, duration, date, platform)
                }
            }
        }
    }

    private fun saveCallLog(name: String, number: String, type: Int, duration: Long, date: Long, platform: String = "phone") {
        scope?.launch {
            try {
                val childId = dataStore.getChildIdSync() ?: return@launch
                val direction = when (type) {
                    CallLog.Calls.INCOMING_TYPE -> "incoming"
                    CallLog.Calls.OUTGOING_TYPE -> "outgoing"
                    CallLog.Calls.MISSED_TYPE -> "missed"
                    else -> "unknown"
                }

                val isKnownContact = name != number

                db.callDao().insert(
                    CallEntity(
                        childId = childId,
                        contactName = name,
                        contactNumber = number,
                        isKnownContact = isKnownContact,
                        direction = direction,
                        durationSeconds = duration,
                        platform = platform,
                        startTime = date,
                        endTime = date + (duration * 1000),
                        isUploaded = false
                    )
                )

                try {
                    firebaseRepo.saveCall(
                        mapOf(
                            "contactName" to name,
                            "contactNumber" to number,
                            "isKnownContact" to isKnownContact,
                            "direction" to direction,
                            "durationSeconds" to duration,
                            "startTime" to date,
                            "endTime" to date + (duration * 1000)
                        )
                    )
                } catch (e: Exception) {
                    Log.w(TAG, "Firebase write failed, buffered in Room", e)
                }

                // Alert for unknown incoming callers
                if (!isKnownContact && direction == "incoming") {
                    try {
                        val previousCalls = db.callDao().getCallsByNumber(number)
                        val callCount = previousCalls.size + 1
                        val totalDuration = previousCalls.sumOf { it.durationSeconds } + duration
                        if (callCount >= 3) {
                            firebaseRepo.createAlert(
                                type = "unknown_caller",
                                severity = "warning",
                                title = "Repeated Unknown Caller",
                                description = "Repeated incoming calls ($callCount calls) from unknown number: $number",
                                sourceApp = "phone",
                                sourceData = mapOf(
                                    "number" to number,
                                    "callCount" to callCount,
                                    "totalDuration" to totalDuration
                                )
                            )
                        } else {
                            firebaseRepo.createAlert(
                                type = "unknown_caller",
                                severity = "info",
                                title = "Unknown Caller",
                                description = "Incoming call from unknown number: $number",
                                sourceApp = "phone",
                                sourceData = mapOf(
                                    "number" to number,
                                    "callCount" to callCount,
                                    "totalDuration" to totalDuration
                                )
                            )
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to create Firebase alert", e)
                    }
                }

                // Upsert caller to Firebase contacts list
                try {
                    firebaseRepo.upsertContact(name, number, isKnownContact, "phone")
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to upsert caller contact", e)
                }

                Log.d(TAG, "Call saved: $direction with $name")
            } catch (e: Exception) {
                Log.e(TAG, "Error saving call", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    private fun getLastCallId(): Long {
        var maxId = 0L
        val cursor = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            arrayOf(CallLog.Calls._ID),
            null,
            null,
            "${CallLog.Calls._ID} DESC"
        )
        cursor?.use {
            if (it.moveToFirst()) {
                maxId = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls._ID))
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
        private const val TAG = "CallLogMonitor"
    }
}
