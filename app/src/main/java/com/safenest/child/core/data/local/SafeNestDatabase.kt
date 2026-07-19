package com.safenest.child.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.safenest.child.core.data.local.dao.CallDao
import com.safenest.child.core.data.local.dao.ClipboardDao
import com.safenest.child.core.data.local.dao.DeviceEventDao
import com.safenest.child.core.data.local.dao.LocationDao
import com.safenest.child.core.data.local.dao.MessageDao
import com.safenest.child.core.data.local.dao.SearchDao
import com.safenest.child.core.data.local.dao.SessionDao
import com.safenest.child.core.data.local.dao.WebHistoryDao
import com.safenest.child.core.data.local.dao.MediaUploadQueueDao
import com.safenest.child.core.data.local.entity.CallEntity
import com.safenest.child.core.data.local.entity.ClipboardEntity
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import com.safenest.child.core.data.local.entity.LocationEntity
import com.safenest.child.core.data.local.entity.MessageEntity
import com.safenest.child.core.data.local.entity.SearchEntity
import com.safenest.child.core.data.local.entity.SessionEntity
import com.safenest.child.core.data.local.entity.WebHistoryEntity
import com.safenest.child.core.data.local.entity.MediaUploadQueueEntity

@Database(
    entities = [
        MessageEntity::class,
        SessionEntity::class,
        LocationEntity::class,
        CallEntity::class,
        WebHistoryEntity::class,
        SearchEntity::class,
        DeviceEventEntity::class,
        ClipboardEntity::class,
        MediaUploadQueueEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SafeNestDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun sessionDao(): SessionDao
    abstract fun locationDao(): LocationDao
    abstract fun callDao(): CallDao
    abstract fun webHistoryDao(): WebHistoryDao
    abstract fun searchDao(): SearchDao
    abstract fun eventDao(): DeviceEventDao
    abstract fun clipboardDao(): ClipboardDao
    abstract fun mediaUploadQueueDao(): MediaUploadQueueDao
}
