package com.safenest.child.schedule

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.storage.FirebaseStorage
import com.safenest.child.data.model.schedule.MonitoringRecord
import com.safenest.child.data.model.schedule.MonitoringType
import com.safenest.child.data.model.schedule.RecordStatus
import com.safenest.child.data.repository.schedule.ScheduleRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sqrt

@HiltWorker
class ScheduleWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val scheduleRepo: ScheduleRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val childId = inputData.getString(KEY_CHILD_ID) ?: return@withContext Result.failure()
        val typeName = inputData.getString(KEY_MONITORING_TYPE) ?: return@withContext Result.failure()

        val type = try {
            MonitoringType.valueOf(typeName)
        } catch (e: Exception) {
            Log.e(TAG, "Unknown monitoring type: $typeName")
            return@withContext Result.failure()
        }

        val recordId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val pendingRecord = MonitoringRecord(
            recordId = recordId,
            childId = childId,
            type = type,
            scheduledAt = now,
            startedAt = now,
            status = RecordStatus.PENDING
        )
        scheduleRepo.saveRecord(pendingRecord)

        return@withContext try {
            when (type) {
                MonitoringType.AMBIENT_SOUND -> executeAmbientSound(childId, recordId, now)
                MonitoringType.DUAL_CAM_VIDEO -> {
                    saveFailedRecord(childId, recordId, type, now, "Dual cam video is not supported in scheduled mode. Use a command-based capture instead.")
                    Result.success()
                }
                MonitoringType.SCREEN_RECORDING -> {
                    saveFailedRecord(childId, recordId, type, now, "Screen recording is not supported in scheduled mode. Use a command-based capture instead.")
                    Result.success()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Schedule execution failed for $type", e)
            FirebaseCrashlytics.getInstance().recordException(e)
            saveFailedRecord(childId, recordId, type, now, e.message ?: "Unknown error")
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    private suspend fun executeAmbientSound(childId: String, recordId: String, scheduledAt: Long): Result {
        val sampleRate = 44100
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

        var audioRecord: AudioRecord? = null
        val tempFile = File.createTempFile("ambient_schedule_", ".pcm", applicationContext.cacheDir)

        try {
            scheduleRepo.updateRecordStatus(
                childId, recordId, RecordStatus.RECORDING,
                durationMs = RECORD_DURATION_SECONDS * 1000L
            )

            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate, channelConfig, audioFormat, bufferSize
            )

            val allBytes = mutableListOf<Byte>()
            audioRecord.startRecording()
            val endTime = System.currentTimeMillis() + RECORD_DURATION_SECONDS * 1000L
            val buffer = ByteArray(bufferSize)

            while (System.currentTimeMillis() < endTime) {
                val bytesRead = audioRecord.read(buffer, 0, bufferSize)
                if (bytesRead > 0) {
                    for (i in 0 until bytesRead) {
                        allBytes.add(buffer[i])
                    }
                }
            }

            audioRecord.stop()
            audioRecord.release()
            audioRecord = null

            val pcmBytes = allBytes.toByteArray()
            tempFile.writeBytes(pcmBytes)

            val peakDb = calculatePeakDecibels(pcmBytes)
            val avgDb = calculateAvgDecibels(pcmBytes)

            scheduleRepo.updateRecordStatus(
                childId, recordId, RecordStatus.UPLOADING
            )

            val storageRef = FirebaseStorage.getInstance().reference
                .child("children/$childId/ambient_schedule/$recordId.aac")

            storageRef.putFile(android.net.Uri.fromFile(tempFile)).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()

            val endedAt = System.currentTimeMillis()
            scheduleRepo.updateRecordStatus(
                childId, recordId, RecordStatus.COMPLETED,
                fileUrl = downloadUrl,
                fileSize = pcmBytes.size.toLong(),
                durationMs = endedAt - scheduledAt
            )

            scheduleRepo.saveRecord(
                MonitoringRecord(
                    recordId = recordId,
                    childId = childId,
                    type = MonitoringType.AMBIENT_SOUND,
                    scheduledAt = scheduledAt,
                    startedAt = scheduledAt,
                    endedAt = endedAt,
                    durationMs = endedAt - scheduledAt,
                    fileUrl = downloadUrl,
                    fileSize = pcmBytes.size.toLong(),
                    status = RecordStatus.COMPLETED,
                    peakDecibels = peakDb,
                    avgDecibels = avgDb
                )
            )

            Log.d(TAG, "Ambient sound recorded: peak=${peakDb}dB avg=${avgDb}dB")
            return Result.success()
        } finally {
            tempFile.delete()
            try {
                audioRecord?.stop()
                audioRecord?.release()
            } catch (e: Exception) { /* ignore */ }
        }
    }

    private suspend fun saveFailedRecord(
        childId: String,
        recordId: String,
        type: MonitoringType,
        scheduledAt: Long,
        errorMessage: String
    ) {
        scheduleRepo.updateRecordStatus(
            childId, recordId, RecordStatus.FAILED,
            errorMessage = errorMessage
        )
        scheduleRepo.saveRecord(
            MonitoringRecord(
                recordId = recordId,
                childId = childId,
                type = type,
                scheduledAt = scheduledAt,
                startedAt = System.currentTimeMillis(),
                endedAt = System.currentTimeMillis(),
                status = RecordStatus.FAILED,
                errorMessage = errorMessage
            )
        )
    }

    private fun calculatePeakDecibels(pcmBytes: ByteArray): Float {
        if (pcmBytes.size < 2) return 0f
        var peakAmplitude = 0.0
        var i = 0
        while (i < pcmBytes.size - 1) {
            val sample = (pcmBytes[i + 1].toInt() shl 8) or (pcmBytes[i].toInt() and 0xFF)
            val amplitude = abs(sample.toDouble() / Short.MAX_VALUE)
            if (amplitude > peakAmplitude) peakAmplitude = amplitude
            i += 2
        }
        return if (peakAmplitude > 0) (20 * log10(peakAmplitude)).toFloat() else 0f
    }

    private fun calculateAvgDecibels(pcmBytes: ByteArray): Float {
        if (pcmBytes.size < 2) return 0f
        var sumSquares = 0.0
        var count = 0
        var i = 0
        while (i < pcmBytes.size - 1) {
            val sample = (pcmBytes[i + 1].toInt() shl 8) or (pcmBytes[i].toInt() and 0xFF)
            val normalized = sample.toDouble() / Short.MAX_VALUE
            sumSquares += normalized * normalized
            count++
            i += 2
        }
        if (count == 0) return 0f
        val rms = sqrt(sumSquares / count)
        return if (rms > 0) (20 * log10(rms)).toFloat() else 0f
    }

    companion object {
        private const val TAG = "ScheduleWorker"
        const val KEY_CHILD_ID = "child_id"
        const val KEY_MONITORING_TYPE = "monitoring_type"
        private const val RECORD_DURATION_SECONDS = 30
    }
}
