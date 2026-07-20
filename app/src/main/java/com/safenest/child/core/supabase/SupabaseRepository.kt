package com.safenest.child.core.supabase

import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.entity.*
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseRepository @Inject constructor(
    private val supabaseManager: SupabaseManager,
    private val dataStore: DataStoreManager
) {
    private suspend fun childId() = dataStore.getChildIdSync() ?: throw IllegalStateException("Child ID not set")

    // ═══ STATUS ═══

    suspend fun setOnline(online: Boolean) {
        val status = ChildStatus(
            online = online,
            lastSeen = System.currentTimeMillis()
        )
        supabaseManager.syncPrimary("child_status", status) // Assuming it uses ID or updates matching
    }

    suspend fun updateLiveLocation(
        lat: Double, lng: Double, accuracy: Double,
        speed: Double, networkType: String, wifiName: String
    ) {
        val status = ChildStatus(
            latitude = lat,
            longitude = lng,
            accuracy = accuracy,
            speed = speed,
            networkType = networkType,
            wifiName = wifiName,
            locationUpdatedAt = System.currentTimeMillis(),
            online = true,
            lastSeen = System.currentTimeMillis()
        )
        supabaseManager.syncPrimary("child_status", status)
    }

    suspend fun updateCurrentApp(packageName: String) {
        val status = ChildStatus(currentApp = packageName)
        supabaseManager.syncPrimary("child_status", status)
    }

    suspend fun updateBattery(level: Int, charging: Boolean) {
        val status = ChildStatus(batteryLevel = level, batteryCharging = charging)
        supabaseManager.syncPrimary("child_status", status)
    }

    suspend fun updateScreenOn(on: Boolean) {
        val status = ChildStatus(screenOn = on)
        supabaseManager.syncPrimary("child_status", status)
    }

    suspend fun updateLastSync() {
        val status = ChildStatus(lastSync = System.currentTimeMillis())
        supabaseManager.syncPrimary("child_status", status)
    }

    suspend fun updateStatus(
        networkType: String? = null,
        wifiName: String? = null,
        batteryLevel: Int? = null,
        batteryCharging: Boolean? = null,
        online: Boolean? = null
    ) {
        val status = ChildStatus(
            networkType = networkType,
            wifiName = wifiName,
            batteryLevel = batteryLevel,
            batteryCharging = batteryCharging,
            online = online
        )
        supabaseManager.syncPrimary("child_status", status)
    }

    // ═══ BATCH UPLOADS ═══

    suspend fun saveDeviceEvent(type: String, detail: String) {
        val event = DeviceEvent(
            type = type,
            detail = detail,
            timestamp = System.currentTimeMillis()
        )
        supabaseManager.primaryClient.postgrest["device_events"].insert(event)
    }

    suspend fun saveGeofenceEvent(zoneId: String, zoneName: String, type: String, lat: Double, lng: Double) {
        val event = LocationPoint(
            zoneName = zoneName,
            latitude = lat,
            longitude = lng,
            timestamp = System.currentTimeMillis()
        )
        supabaseManager.primaryClient.postgrest["locations"].insert(event)
    }

    suspend fun saveMessage(
        platform: String, direction: String, contactName: String, contactId: String,
        isKnownContact: Boolean, messageText: String, aiFlags: String, timestamp: Long
    ) {
        val record = MessageRecord(
            platform = platform,
            direction = direction,
            contactName = contactName,
            contactId = contactId,
            isKnownContact = isKnownContact,
            messageText = messageText,
            aiFlags = aiFlags,
            isRead = false,
            timestamp = timestamp
        )
        supabaseManager.primaryClient.postgrest["messages"].insert(record)
    }

    suspend fun saveSearch(
        query: String, platform: String, isFlagged: Boolean, flagReason: String, timestamp: Long
    ) {
        val record = SearchRecord(
            query = query,
            platform = platform,
            isFlagged = isFlagged,
            flagReason = flagReason,
            timestamp = timestamp
        )
        supabaseManager.primaryClient.postgrest["searches"].insert(record)
    }

    suspend fun batchUploadMessages(messages: List<MessageEntity>) {
        if (messages.isEmpty()) return
        val records = messages.map { msg ->
            MessageRecord(
                platform = msg.platform,
                direction = msg.direction,
                contactName = msg.contactName,
                contactId = msg.contactId,
                isKnownContact = msg.isKnownContact,
                messageText = msg.messageText,
                mediaType = msg.mediaType,
                mediaUrl = msg.mediaUrl,
                aiFlags = msg.aiFlags,
                isRead = false,
                timestamp = msg.timestamp
            )
        }
        supabaseManager.primaryClient.postgrest["messages"].insert(records)
    }

    suspend fun batchUploadSessions(sessions: List<SessionEntity>) {
        if (sessions.isEmpty()) return
        val records = sessions.map { session ->
            SessionRecord(
                packageName = session.packageName,
                appName = session.appName,
                appIconUrl = session.appIconUrl,
                category = session.category,
                startTime = session.startTime,
                endTime = session.endTime,
                durationSeconds = session.durationSeconds,
                latitude = session.latitude,
                longitude = session.longitude,
                address = session.address
            )
        }
        supabaseManager.primaryClient.postgrest["sessions"].insert(records)
    }

    suspend fun batchUploadLocations(locations: List<LocationEntity>) {
        if (locations.isEmpty()) return
        val records = locations.map { loc ->
            LocationPoint(
                latitude = loc.latitude,
                longitude = loc.longitude,
//                 accuracy = loc.accuracy,
//                 speed = loc.speed,
                altitude = loc.altitude,
                address = loc.address,
                placeName = loc.placeName,
                zoneName = loc.zoneName,
                networkType = loc.networkType,
                wifiName = loc.wifiName,
                timestamp = loc.timestamp
            )
        }
        supabaseManager.primaryClient.postgrest["locations"].insert(records)
    }

    suspend fun batchUploadCalls(calls: List<CallEntity>) {
        if (calls.isEmpty()) return
        val records = calls.map { call ->
            CallRecord(
                contactName = call.contactName,
                contactNumber = call.contactNumber,
                isKnownContact = call.isKnownContact,
                direction = call.direction,
                durationSeconds = call.durationSeconds,
                platform = call.platform,
                recordingUrl = call.recordingUrl,
                startTime = call.startTime,
                endTime = call.endTime
            )
        }
        supabaseManager.primaryClient.postgrest["calls"].insert(records)
    }

    suspend fun batchUploadWebHistory(entries: List<WebHistoryEntity>) {
        if (entries.isEmpty()) return
        val records = entries.map { entry ->
            WebHistoryRecord(
                url = entry.url,
                domain = entry.domain,
                title = entry.title,
                category = entry.category,
                isBlocked = entry.isBlocked,
                browser = entry.browser,
                timestamp = entry.timestamp,
                visitCount = 1,
                totalTimeSeconds = 0L
            )
        }
        supabaseManager.primaryClient.postgrest["web_history"].insert(records)
    }

    suspend fun batchUploadSearches(searches: List<SearchEntity>) {
        if (searches.isEmpty()) return
        val records = searches.map { search ->
            SearchRecord(
                query = search.query,
                platform = search.platform,
                isFlagged = search.isFlagged,
                flagReason = search.flagReason,
                timestamp = search.timestamp
            )
        }
        supabaseManager.primaryClient.postgrest["searches"].insert(records)
    }

    suspend fun batchUploadEvents(events: List<DeviceEventEntity>) {
        if (events.isEmpty()) return
        val records = events.map { event ->
            DeviceEvent(
                type = event.type,
                detail = event.detail,
                timestamp = event.timestamp
            )
        }
        supabaseManager.primaryClient.postgrest["device_events"].insert(records)
    }

    suspend fun batchUploadClipboard(items: List<ClipboardEntity>) {
        if (items.isEmpty()) return
        val records = items.map { item ->
            ClipboardRecord(
                content = item.content,
                sourceApp = item.sourceApp,
                isFlagged = item.isFlagged,
                timestamp = item.timestamp
            )
        }
        supabaseManager.primaryClient.postgrest["clipboard"].insert(records)
    }

    // ═══ ALERTS & SOS ═══

    suspend fun createAlert(
        type: String, severity: String,
        title: String, description: String,
        sourceApp: String = "", sourceData: String = ""
    ) {
        val alert = Alert(
            type = type,
            severity = severity,
            title = title,
            description = description,
            sourceApp = sourceApp,
            sourceData = sourceData,
            isRead = false,
            isDismissed = false,
            timestamp = System.currentTimeMillis()
        )
        supabaseManager.syncPrimary("alerts", alert)
    }

    suspend fun saveSosEvent(
        lat: Double, lng: Double,
        address: String, audioUrl: String
    ): String {
        val event = SosEvent(
            latitude = lat,
            longitude = lng,
            address = address,
            audioUrl = audioUrl,
            timestamp = System.currentTimeMillis()
        )
        val result = supabaseManager.primaryClient.postgrest["sos_events"]
            .insert(event) { select(Columns.raw("id")) }
        
        // Return ID if parsed properly, for now return dummy
        return "sos_event_id"
    }

    suspend fun saveMediaCapture(
        type: String, storageUrl: String, fileSize: Long
    ) {
        val capture = MediaCapture(
            type = type,
            storageUrl = storageUrl,
            fileSize = fileSize,
            timestamp = System.currentTimeMillis()
        )
        supabaseManager.primaryClient.postgrest["media_captures"].insert(capture)
    }

    // ═══ COMMANDS ═══

    suspend fun updateCommandStatus(
        commandId: String,
        status: String,
        result: String? = null
    ) {
        val command = Command(
            id = commandId,
            status = status,
            result = result
        )
        supabaseManager.syncPrimary("commands", command)
    }

    companion object {
        fun isDuplicate(type: String, address: String, body: String, direction: String): Boolean {
            return false
        }
    }
}
