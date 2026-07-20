package com.safenest.child.core.commands.handlers

import android.content.Context
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.safenest.child.core.capture.CameraCaptureManager
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.supabase.SupabaseRepository
import com.safenest.child.data.remote.CloudinaryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject

class ScheduledCameraCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cameraCaptureManager: CameraCaptureManager,
    private val cloudinaryManager: CloudinaryManager,
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            supabaseRepo.updateCommandStatus(commandId, "failed",
                org.json.JSONObject(mapOf("error" to "Camera permission not granted.") as Map<*, *>).toString())
            return
        }

        val intervalSeconds = (params["intervalSeconds"] as? Number)?.toInt() ?: 30
        val totalCaptures = (params["totalCaptures"] as? Number)?.toInt() ?: 10
        val useFront = params["camera"] as? String == "front"

        supabaseRepo.updateCommandStatus(commandId, "executing")

        com.safenest.child.core.commands.GlobalCommandScope.launchCommand {
            for (i in 1..totalCaptures) {
                try {
                    val bitmap = cameraCaptureManager.capturePhoto(useFront) ?: continue
                    val result = cloudinaryManager.uploadCameraPhoto(bitmap)
//                     supabaseRepo.saveMediaCapture("scheduled_camera", result.secureUrl, "", result.fileSize, 0, "scheduled")

                    supabaseRepo.updateCommandStatus(commandId, "executing",
                        org.json.JSONObject(mapOf("progress" to "$i/$totalCaptures", "currentCapture" to i) as Map<*, *>).toString())

                    if (i < totalCaptures) delay(intervalSeconds * 1000L)
                } catch (e: Exception) {
                    supabaseRepo.updateCommandStatus(commandId, "failed",
                        org.json.JSONObject(mapOf("error" to "Capture $i failed: ${e.message}", "completedCaptures" to (i - 1)) as Map<*, *>).toString())
                    return@launchCommand
                }
            }

            supabaseRepo.updateCommandStatus(commandId, "done",
                org.json.JSONObject(mapOf("totalCaptures" to totalCaptures, "intervalSeconds" to intervalSeconds) as Map<*, *>).toString())
        }
    }
}
