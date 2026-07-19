package com.safenest.child.core.commands.handlers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.safenest.child.core.capture.CameraCaptureManager
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import com.safenest.child.data.remote.CloudinaryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class CameraSnapshotCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cameraCaptureManager: CameraCaptureManager,
    private val cloudinaryManager: CloudinaryManager,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            firebaseRepo.updateCommandStatus(
                commandId, "failed",
                mapOf("error" to "Camera permission not granted. Please grant camera permission in Settings > Apps > SafeNest > Permissions > Camera.")
            )
            return
        }

        try {
            val useFront = params["camera"] as? String == "front"
            val bitmap = cameraCaptureManager.capturePhoto(useFront)
            if (bitmap == null) {
                firebaseRepo.updateCommandStatus(
                    commandId, "failed",
                    mapOf("error" to "Camera capture failed. The camera may be in use by another app. Please try again.")
                )
                return
            }
            val result = cloudinaryManager.uploadCameraPhoto(bitmap)
            firebaseRepo.saveMediaCapture(
                "camera", result.secureUrl,
                "", result.fileSize, 0, "manual"
            )
            firebaseRepo.updateCommandStatus(
                commandId, "done",
                mapOf("storageUrl" to result.secureUrl, "publicId" to result.publicId)
            )
        } catch (e: Exception) {
            throw e
        }
    }
}
