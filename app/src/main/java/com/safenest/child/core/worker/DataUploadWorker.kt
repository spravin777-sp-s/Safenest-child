package com.safenest.child.core.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import com.safenest.child.data.remote.CloudinaryManager


@HiltWorker
class DataUploadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val db: SafeNestDatabase,
    private val supabaseRepo: SupabaseRepository,
    private val dataStore: DataStoreManager,
    private val cloudinaryManager: CloudinaryManager
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (dataStore.getChildIdSync() == null) return Result.failure()

        return try {
            Log.d(TAG, "Starting data upload...")

            coroutineScope {
                launch { uploadMessages() }
                launch { uploadSessions() }
                launch { uploadLocations() }
                launch { uploadCalls() }
                launch { uploadWebHistory() }
                launch { uploadSearches() }
                launch { uploadDeviceEvents() }
                launch { uploadClipboard() }
                launch { retryPendingMediaUploads() }
            }

            supabaseRepo.updateLastSync()

            val cutoff = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
//             db.messageDao().deleteOldUploaded(cutoff)
//             db.sessionDao().deleteOldUploaded(cutoff)
//             db.locationDao().deleteOldUploaded(cutoff)
//             db.callDao().deleteOldUploaded(cutoff)
//             db.webHistoryDao().deleteOldUploaded(cutoff)
//             db.searchDao().deleteOldUploaded(cutoff)
//             db.eventDao().deleteOldUploaded(cutoff)
//             db.clipboardDao().deleteOldUploaded(cutoff)
//             db.mediaUploadQueueDao().deleteOldUploaded(cutoff)

            Log.d(TAG, "Data upload complete")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Upload failed", e)
            FirebaseCrashlytics.getInstance().recordException(e)
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    private suspend fun uploadMessages() {
        val pending = db.messageDao().getPendingUploads(BATCH_SIZE)
        if (pending.isEmpty()) return
        supabaseRepo.batchUploadMessages(pending)
        db.messageDao().markUploaded(pending.map { it.id })
        Log.d(TAG, "Uploaded ${pending.size} messages")
    }

    private suspend fun uploadSessions() {
        val pending = db.sessionDao().getPendingUploads(BATCH_SIZE)
        if (pending.isEmpty()) return
        supabaseRepo.batchUploadSessions(pending)
        db.sessionDao().markUploaded(pending.map { it.id })
        Log.d(TAG, "Uploaded ${pending.size} sessions")
    }

    private suspend fun uploadLocations() {
        val pending = db.locationDao().getPendingUploads(BATCH_SIZE)
        if (pending.isEmpty()) return
        supabaseRepo.batchUploadLocations(pending)
        db.locationDao().markUploaded(pending.map { it.id })
        Log.d(TAG, "Uploaded ${pending.size} locations")
    }

    private suspend fun uploadCalls() {
        val pending = db.callDao().getPendingUploads(BATCH_SIZE)
        if (pending.isEmpty()) return
        supabaseRepo.batchUploadCalls(pending)
        db.callDao().markUploaded(pending.map { it.id })
        Log.d(TAG, "Uploaded ${pending.size} calls")
    }

    private suspend fun uploadWebHistory() {
        val pending = db.webHistoryDao().getPendingUploads(BATCH_SIZE)
        if (pending.isEmpty()) return
        supabaseRepo.batchUploadWebHistory(pending)
        db.webHistoryDao().markUploaded(pending.map { it.id })
        Log.d(TAG, "Uploaded ${pending.size} web history entries")
    }

    private suspend fun uploadSearches() {
        val pending = db.searchDao().getPendingUploads(BATCH_SIZE)
        if (pending.isEmpty()) return
        supabaseRepo.batchUploadSearches(pending)
        db.searchDao().markUploaded(pending.map { it.id })
        Log.d(TAG, "Uploaded ${pending.size} searches")
    }

    private suspend fun uploadDeviceEvents() {
        val pending = db.eventDao().getPendingUploads(BATCH_SIZE)
        if (pending.isEmpty()) return
        supabaseRepo.batchUploadEvents(pending)
        db.eventDao().markUploaded(pending.map { it.id })
        Log.d(TAG, "Uploaded ${pending.size} device events")
    }

    private suspend fun uploadClipboard() {
        val pending = db.clipboardDao().getPendingUploads(BATCH_SIZE)
        if (pending.isEmpty()) return
        supabaseRepo.batchUploadClipboard(pending)
        db.clipboardDao().markUploaded(pending.map { it.id })
        Log.d(TAG, "Uploaded ${pending.size} clipboard entries")
    }

    private suspend fun retryPendingMediaUploads() {
        val pending = db.mediaUploadQueueDao().getPendingUploads()
        if (pending.isEmpty()) return
        Log.d(TAG, "Found ${pending.size} pending media uploads to retry")

        for (item in pending) {
            val file = java.io.File(item.localFilePath)
            if (!file.exists()) {
                Log.e(TAG, "File not found for pending upload: ${item.localFilePath}")
                db.mediaUploadQueueDao().update(item.copy(isUploaded = true, uploadedAt = System.currentTimeMillis()))
                continue
            }

            try {
                // Perform upload direct
                val result = cloudinaryManager.uploadFile(
                    filePath = item.localFilePath,
                    folder = item.folder,
                    resourceType = item.resourceType,
                    publicId = null
                )
                file.delete()

                // Map folder to type
                val type = when {
                    item.folder.endsWith("/screenshots") -> "screenshot"
                    item.folder.endsWith("/camera") -> "camera"
                    item.folder.endsWith("/audio") -> "ambient"
                    item.folder.endsWith("/sos") -> "sos"
                    item.folder.endsWith("/recordings") -> "recording"
                    else -> "media"
                }

                if (type == "sos") {
                    supabaseRepo.saveSosEvent(
                        lat = 0.0,
                        lng = 0.0,
                        address = "Offline capture",
                        audioUrl = result.secureUrl
                    )
                } else {
                    supabaseRepo.saveMediaCapture(
                        type = type,
                        storageUrl = result.secureUrl,
                        fileSize = result.fileSize
                    )
                }

                db.mediaUploadQueueDao().update(
                    item.copy(
                        isUploaded = true,
                        uploadedAt = System.currentTimeMillis(),
                        cloudinaryUrl = result.secureUrl
                    )
                )
                Log.d(TAG, "Successfully uploaded queued media: ${result.secureUrl}")

            } catch (e: Exception) {
                Log.e(TAG, "Failed to retry pending upload for ${item.localFilePath}: ${e.message}", e)
                val newCount = item.retryCount + 1
                if (newCount >= 3) {
                    db.mediaUploadQueueDao().update(item.copy(isUploaded = true, retryCount = newCount))
                } else {
                    db.mediaUploadQueueDao().update(item.copy(retryCount = newCount))
                }
            }
        }
    }

    companion object {
        private const val TAG = "DataUploadWorker"
        private const val BATCH_SIZE = 500
    }
}
