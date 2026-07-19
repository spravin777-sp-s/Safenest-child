package com.safenest.child.data.repository.schedule

import com.google.firebase.firestore.DocumentSnapshot
import com.safenest.child.data.model.schedule.*

fun DocumentSnapshot.toMonitoringSchedule(): MonitoringSchedule? {
    if (!exists()) return null
    return MonitoringSchedule(
        childId = getString("childId") ?: "",
        type = try { MonitoringType.valueOf(getString("type") ?: "AMBIENT_SOUND") } catch (e: Exception) { MonitoringType.AMBIENT_SOUND },
        enabled = getBoolean("enabled") ?: false,
        dayPattern = try { DayPattern.valueOf(getString("dayPattern") ?: "EVERY_DAY") } catch (e: Exception) { DayPattern.EVERY_DAY },
        customDays = (get("customDays") as? List<Long>)?.map { it.toInt() }?.toSet() ?: emptySet(),
        startHour = getLong("startHour")?.toInt() ?: 18,
        startMinute = getLong("startMinute")?.toInt() ?: 0,
        endHour = getLong("endHour")?.toInt() ?: 7,
        endMinute = getLong("endMinute")?.toInt() ?: 0,
        frequencyOption = try { FrequencyOption.valueOf(getString("frequencyOption") ?: "EVERY_30_MIN") } catch (e: Exception) { FrequencyOption.EVERY_30_MIN },
        customIntervalMinutes = getLong("customIntervalMinutes")?.toInt() ?: 30,
        durationSeconds = getLong("durationSeconds")?.toInt() ?: 30,
        updatedAt = getLong("updatedAt") ?: 0L,
        updatedBy = getString("updatedBy") ?: "",
        cameraMode = getString("cameraMode") ?: "DUAL",
        resolution = getString("resolution") ?: "720p"
    )
}

fun MonitoringSchedule.toMap(): Map<String, Any> = mapOf(
    "childId" to childId,
    "type" to type.name,
    "enabled" to enabled,
    "dayPattern" to dayPattern.name,
    "customDays" to customDays.toList(),
    "startHour" to startHour,
    "startMinute" to startMinute,
    "endHour" to endHour,
    "endMinute" to endMinute,
    "frequencyOption" to frequencyOption.name,
    "customIntervalMinutes" to customIntervalMinutes,
    "durationSeconds" to durationSeconds,
    "intervalMinutes" to intervalMinutes,
    "updatedAt" to updatedAt,
    "updatedBy" to updatedBy,
    "cameraMode" to cameraMode,
    "resolution" to resolution
)

fun DocumentSnapshot.toMonitoringRecord(): MonitoringRecord? {
    if (!exists()) return null
    return MonitoringRecord(
        recordId = getString("recordId") ?: id,
        childId = getString("childId") ?: "",
        type = try { MonitoringType.valueOf(getString("type") ?: "AMBIENT_SOUND") } catch (e: Exception) { MonitoringType.AMBIENT_SOUND },
        scheduledAt = getLong("scheduledAt") ?: 0L,
        startedAt = getLong("startedAt") ?: 0L,
        endedAt = getLong("endedAt") ?: 0L,
        durationMs = getLong("durationMs") ?: 0L,
        fileUrl = getString("fileUrl") ?: "",
        fileSize = getLong("fileSize") ?: 0L,
        status = try { RecordStatus.valueOf(getString("status") ?: "PENDING") } catch (e: Exception) { RecordStatus.PENDING },
        errorMessage = getString("errorMessage") ?: "",
        peakDecibels = getDouble("peakDecibels")?.toFloat() ?: 0f,
        avgDecibels = getDouble("avgDecibels")?.toFloat() ?: 0f,
        cameraMode = getString("cameraMode") ?: "",
        resolution = getString("resolution") ?: "",
        frameCount = getLong("frameCount")?.toInt() ?: 0,
        fps = getLong("fps")?.toInt() ?: 0
    )
}

fun MonitoringRecord.toMap(): Map<String, Any> = mapOf(
    "recordId" to recordId,
    "childId" to childId,
    "type" to type.name,
    "scheduledAt" to scheduledAt,
    "startedAt" to startedAt,
    "endedAt" to endedAt,
    "durationMs" to durationMs,
    "fileUrl" to fileUrl,
    "fileSize" to fileSize,
    "status" to status.name,
    "errorMessage" to errorMessage,
    "peakDecibels" to peakDecibels,
    "avgDecibels" to avgDecibels,
    "cameraMode" to cameraMode,
    "resolution" to resolution,
    "frameCount" to frameCount,
    "fps" to fps
)
