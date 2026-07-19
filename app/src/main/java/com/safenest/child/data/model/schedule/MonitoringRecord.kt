package com.safenest.child.data.model.schedule

data class MonitoringRecord(
    val recordId: String = "",
    val childId: String = "",
    val type: MonitoringType = MonitoringType.AMBIENT_SOUND,
    val scheduledAt: Long = 0L,
    val startedAt: Long = 0L,
    val endedAt: Long = 0L,
    val durationMs: Long = 0L,
    val fileUrl: String = "",
    val fileSize: Long = 0L,
    val status: RecordStatus = RecordStatus.PENDING,
    val errorMessage: String = "",
    val peakDecibels: Float = 0f,
    val avgDecibels: Float = 0f,
    val cameraMode: String = "",
    val resolution: String = "",
    val frameCount: Int = 0,
    val fps: Int = 0
)

enum class RecordStatus { PENDING, RECORDING, UPLOADING, COMPLETED, FAILED, SKIPPED }
