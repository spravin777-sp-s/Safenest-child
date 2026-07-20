package com.safenest.child.core.commands.handlers

import android.content.Context
import android.Manifest
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.MediaRecorder
import android.media.MediaScannerConnection
import android.os.Handler
import android.os.HandlerThread
import androidx.core.content.ContextCompat
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.supabase.SupabaseRepository
import com.safenest.child.data.remote.CloudinaryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import java.io.File
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.coroutines.resume

class ScheduledVideoCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cloudinaryManager: CloudinaryManager,
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val cameraLock = Semaphore(1, true)

    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            supabaseRepo.updateCommandStatus(commandId, "failed",
                org.json.JSONObject(mapOf("error" to "Camera and Microphone permissions required.") as Map<*, *>).toString())
            return
        }

        val durationSeconds = (params["durationSeconds"] as? Number)?.toInt() ?: 30
        val captureFront = params["captureFront"] as? Boolean ?: true
        val captureBack = params["captureBack"] as? Boolean ?: true

        supabaseRepo.updateCommandStatus(commandId, "executing")

        com.safenest.child.core.commands.GlobalCommandScope.launchCommand {
            try {
                val results = mutableListOf<String>()

                if (captureFront) {
                    val frontResult = recordVideo("front", durationSeconds)
                    if (frontResult != null) {
                        val upload = cloudinaryManager.uploadVideo(frontResult)
                        results.add(upload.secureUrl)
//                         supabaseRepo.saveMediaCapture("video_front", upload.secureUrl, "", upload.fileSize, durationSeconds, "scheduled")
                    }
                }

                if (captureBack) {
                    val backResult = recordVideo("back", durationSeconds)
                    if (backResult != null) {
                        val upload = cloudinaryManager.uploadVideo(backResult)
                        results.add(upload.secureUrl)
//                         supabaseRepo.saveMediaCapture("video_back", upload.secureUrl, "", upload.fileSize, durationSeconds, "scheduled")
                    }
                }

                supabaseRepo.updateCommandStatus(commandId, "done",
                    org.json.JSONObject(mapOf("videoUrls" to results, "durationSeconds" to durationSeconds) as Map<*, *>).toString())
            } catch (e: Exception) {
                supabaseRepo.updateCommandStatus(commandId, "failed",
                    org.json.JSONObject(mapOf("error" to "Video recording failed: ${e.message}") as Map<*, *>).toString())
            }
        }
    }

    private suspend fun recordVideo(camera: String, durationSeconds: Int): File? = withContext(Dispatchers.IO) {
        suspendCancellableCoroutine { continuation ->
            try {
                val facing = if (camera == "front") CameraCharacteristics.LENS_FACING_FRONT
                    else CameraCharacteristics.LENS_FACING_BACK

                val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                    cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) == facing
                } ?: run {
                    if (continuation.isActive) continuation.resume(null)
                    return@suspendCancellableCoroutine
                }

                val outputFile = File(context.cacheDir, "video_${camera}_${System.currentTimeMillis()}.mp4")
                val mediaRecorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setVideoSource(MediaRecorder.VideoSource.SURFACE)
                    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                    setOutputFile(outputFile.absolutePath)
                    setVideoEncodingBitRate(5000000)
                    setVideoFrameRate(30)
                    setVideoSize(1280, 720)
                    setVideoEncoder(MediaRecorder.VideoEncoder.H264)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                }

                cameraLock.acquire()
                cameraManager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                    override fun onOpened(camera: CameraDevice) {
                        try {
                            val captureRequest = camera.createCaptureRequest(CameraDevice.TEMPLATE_RECORD).apply {
                                addTarget(mediaRecorder.surface)
                            }

                            mediaRecorder.prepare()
                            mediaRecorder.start()

                            camera.createCaptureSession(
                                listOf(mediaRecorder.surface),
                                object : CameraCaptureSession.StateCallback() {
                                    override fun onConfigured(session: CameraCaptureSession) {
                                        session.capture(captureRequest.build(), null, null)

                                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                            try {
                                                mediaRecorder.stop()
                                                mediaRecorder.release()
                                                camera.close()
                                                cameraLock.release()
                                                if (continuation.isActive) continuation.resume(outputFile)
                                            } catch (e: Exception) {
                                                if (continuation.isActive) continuation.resume(null)
                                            }
                                        }, durationSeconds * 1000L)
                                    }

                                    override fun onConfigureFailed(session: CameraCaptureSession) {
                                        mediaRecorder.release()
                                        camera.close()
                                        cameraLock.release()
                                        if (continuation.isActive) continuation.resume(null)
                                    }
                                },
                                android.os.Handler(android.os.Looper.getMainLooper())
                            )
                        } catch (e: Exception) {
                            mediaRecorder.release()
                            camera.close()
                            cameraLock.release()
                            if (continuation.isActive) continuation.resume(null)
                        }
                    }

                    override fun onDisconnected(camera: CameraDevice) {
                        camera.close()
                        cameraLock.release()
                        if (continuation.isActive) continuation.resume(null)
                    }

                    override fun onError(camera: CameraDevice, error: Int) {
                        camera.close()
                        cameraLock.release()
                        if (continuation.isActive) continuation.resume(null)
                    }
                }, android.os.Handler(android.os.Looper.getMainLooper()))

                continuation.invokeOnCancellation {
                    try { cameraLock.release() } catch (_: Exception) {}
                }
            } catch (e: Exception) {
                if (continuation.isActive) continuation.resume(null)
            }
        }
    }
}
