package com.safenest.child.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val platform: String,
    val direction: String,
    val contactName: String,
    val contactId: String,
    val isKnownContact: Boolean,
    val messageText: String,
    val mediaType: String = "",
    val mediaUrl: String = "",
    val aiFlags: String = "",
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "app_sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val packageName: String,
    val appName: String,
    val appIconUrl: String = "",
    val category: String = "",
    val startTime: Long,
    val endTime: Long,
    val durationSeconds: Long,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val isUploaded: Boolean = false
)

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Double,
    val speed: Double,
    val altitude: Double,
    val address: String = "",
    val placeName: String = "",
    val zoneId: String = "",
    val zoneName: String = "",
    val networkType: String = "",
    val wifiName: String = "",
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "calls")
data class CallEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val contactName: String,
    val contactNumber: String,
    val isKnownContact: Boolean,
    val direction: String,
    val durationSeconds: Long,
    val platform: String = "phone",
    val recordingUrl: String = "",
    val startTime: Long,
    val endTime: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "web_history")
data class WebHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val url: String,
    val domain: String,
    val title: String = "",
    val category: String = "",
    val isBlocked: Boolean,
    val browser: String = "",
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "searches")
data class SearchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val query: String,
    val platform: String,
    val isFlagged: Boolean,
    val flagReason: String = "",
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "device_events")
data class DeviceEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val type: String,
    val detail: String = "",
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "clipboard")
data class ClipboardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val content: String,
    val sourceApp: String,
    val isFlagged: Boolean,
    val timestamp: Long,
    val isUploaded: Boolean = false
)

@Entity(tableName = "media_upload_queue")
data class MediaUploadQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: String,
    val localFilePath: String,
    val folder: String,
    val resourceType: String,
    val uploadedAt: Long? = null,
    val cloudinaryUrl: String? = null,
    val retryCount: Int = 0,
    val isUploaded: Boolean = false
)

