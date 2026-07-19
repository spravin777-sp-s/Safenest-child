package com.safenest.child.alerts

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.firebase.FirebaseRepository
import com.safenest.child.data.remote.CloudinaryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SosFeature @Inject constructor(
    @ApplicationContext private val context: Context,
    private val locationMonitor: com.safenest.child.monitoring.location.LocationMonitor,
    private val firebaseRepo: FirebaseRepository,
    private val cloudinaryManager: CloudinaryManager,
    private val dataStore: DataStoreManager
) {
    private var audioRecord: AudioRecord? = null
    private var isRecording = false

    suspend fun triggerSOS(): Result<Unit> {
        return try {
            Log.e(TAG, "SOS INITIATED")

            val currentLocation = locationMonitor.currentLocation.value

            val audioFile = recordAmbientAudio(30)

            var audioUrl = ""
            if (audioFile != null && audioFile.exists()) {
                val uploadResult = cloudinaryManager.uploadAudio(audioFile, isSos = true)
                audioUrl = uploadResult.secureUrl
                audioFile.delete()
            }

            val lat = currentLocation?.latitude ?: 0.0
            val lng = currentLocation?.longitude ?: 0.0
            var address = ""
            if (lat != 0.0 || lng != 0.0) {
                try {
                    val geocoder = android.location.Geocoder(context, java.util.Locale.getDefault())
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                    address = addresses?.firstOrNull()?.getAddressLine(0) ?: ""
                } catch (e: Exception) {
                    Log.e(TAG, "Geocoder failed in SOS", e)
                }
            }

            val sosId = firebaseRepo.saveSosEvent(
                lat,
                lng,
                address,
                audioUrl
            )

            firebaseRepo.createAlert(
                type = "sos_activated",
                severity = "critical",
                title = "Emergency SOS",
                description = "Emergency SOS triggered by child at ${if (address.isNotEmpty()) address else "$lat, $lng"}",
                sourceApp = "sos",
                sourceData = mapOf(
                    "sosId" to sosId,
                    "audioUrl" to audioUrl,
                    "lat" to lat,
                    "lng" to lng,
                    "address" to address
                )
            )

            Log.e(TAG, "SOS PAYLOAD DELIVERED TO FIREBASE")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to deliver SOS", e)
            FirebaseCrashlytics.getInstance().recordException(e)
            Result.failure(e)
        }
    }

    private fun recordAmbientAudio(durationSeconds: Int): File? {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            return null
        }

        return try {
            val sampleRate = 44100
            val channelConfig = AudioFormat.CHANNEL_IN_MONO
            val audioFormat = AudioFormat.ENCODING_PCM_16BIT
            val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )

            val outputFile = File(context.cacheDir, "sos_audio_${System.currentTimeMillis()}.aac")
            val outputStream = FileOutputStream(outputFile)

            audioRecord?.startRecording()
            isRecording = true

            val buffer = ByteArray(bufferSize)
            val endTime = System.currentTimeMillis() + (durationSeconds * 1000)

            while (isRecording && System.currentTimeMillis() < endTime) {
                val bytesRead = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                if (bytesRead > 0) {
                    outputStream.write(buffer, 0, bytesRead)
                }
            }

            audioRecord?.stop()
            audioRecord?.release()
            audioRecord = null
            isRecording = false
            outputStream.close()

            outputFile
        } catch (e: Exception) {
            Log.e(TAG, "Error recording audio", e)
            FirebaseCrashlytics.getInstance().recordException(e)
            null
        }
    }

    fun stopRecording() {
        isRecording = false
        try {
            audioRecord?.stop()
            audioRecord?.release()
            audioRecord = null
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping recording", e)
        }
    }

    companion object {
        private const val TAG = "SosFeature"
    }
}
