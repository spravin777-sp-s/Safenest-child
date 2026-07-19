package com.safenest.child.core.commands.handlers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.safenest.child.core.capture.ScreenCaptureManager
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import com.safenest.child.data.remote.CloudinaryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ScreenshotCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val screenCaptureManager: ScreenCaptureManager,
    private val cloudinaryManager: CloudinaryManager,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val accEnabled = isAccessibilityServiceEnabled()
        val mediaProjectionReady = screenCaptureManager.isSetup()

        if (!accEnabled && !mediaProjectionReady) {
            firebaseRepo.updateCommandStatus(
                commandId, "failed",
                mapOf("error" to "Screen capture requires Accessibility Service. Please enable SafeNest Accessibility Service in Settings > Accessibility.")
            )
            return
        }

        val bitmap = screenCaptureManager.capture()
        if (bitmap == null) {
            val errorMsg = if (!accEnabled) {
                "Accessibility Service not enabled. Please enable SafeNest in Settings > Accessibility."
            } else {
                "Screenshot capture failed. Please try again."
            }
            firebaseRepo.updateCommandStatus(
                commandId, "failed",
                mapOf("error" to errorMsg)
            )
            return
        }

        val result = cloudinaryManager.uploadScreenshot(bitmap)
        firebaseRepo.saveMediaCapture(
            "screenshot", result.secureUrl,
            "", result.fileSize, 0, "manual"
        )
        firebaseRepo.updateCommandStatus(
            commandId, "done",
            mapOf("storageUrl" to result.secureUrl, "publicId" to result.publicId, "timestamp" to System.currentTimeMillis())
        )
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val serviceName = "${context.packageName}/com.safenest.child.core.services.SafeNestAccessibilityService"
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.contains(serviceName)
    }
}
