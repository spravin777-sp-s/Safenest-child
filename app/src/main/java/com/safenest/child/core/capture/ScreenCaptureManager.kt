package com.safenest.child.core.capture

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.util.DisplayMetrics
import android.util.Log
import android.view.WindowManager
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import androidx.core.content.ContextCompat

@Singleton
class ScreenCaptureManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var mediaProjection: MediaProjection? = null
    private var resultCode: Int = Activity.RESULT_CANCELED
    private var resultData: Intent? = null
    private var isSetup: Boolean = false

    fun setup(resultCode: Int, data: Intent) {
        this.resultCode = resultCode
        this.resultData = data
        this.isSetup = true
        Log.d(TAG, "MediaProjection token stored")
    }

    fun isSetup(): Boolean = isSetup && resultData != null

    suspend fun capture(): Bitmap? = withContext(Dispatchers.IO) {
        try {
            // 1. Try Accessibility Service API first if enabled (Android 11+)
            val accService = com.safenest.child.core.services.SafeNestAccessibilityService.instance
            if (accService != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val accBitmap = captureAccessibilityScreenshot(accService)
                if (accBitmap != null) {
                    return@withContext accBitmap
                }
            }

            // 2. Fallback to MediaProjection
            val projection = getOrCreateProjection() ?: return@withContext null

            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(metrics)

            val imageReader = ImageReader.newInstance(
                metrics.widthPixels, metrics.heightPixels,
                PixelFormat.RGBA_8888, 2
            )

            val virtualDisplay = projection.createVirtualDisplay(
                "SafeNestCapture",
                metrics.widthPixels, metrics.heightPixels, metrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader.surface, null, null
            )

            delay(500)

            val image = imageReader.acquireLatestImage() ?: run {
                virtualDisplay.release()
                imageReader.close()
                return@withContext null
            }

            val planes = image.planes
            val buffer = planes[0].buffer
            val pixelStride = planes[0].pixelStride
            val rowStride = planes[0].rowStride
            val rowPadding = rowStride - pixelStride * metrics.widthPixels

            val bitmap = Bitmap.createBitmap(
                metrics.widthPixels + rowPadding / pixelStride,
                metrics.heightPixels, Bitmap.Config.ARGB_8888
            )
            bitmap.copyPixelsFromBuffer(buffer)

            image.close()
            imageReader.close()
            virtualDisplay.release()

            val cropped = Bitmap.createBitmap(bitmap, 0, 0, metrics.widthPixels, metrics.heightPixels)
            if (cropped != bitmap) bitmap.recycle()

            Log.d(TAG, "Screenshot captured: ${cropped.width}x${cropped.height}")
            cropped
        } catch (e: Exception) {
            Log.e(TAG, "Screenshot capture failed", e)
            FirebaseCrashlytics.getInstance().recordException(e)
            null
        }
    }

    private fun getOrCreateProjection(): MediaProjection? {
        mediaProjection?.let { return it }

        val data = resultData ?: return null
        val projectionManager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        return try {
            val projection = projectionManager.getMediaProjection(resultCode, data)
            projection?.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() {
                    mediaProjection = null
                    Log.d(TAG, "MediaProjection stopped")
                }
            }, null)
            mediaProjection = projection
            projection
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create MediaProjection", e)
            FirebaseCrashlytics.getInstance().recordException(e)
            null
        }
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.R)
    private suspend fun captureAccessibilityScreenshot(service: android.accessibilityservice.AccessibilityService): Bitmap? =
        suspendCancellableCoroutine { continuation ->
            try {
                service.takeScreenshot(
                    android.view.Display.DEFAULT_DISPLAY,
                    ContextCompat.getMainExecutor(context),
                    object : android.accessibilityservice.AccessibilityService.TakeScreenshotCallback {
                        override fun onSuccess(screenshotResult: android.accessibilityservice.AccessibilityService.ScreenshotResult) {
                            try {
                                val hardwareBuffer = screenshotResult.hardwareBuffer
                                val bitmap = Bitmap.wrapHardwareBuffer(hardwareBuffer, null)
                                val softwareBitmap = bitmap?.copy(Bitmap.Config.ARGB_8888, false)
                                hardwareBuffer.close()
                                if (continuation.isActive) {
                                    continuation.resume(softwareBitmap)
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "Failed to wrap hardware buffer", e)
                                if (continuation.isActive) {
                                    continuation.resume(null)
                                }
                            }
                        }

                        override fun onFailure(errorCode: Int) {
                            Log.e(TAG, "Accessibility screenshot failed: $errorCode")
                            if (continuation.isActive) {
                                continuation.resume(null)
                            }
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Exception calling takeScreenshot", e)
                if (continuation.isActive) {
                    continuation.resume(null)
                }
            }
        }

    fun requestPermission(activity: Activity) {
        val projectionManager = activity.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        activity.startActivityForResult(projectionManager.createScreenCaptureIntent(), REQUEST_MEDIA_PROJECTION)
    }

    companion object {
        private const val TAG = "ScreenCaptureManager"
        const val REQUEST_MEDIA_PROJECTION = 1001
    }
}
