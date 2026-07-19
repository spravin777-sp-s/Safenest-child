package com.safenest.child.core.supabase

import kotlinx.serialization.Serializable

@Serializable
data class Child(
    val id: String = "",
    val name: String = "",
    val age: Int = 0,
    val avatar: String = "",
    val deviceId: String = "",
    val deviceModel: String = "",
    val androidVersion: String = "",
    val phoneNumber: String = "",
    val monitoringActive: Boolean = false,
    val agentVersion: String = ""
)

@Serializable
data class ChildStatus(
    val online: Boolean = false,
    val lastSeen: Long = 0L,
    val batteryLevel: Int = 0,
    val batteryCharging: Boolean = false,
    val networkType: String = "",
    val wifiName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracy: Double = 0.0,
    val speed: Double = 0.0,
    val locationUpdatedAt: Long = 0L,
    val currentApp: String = "",
    val screenOn: Boolean = false,
    val lastSync: Long = 0L
)

@Serializable
data class SosEvent(
    val id: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val audioUrl: String = "",
    val timestamp: Long = 0L,
    val resolvedAt: Long? = null
)

@Serializable
data class DeviceEvent(
    val id: String = "",
    val type: String = "",
    val detail: String = "", // JSON stringified for simplicity, or we can use JsonElement
    val timestamp: Long = 0L
)

@Serializable
data class Command(
    val id: String = "",
    val type: String = "",
    val status: String = "",
    val createdAt: Long = 0L,
    val receivedAt: Long? = null,
    val executingAt: Long? = null,
    val completedAt: Long? = null,
    val result: String? = null // JSON string
)

@Serializable
data class LocationPoint(
    val id: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val accuracy: Float = 0f,
    val speed: Float = 0f,
    val altitude: Double = 0.0,
    val address: String = "",
    val placeName: String = "",
    val zoneName: String = "",
    val networkType: String = "",
    val wifiName: String = "",
    val timestamp: Long = 0L
)

@Serializable
data class MediaCapture(
    val id: String = "",
    val type: String = "",
    val storageUrl: String = "",
    val thumbnailUrl: String = "",
    val fileSize: Long = 0L,
    val durationSeconds: Int = 0,
    val triggeredBy: String = "",
    val timestamp: Long = 0L
)

@Serializable
data class MonitoringRecord(
    val recordId: String = "",
    val childId: String = "",
    val type: String = "ambient_sound",
    val scheduledAt: Long = 0L,
    val startedAt: Long = 0L,
    val endedAt: Long = 0L,
    val durationMs: Long = 0L,
    val fileUrl: String = "",
    val fileSize: Long = 0L,
    val status: String = "PENDING",
    val errorMessage: String = "",
    val peakDecibels: Float = 0f,
    val avgDecibels: Float = 0f,
    val cameraMode: String = "",
    val resolution: String = "",
    val frameCount: Int = 0,
    val fps: Int = 0
)

@Serializable
data class MessageRecord(
    val id: String = "",
    val platform: String = "",
    val direction: String = "",
    val contactName: String = "",
    val contactId: String = "",
    val isKnownContact: Boolean = false,
    val messageText: String = "",
    val mediaType: String = "",
    val mediaUrl: String = "",
    val aiFlags: String = "",
    val isRead: Boolean = false,
    val timestamp: Long = 0L
)

@Serializable
data class SessionRecord(
    val id: String = "",
    val packageName: String = "",
    val appName: String = "",
    val appIconUrl: String = "",
    val category: String = "",
    val startTime: Long = 0L,
    val endTime: Long = 0L,
    val durationSeconds: Long = 0L,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = ""
)

@Serializable
data class CallRecord(
    val id: String = "",
    val contactName: String = "",
    val contactNumber: String = "",
    val isKnownContact: Boolean = false,
    val direction: String = "",
    val durationSeconds: Long = 0L,
    val platform: String = "",
    val recordingUrl: String = "",
    val startTime: Long = 0L,
    val endTime: Long = 0L
)

@Serializable
data class WebHistoryRecord(
    val id: String = "",
    val url: String = "",
    val domain: String = "",
    val title: String = "",
    val category: String = "",
    val isBlocked: Boolean = false,
    val browser: String = "",
    val timestamp: Long = 0L,
    val visitCount: Int = 1,
    val totalTimeSeconds: Long = 0L
)

@Serializable
data class SearchRecord(
    val id: String = "",
    val query: String = "",
    val platform: String = "",
    val isFlagged: Boolean = false,
    val flagReason: String = "",
    val timestamp: Long = 0L
)

@Serializable
data class ClipboardRecord(
    val id: String = "",
    val content: String = "",
    val sourceApp: String = "",
    val isFlagged: Boolean = false,
    val timestamp: Long = 0L
)

@Serializable
data class Alert(
    val id: String = "",
    val type: String = "",
    val severity: String = "",
    val title: String = "",
    val description: String = "",
    val sourceApp: String = "",
    val sourceData: String = "",
    val isRead: Boolean = false,
    val isDismissed: Boolean = false,
    val timestamp: Long = 0L
)

@Serializable
data class KeywordHit(
    val id: String = "",
    val keyword: String = "",
    val category: String = "",
    val context: String = "",
    val sourceApp: String = "",
    val contactName: String = "",
    val severity: String = "",
    val timestamp: Long = 0L
)

@Serializable
data class ChatMessage(
    val id: String = "",
    val senderId: String = "",
    val senderRole: String = "",
    val text: String = "",
    val type: String = "",
    val timestamp: Long = 0L
)

@Serializable
data class GeofenceEvent(
    val id: String = "",
    val zoneId: String = "",
    val zoneName: String = "",
    val type: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Long = 0L
)

@Serializable
data class DailyReport(
    val id: String = "",
    val date: String = "",
    val wellnessScore: Int = 0,
    val totalScreenSeconds: Int = 0,
    val totalMessages: Int = 0,
    val totalCalls: Int = 0,
    val totalAlerts: Int = 0,
    val locationsVisited: Int = 0,
    val sitesVisited: Int = 0,
    val aiSummary: String = "",
    val recommendations: String = "" // JSON string
)
