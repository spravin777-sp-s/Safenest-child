package com.safenest.child.core.storage

import android.content.Context
import android.graphics.Bitmap
import com.safenest.child.data.remote.CloudinaryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseStorageManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cloudinaryManager: CloudinaryManager
) {
    data class UploadResult(
        val downloadUrl: String,
        val storagePath: String,
        val fileSize: Long
    )

    suspend fun uploadImage(bitmap: Bitmap, folder: String): UploadResult {
        return if (folder.contains("screenshot", ignoreCase = true)) {
            uploadScreenshot(bitmap)
        } else {
            uploadCameraPhoto(bitmap)
        }
    }

    suspend fun uploadAudio(file: File): UploadResult {
        val result = cloudinaryManager.uploadAudio(file, isSos = false)
        return UploadResult(
            downloadUrl = result.secureUrl,
            storagePath = result.publicId,
            fileSize = result.fileSize
        )
    }

    suspend fun uploadVideo(file: File): UploadResult {
        val result = cloudinaryManager.uploadVideo(file)
        return UploadResult(
            downloadUrl = result.secureUrl,
            storagePath = result.publicId,
            fileSize = result.fileSize
        )
    }

    suspend fun uploadSosAudio(file: File): UploadResult {
        val result = cloudinaryManager.uploadAudio(file, isSos = true)
        return UploadResult(
            downloadUrl = result.secureUrl,
            storagePath = result.publicId,
            fileSize = result.fileSize
        )
    }

    suspend fun uploadCameraPhoto(bitmap: Bitmap): UploadResult {
        val result = cloudinaryManager.uploadCameraPhoto(bitmap)
        return UploadResult(
            downloadUrl = result.secureUrl,
            storagePath = result.publicId,
            fileSize = result.fileSize
        )
    }

    suspend fun uploadScreenshot(bitmap: Bitmap): UploadResult {
        val result = cloudinaryManager.uploadScreenshot(bitmap)
        return UploadResult(
            downloadUrl = result.secureUrl,
            storagePath = result.publicId,
            fileSize = result.fileSize
        )
    }

    suspend fun uploadAppIcon(packageName: String, bitmap: Bitmap): String {
        return cloudinaryManager.uploadAppIcon(packageName, bitmap)
    }
}
