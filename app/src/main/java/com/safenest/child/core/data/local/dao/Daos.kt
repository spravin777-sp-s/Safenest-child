package com.safenest.child.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.safenest.child.core.data.local.entity.CallEntity
import com.safenest.child.core.data.local.entity.ClipboardEntity
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import com.safenest.child.core.data.local.entity.LocationEntity
import com.safenest.child.core.data.local.entity.MessageEntity
import com.safenest.child.core.data.local.entity.SearchEntity
import com.safenest.child.core.data.local.entity.SessionEntity
import com.safenest.child.core.data.local.entity.WebHistoryEntity
import com.safenest.child.core.data.local.entity.MediaUploadQueueEntity

@Dao
interface MessageDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(message: MessageEntity): Long

    @Query("SELECT * FROM messages WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<MessageEntity>

    @Query("UPDATE messages SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT * FROM messages WHERE timestamp >= :startOfDay AND timestamp < :endOfDay")
    suspend fun getMessagesBetween(startOfDay: Long, endOfDay: Long): List<MessageEntity>
}

@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(session: SessionEntity): Long

    @Query("SELECT * FROM app_sessions WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<SessionEntity>

    @Query("UPDATE app_sessions SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT SUM(durationSeconds) FROM app_sessions WHERE childId = :childId AND startTime >= :dayStart AND startTime < :dayEnd")
    suspend fun getDailyUsage(childId: String, dayStart: Long, dayEnd: Long): Long?

    @Query("SELECT SUM(durationSeconds) FROM app_sessions WHERE childId = :childId AND packageName = :packageName AND startTime >= :dayStart AND startTime < :dayEnd")
    suspend fun getAppDailyUsage(childId: String, packageName: String, dayStart: Long, dayEnd: Long): Long?

    @Query("SELECT * FROM app_sessions WHERE startTime >= :startOfDay AND startTime < :endOfDay")
    suspend fun getSessionsBetween(startOfDay: Long, endOfDay: Long): List<SessionEntity>
}

@Dao
interface LocationDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(location: LocationEntity): Long

    @Query("SELECT * FROM locations WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<LocationEntity>

    @Query("UPDATE locations SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT id FROM locations ORDER BY id DESC LIMIT 1")
    suspend fun getLastId(): Long

    @Query("UPDATE locations SET address = :address WHERE id = :id")
    suspend fun updateAddress(id: Long, address: String)

    @Query("SELECT * FROM locations ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(): LocationEntity?

    @Query("SELECT * FROM locations WHERE timestamp >= :startOfDay AND timestamp < :endOfDay")
    suspend fun getLocationsBetween(startOfDay: Long, endOfDay: Long): List<LocationEntity>
}

@Dao
interface CallDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(call: CallEntity): Long

    @Query("SELECT * FROM calls WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<CallEntity>

    @Query("UPDATE calls SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT * FROM calls WHERE contactNumber = :number")
    suspend fun getCallsByNumber(number: String): List<CallEntity>

    @Query("SELECT * FROM calls WHERE startTime >= :startOfDay AND startTime < :endOfDay")
    suspend fun getCallsBetween(startOfDay: Long, endOfDay: Long): List<CallEntity>
}

@Dao
interface WebHistoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: WebHistoryEntity): Long

    @Query("SELECT * FROM web_history WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<WebHistoryEntity>

    @Query("UPDATE web_history SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    
    @Query("SELECT * FROM web_history WHERE timestamp >= :startOfDay AND timestamp < :endOfDay")
    suspend fun getEntriesBetween(startOfDay: Long, endOfDay: Long): List<WebHistoryEntity>
}

@Dao
interface SearchDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(search: SearchEntity): Long

    @Query("SELECT * FROM searches WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<SearchEntity>

    @Query("UPDATE searches SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    }

@Dao
interface DeviceEventDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(event: DeviceEventEntity): Long

    @Query("SELECT * FROM device_events WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<DeviceEventEntity>

    @Query("UPDATE device_events SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    }

@Dao
interface ClipboardDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(clip: ClipboardEntity): Long

    @Query("SELECT * FROM clipboard WHERE isUploaded = 0 LIMIT :limit")
    suspend fun getPendingUploads(limit: Int): List<ClipboardEntity>

    @Query("UPDATE clipboard SET isUploaded = 1 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    }

@Dao
interface MediaUploadQueueDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: MediaUploadQueueEntity): Long

    @Query("SELECT * FROM media_upload_queue WHERE isUploaded = 0")
    suspend fun getPendingUploads(): List<MediaUploadQueueEntity>

    @Update
    suspend fun update(entry: MediaUploadQueueEntity)

    }

