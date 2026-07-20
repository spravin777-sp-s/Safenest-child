package com.safenest.child.core.commands.handlers

import android.content.Context
import android.Manifest
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.util.Base64
import androidx.core.content.ContextCompat
import com.safenest.child.core.capture.CameraCaptureManager
import com.safenest.child.core.capture.ScreenCaptureManager
import com.safenest.child.core.capture.AudioRecordManager
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.supabase.SupabaseRepository
import com.safenest.child.core.services.MainMonitoringService
import com.safenest.child.data.remote.CloudinaryManager
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import javax.inject.Inject

class LiveCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cameraCaptureManager: CameraCaptureManager,
    private val screenCaptureManager: ScreenCaptureManager,
    private val audioRecordManager: AudioRecordManager,
    private val cloudinaryManager: CloudinaryManager,
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    private val liveScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var liveSessionId: String? = null

    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val action = params["action"] as? String ?: return
        val streamType = params["streamType"] as? String ?: "camera"

        when (action) {
            "start" -> startLiveStream(commandId, streamType, params)
            "stop" -> stopLiveStream(commandId)
            "snapshot" -> takeLiveSnapshot(commandId, streamType)
            else -> supabaseRepo.updateCommandStatus(commandId, "failed",
                org.json.JSONObject(mapOf("error" to "Unknown live action: $action") as Map<*, *>).toString())
        }
    }

    private suspend fun startLiveStream(commandId: String, streamType: String, params: Map<String, Any>) {
        val durationSeconds = (params["durationSeconds"] as? Number)?.toInt() ?: 60
        val captureFront = params["captureFront"] as? Boolean ?: true

        liveSessionId = commandId
        supabaseRepo.updateCommandStatus(commandId, "executing",
            org.json.JSONObject(mapOf("streamType" to streamType, "status" to "streaming") as Map<*, *>).toString())

        com.safenest.child.core.commands.GlobalCommandScope.launchCommand {
            when (streamType) {
                "camera" -> startCameraLive(commandId, durationSeconds, captureFront)
                "screen" -> startScreenLive(commandId, durationSeconds)
                "ambient" -> startAmbientLive(commandId, durationSeconds)
            }
        }
    }

    private suspend fun startCameraLive(commandId: String, durationSeconds: Int, useFront: Boolean) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            supabaseRepo.updateCommandStatus(commandId, "failed", org.json.JSONObject(mapOf("error" to "Camera permission not granted") as Map<*, *>).toString())
            return
        }

        val intervalMs = 3000L
        val totalFrames = (durationSeconds * 1000L / intervalMs).toInt()

        for (i in 1..totalFrames) {
            if (liveSessionId != commandId) break
            try {
                val bitmap = cameraCaptureManager.capturePhoto(useFront) ?: continue
                val baos = ByteArrayOutputStream()
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 60, baos)
                val base64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)

                val firestore = FirebaseFirestore.getInstance()
                firestore.collection("live_streams").document(commandId)
                    .set(mapOf(
                        "frame" to base64,
                        "frameNumber" to i,
                        "timestamp" to System.currentTimeMillis(),
                        "streamType" to "camera",
                        "status" to "streaming"
                    ))

                supabaseRepo.updateCommandStatus(commandId, "executing",
                    org.json.JSONObject(mapOf("status" to "streaming", "frame" to i, "streamType" to "camera") as Map<*, *>).toString())

                delay(intervalMs)
            } catch (e: Exception) {
                break
            }
        }

        stopLiveStream(commandId)
    }

    private suspend fun startScreenLive(commandId: String, durationSeconds: Int) {
        val intervalMs = 3000L
        val totalFrames = (durationSeconds * 1000L / intervalMs).toInt()

        for (i in 1..totalFrames) {
            if (liveSessionId != commandId) break
            try {
                val bitmap = screenCaptureManager.capture() ?: continue
                val baos = ByteArrayOutputStream()
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 60, baos)
                val base64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)

                val firestore = FirebaseFirestore.getInstance()
                firestore.collection("live_streams").document(commandId)
                    .set(mapOf(
                        "frame" to base64,
                        "frameNumber" to i,
                        "timestamp" to System.currentTimeMillis(),
                        "streamType" to "screen",
                        "status" to "streaming"
                    ))

                supabaseRepo.updateCommandStatus(commandId, "executing",
                    org.json.JSONObject(mapOf("status" to "streaming", "frame" to i, "streamType" to "screen") as Map<*, *>).toString())

                delay(intervalMs)
            } catch (e: Exception) {
                break
            }
        }

        stopLiveStream(commandId)
    }

    private suspend fun startAmbientLive(commandId: String, durationSeconds: Int) {
        val promoteIntent = android.content.Intent(context, MainMonitoringService::class.java).apply {
            action = MainMonitoringService.ACTION_PROMOTE_MICROPHONE
        }
        context.startForegroundService(promoteIntent)
        delay(500)

        try {
            val chunkDuration = 5
            val totalChunks = durationSeconds / chunkDuration

            for (i in 1..totalChunks) {
                if (liveSessionId != commandId) break
                try {
                    val audioFile = audioRecordManager.recordAudio(chunkDuration)
                    val result = cloudinaryManager.uploadAudio(audioFile)

                    val firestore = FirebaseFirestore.getInstance()
                    firestore.collection("live_streams").document(commandId)
                        .set(mapOf(
                            "audioUrl" to result.secureUrl,
                            "chunkNumber" to i,
                            "timestamp" to System.currentTimeMillis(),
                            "streamType" to "ambient",
                            "status" to "streaming"
                        ))

                    supabaseRepo.updateCommandStatus(commandId, "executing",
                        org.json.JSONObject(mapOf("status" to "streaming", "chunk" to i, "streamType" to "ambient") as Map<*, *>).toString())

                    audioFile.delete()
                } catch (e: Exception) {
                    break
                }
            }
        } finally {
            val revertIntent = android.content.Intent(context, MainMonitoringService::class.java).apply {
                action = MainMonitoringService.ACTION_REVERT_DEFAULT
            }
            context.startForegroundService(revertIntent)
        }

        stopLiveStream(commandId)
    }

    private fun stopLiveStream(commandId: String) {
        liveSessionId = null
        kotlinx.coroutines.runBlocking {
            try {
                val firestore = FirebaseFirestore.getInstance()
                firestore.collection("live_streams").document(commandId)
                    .update("status", "stopped").await()
            } catch (e: Exception) {}
            supabaseRepo.updateCommandStatus(commandId, "done",
                org.json.JSONObject(mapOf("streamStopped" to true) as Map<*, *>).toString())
        }
    }

    private suspend fun takeLiveSnapshot(commandId: String, streamType: String) {
        when (streamType) {
            "camera" -> {
                val bitmap = cameraCaptureManager.capturePhoto(true) ?: run {
                    supabaseRepo.updateCommandStatus(commandId, "failed", org.json.JSONObject(mapOf("error" to "Camera capture failed") as Map<*, *>).toString())
                    return
                }
                val result = cloudinaryManager.uploadCameraPhoto(bitmap)
                // supabaseRepo.saveMediaCapture("live_snapshot", result.secureUrl, "", result.fileSize, 0, "live")
                supabaseRepo.updateCommandStatus(commandId, "done", org.json.JSONObject(mapOf("storageUrl" to result.secureUrl) as Map<*, *>).toString())
            }
            "screen" -> {
                val bitmap = screenCaptureManager.capture() ?: run {
                    supabaseRepo.updateCommandStatus(commandId, "failed", org.json.JSONObject(mapOf("error" to "Screen capture failed") as Map<*, *>).toString())
                    return
                }
                val result = cloudinaryManager.uploadScreenshot(bitmap)
                // supabaseRepo.saveMediaCapture("live_snapshot", result.secureUrl, "", result.fileSize, 0, "live")
                supabaseRepo.updateCommandStatus(commandId, "done", org.json.JSONObject(mapOf("storageUrl" to result.secureUrl) as Map<*, *>).toString())
            }
        }
    }
}
