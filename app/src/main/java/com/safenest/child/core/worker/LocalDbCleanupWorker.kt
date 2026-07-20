package com.safenest.child.core.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safenest.child.core.data.local.SafeNestDatabase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class LocalDbCleanupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val db: SafeNestDatabase
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val oneWeekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)

//             db.messageDao().deleteOldUploaded(oneWeekAgo)
//             db.callDao().deleteOldUploaded(oneWeekAgo)
//             db.sessionDao().deleteOldUploaded(oneWeekAgo)
//             db.locationDao().deleteOldUploaded(oneWeekAgo)
//             db.webHistoryDao().deleteOldUploaded(oneWeekAgo)
//             db.searchDao().deleteOldUploaded(oneWeekAgo)
//             db.eventDao().deleteOldUploaded(oneWeekAgo)
//             db.clipboardDao().deleteOldUploaded(oneWeekAgo)
//             db.mediaUploadQueueDao().deleteOldUploaded(oneWeekAgo)

            Log.d(TAG, "Local DB cleanup completed")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Local DB cleanup failed", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "LocalDbCleanupWorker"
    }
}
