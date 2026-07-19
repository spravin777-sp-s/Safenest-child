package com.safenest.child.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.MediaUploadQueueEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class CloudinaryManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dataStore: DataStoreManager,
    private val db: SafeNestDatabase
) {

    data class UploadResult(
        val secureUrl: String,
        val publicId: String,
        val fileSize: Long,
        val resourceType: String
    )

    private suspend fun getChildId(): String {
        return dataStore.getChildIdSync() ?: ""
    }

    // UPLOAD SCREENSHOT
    suspend fun uploadScreenshot(bitmap: Bitmap): UploadResult {
        val childId = getChildId()
        val tempFile = bitmapToTempFile(bitmap, "screenshot")
        try {
            return uploadFileWithQueue(
                file = tempFile,
                folder = "safenest/$childId/screenshots",
                resourceType = "image",
                publicId = null
            )
        } finally {
            try {
                tempFile.delete()
            } catch (e: Exception) {}
        }
    }

    // UPLOAD CAMERA PHOTO
    suspend fun uploadCameraPhoto(bitmap: Bitmap): UploadResult {
        val childId = getChildId()
        val tempFile = bitmapToTempFile(bitmap, "camera")
        try {
            return uploadFileWithQueue(
                file = tempFile,
                folder = "safenest/$childId/camera",
                resourceType = "image",
                publicId = null
            )
        } finally {
            try {
                tempFile.delete()
            } catch (e: Exception) {}
        }
    }

    // UPLOAD AUDIO (ambient / SOS)
    suspend fun uploadAudio(file: File, isSos: Boolean = false): UploadResult {
        val childId = getChildId()
        val folder = if (isSos)
            "safenest/$childId/sos"
        else
            "safenest/$childId/audio"
        return uploadFileWithQueue(
            file = file,
            folder = folder,
            resourceType = "video",
            publicId = null
        )
    }

    // UPLOAD VIDEO (screen recording)
    suspend fun uploadVideo(file: File): UploadResult {
        val childId = getChildId()
        return uploadFileWithQueue(
            file = file,
            folder = "safenest/$childId/recordings",
            resourceType = "video",
            publicId = null
        )
    }

    // UPLOAD APP ICON
    suspend fun uploadAppIcon(packageName: String, bitmap: Bitmap): String {
        val childId = getChildId()
        val tempFile = bitmapToTempFile(bitmap, "icon_$packageName")
        try {
            val result = uploadFileWithQueue(
                file = tempFile,
                folder = "safenest/$childId/appicons",
                resourceType = "image",
                publicId = "safenest/$childId/appicons/$packageName"
            )
            return result.secureUrl
        } finally {
            try {
                tempFile.delete()
            } catch (e: Exception) {}
        }
    }

    // UPLOAD WITH QUEUE AND RETRY
    suspend fun uploadFileWithQueue(
        file: File,
        folder: String,
        resourceType: String,
        publicId: String? = null
    ): UploadResult {
        val fileSize = file.length()

        // CASE 3 - File size checks
        if (fileSize > 100 * 1024 * 1024) {
            throw Exception("File too large (over 100MB limit): ${fileSize} bytes")
        }
        if (fileSize > 50 * 1024 * 1024) {
            Log.w("CloudinaryManager", "File is large (over 50MB): ${fileSize} bytes")
        }

        var attempt = 0
        var lastException: Exception? = null

        while (attempt < 4) {
            try {
                if (attempt > 0) {
                    val backoff = (1000L * (1 shl (attempt - 1)))
                    Log.d("CloudinaryManager", "Retrying upload in ${backoff}ms...")
                    delay(backoff)
                }

                val result = uploadFile(file.absolutePath, folder, resourceType, publicId)
                return result

            } catch (e: IOException) {
                // CASE 1: No internet / network error
                Log.w("CloudinaryManager", "Network issue during upload. Queuing file.", e)
                queueUpload(file, folder, resourceType)
                throw e

            } catch (e: Exception) {
                // CASE 2: API error or other error
                attempt++
                lastException = e
                Log.e("CloudinaryManager", "Upload attempt $attempt failed: ${e.message}", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }

        throw lastException ?: Exception("Upload failed after maximum retries")
    }

    suspend fun uploadFile(
        filePath: String,
        folder: String,
        resourceType: String,
        publicId: String?
    ): UploadResult = suspendCancellableCoroutine { continuation ->
        val request = MediaManager.get().upload(filePath)
            .option("folder", folder)
            .option("resource_type", resourceType)
            .option("secure", true)

        if (resourceType == "image") {
            request.option("quality", "auto")
        }

        publicId?.let {
            request.option("public_id", it)
        }

        request.callback(object : UploadCallback {
            override fun onStart(requestId: String) {
                Log.d("CloudinaryManager", "Upload started: $requestId")
            }

            override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {
                val percent = if (totalBytes > 0) (bytes * 100 / totalBytes).toInt() else 0
                Log.d("CloudinaryManager", "Progress: $percent%")
            }

            override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                val result = UploadResult(
                    secureUrl = resultData["secure_url"] as? String ?: "",
                    publicId = resultData["public_id"] as? String ?: "",
                    fileSize = (resultData["bytes"] as? Int)?.toLong() ?: 0L,
                    resourceType = resultData["resource_type"] as? String ?: resourceType
                )
                Log.d("CloudinaryManager", "Upload success: ${result.secureUrl}")
                continuation.resume(result)
            }

            override fun onError(requestId: String, error: ErrorInfo) {
                Log.e("CloudinaryManager", "Upload error: ${error.description}")
                val exc = Exception("Upload failed: ${error.description}")
                continuation.resumeWithException(exc)
            }

            override fun onReschedule(requestId: String, error: ErrorInfo) {
                Log.w("CloudinaryManager", "Upload rescheduled: ${error.description}")
            }
        })
        .dispatch(context)

        continuation.invokeOnCancellation {
            try {
                MediaManager.get().cancelRequest(filePath)
            } catch (e: Exception) {
                Log.e("CloudinaryManager", "Error cancelling request", e)
            }
        }
    }

    // FALLBACK: Upload to Firebase Storage when Cloudinary fails
    suspend fun uploadToFirebaseStorage(
        file: File,
        folder: String
    ): String {
        val storage = com.google.firebase.storage.FirebaseStorage.getInstance()
        val ref = storage.reference.child("$folder/${file.name}")
        ref.putFile(android.net.Uri.fromFile(file)).await()
        return ref.downloadUrl.await().toString()
    }

    // Queue upload in DB for DataUploadWorker to retry later
    private suspend fun queueUpload(file: File, folder: String, resourceType: String) {
        withContext(Dispatchers.IO) {
            try {
                val childId = getChildId()
                // Move file to a persistent queue directory so it doesn't get cleaned up from cache
                val queueDir = File(context.filesDir, "media_upload_queue")
                if (!queueDir.exists()) {
                    queueDir.mkdirs()
                }
                val persistentFile = File(queueDir, "${System.currentTimeMillis()}_${file.name}")
                file.copyTo(persistentFile, overwrite = true)

                val entity = MediaUploadQueueEntity(
                    childId = childId,
                    localFilePath = persistentFile.absolutePath,
                    folder = folder,
                    resourceType = resourceType,
                    isUploaded = false
                )
                db.mediaUploadQueueDao().insert(entity)
                Log.d("CloudinaryManager", "Successfully queued file for upload: ${persistentFile.absolutePath}")
            } catch (e: Exception) {
                Log.e("CloudinaryManager", "Failed to queue file upload", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    // HELPER: Bitmap to temp file
    private fun bitmapToTempFile(bitmap: Bitmap, prefix: String): File {
        val filename = "${prefix}_${System.currentTimeMillis()}.jpg"
        val tempFile = File(context.cacheDir, filename)
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        tempFile.writeBytes(baos.toByteArray())
        return tempFile
    }

    // DELETE FILE (cleanup old captures)
    suspend fun deleteFile(publicId: String) = withContext(Dispatchers.IO) {
        try {
            MediaManager.get().cloudinary.uploader()
                .destroy(publicId, mapOf("resource_type" to "image"))
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
        }
    }
}
