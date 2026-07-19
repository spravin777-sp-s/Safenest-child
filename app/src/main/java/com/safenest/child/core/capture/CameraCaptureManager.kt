package com.safenest.child.core.capture

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class CameraCaptureManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val cameraOpenLock = Semaphore(1, true)

    suspend fun capturePhoto(useFront: Boolean): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val cameraId = getCameraId(useFront) ?: return@withContext null
            val characteristics = cameraManager.getCameraCharacteristics(cameraId)
            val map = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)!!
            val largest = map.getOutputSizes(ImageFormat.JPEG).maxByOrNull { it.width * it.height }!!

            val imageReader = ImageReader.newInstance(largest.width, largest.height, ImageFormat.JPEG, 1)

            val handlerThread = HandlerThread("CameraThread").apply { start() }
            val handler = Handler(handlerThread.looper)

            val bitmap = suspendCancellableCoroutine<Bitmap?> { continuation ->
                var cameraDevice: CameraDevice? = null
                var cleanedUp = false

                fun cleanup() {
                    synchronized(this) {
                        if (cleanedUp) return
                        cleanedUp = true
                    }
                    try {
                        cameraDevice?.close()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error closing camera", e)
                    }
                    try {
                        cameraOpenLock.release()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error releasing camera lock", e)
                    }
                    try {
                        handlerThread.quitSafely()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error quitting thread", e)
                    }
                }

                continuation.invokeOnCancellation {
                    cleanup()
                }

                imageReader.setOnImageAvailableListener({ reader ->
                    try {
                        val image = reader.acquireLatestImage()
                        if (image != null) {
                            val buffer = image.planes[0].buffer
                            val bytes = ByteArray(buffer.remaining())
                            buffer.get(bytes)
                            image.close()
                            val decoded = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            cleanup()
                            if (continuation.isActive) continuation.resume(decoded)
                        } else {
                            cleanup()
                            if (continuation.isActive) continuation.resume(null)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error acquiring or decoding image", e)
                        cleanup()
                        if (continuation.isActive) continuation.resume(null)
                    }
                }, handler)

                try {
                    if (!cameraOpenLock.tryAcquire(3, TimeUnit.SECONDS)) {
                        if (continuation.isActive) continuation.resume(null)
                        return@suspendCancellableCoroutine
                    }

                    cameraManager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                        override fun onOpened(camera: CameraDevice) {
                            cameraDevice = camera
                            try {
                                val captureRequest = camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE).apply {
                                    addTarget(imageReader.surface)
                                    set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO)
                                }

                                camera.createCaptureSession(
                                    listOf(imageReader.surface),
                                    object : CameraCaptureSession.StateCallback() {
                                        override fun onConfigured(session: CameraCaptureSession) {
                                            try {
                                                session.capture(captureRequest.build(), object : CameraCaptureSession.CaptureCallback() {}, handler)
                                            } catch (e: Exception) {
                                                Log.e(TAG, "Capture session failed", e)
                                                cleanup()
                                                if (continuation.isActive) continuation.resume(null)
                                            }
                                        }

                                        override fun onConfigureFailed(session: CameraCaptureSession) {
                                            Log.e(TAG, "Camera config failed")
                                            cleanup()
                                            if (continuation.isActive) continuation.resume(null)
                                        }
                                    },
                                    handler
                                )
                            } catch (e: Exception) {
                                Log.e(TAG, "Camera capture error", e)
                                cleanup()
                                if (continuation.isActive) continuation.resume(null)
                            }
                        }

                        override fun onDisconnected(camera: CameraDevice) {
                            cameraDevice = camera
                            cleanup()
                            if (continuation.isActive) continuation.resume(null)
                        }

                        override fun onError(camera: CameraDevice, error: Int) {
                            Log.e(TAG, "Camera error: $error")
                            cameraDevice = camera
                            cleanup()
                            if (continuation.isActive) continuation.resume(null)
                        }
                    }, handler)
                } catch (e: Exception) {
                    Log.e(TAG, "Camera open error", e)
                    cleanup()
                    if (continuation.isActive) continuation.resume(null)
                }
            }

            bitmap
        } catch (e: Exception) {
            Log.e(TAG, "Camera capture failed", e)
            FirebaseCrashlytics.getInstance().recordException(e)
            null
        }
    }

    private fun getCameraId(front: Boolean): String? {
        val facing = if (front) CameraCharacteristics.LENS_FACING_FRONT else CameraCharacteristics.LENS_FACING_BACK
        return cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) == facing
        }
    }

    companion object {
        private const val TAG = "CameraCaptureManager"
    }
}
