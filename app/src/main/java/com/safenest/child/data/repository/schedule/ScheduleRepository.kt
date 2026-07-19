package com.safenest.child.data.repository.schedule

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.safenest.child.data.model.schedule.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun scheduleRef(childId: String, type: MonitoringType) =
        db.collection("children").document(childId).collection("schedules").document(type.firestoreKey)

    private fun recordsRef(childId: String) =
        db.collection("children").document(childId).collection("records")

    suspend fun saveSchedule(childId: String, schedule: MonitoringSchedule): Result<Unit> {
        return try {
            require(childId.isNotEmpty()) { "childId cannot be empty" }
            if (schedule.dayPattern == DayPattern.CUSTOM) {
                require(schedule.customDays.isNotEmpty()) { "Custom days cannot be empty when day pattern is CUSTOM" }
            }
            val data = schedule.copy(
                childId = childId,
                updatedAt = System.currentTimeMillis(),
                updatedBy = auth.currentUser?.uid ?: ""
            ).toMap()
            scheduleRef(childId, schedule.type).set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSchedule(childId: String, type: MonitoringType): Result<MonitoringSchedule?> {
        return try {
            val doc = scheduleRef(childId, type).get().await()
            Result.success(doc.toMonitoringSchedule())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeSchedule(childId: String, type: MonitoringType): Flow<MonitoringSchedule?> = callbackFlow {
        val listener = scheduleRef(childId, type).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toMonitoringSchedule())
        }
        awaitClose { listener.remove() }
    }

    suspend fun getAllSchedules(childId: String): Result<List<MonitoringSchedule>> {
        return try {
            val results = MonitoringType.values().map { type ->
                db.collection("children").document(childId).collection("schedules").document(type.firestoreKey).get().await()
                    .toMonitoringSchedule() ?: MonitoringSchedule(childId = childId, type = type, enabled = false)
            }
            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveRecord(record: MonitoringRecord): Result<Unit> {
        return try {
            val recordId = if (record.recordId.isEmpty()) UUID.randomUUID().toString() else record.recordId
            val data = record.copy(recordId = recordId).toMap()
            recordsRef(record.childId).document(recordId).set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeRecords(childId: String, type: MonitoringType, limit: Int = 50): Flow<List<MonitoringRecord>> = callbackFlow {
        val listener = recordsRef(childId)
            .whereEqualTo("type", type.name)
            .orderBy("startedAt", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val records = snapshot?.documents?.mapNotNull { it.toMonitoringRecord() } ?: emptyList()
                trySend(records)
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateRecordStatus(
        childId: String, recordId: String, status: RecordStatus,
        fileUrl: String = "", errorMessage: String = "",
        fileSize: Long = 0L, durationMs: Long = 0L
    ): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to status.name,
                "endedAt" to System.currentTimeMillis()
            )
            if (fileUrl.isNotEmpty()) updates["fileUrl"] = fileUrl
            if (errorMessage.isNotEmpty()) updates["errorMessage"] = errorMessage
            if (fileSize > 0) updates["fileSize"] = fileSize
            if (durationMs > 0) updates["durationMs"] = durationMs
            recordsRef(childId).document(recordId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
