package com.safenest.child.core.capture

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaRecorder
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRecordManager @Inject constructor() {

    suspend fun recordAudio(durationSeconds: Int): File = withContext(Dispatchers.IO) {
        val outputFile = File.createTempFile("ambient_", ".aac")

        val sampleRate = 44100
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

        var audioRecord: AudioRecord? = null
        var mediaCodec: MediaCodec? = null
        var muxer: MediaMuxer? = null

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate, channelConfig, audioFormat, bufferSize
            )

            val mediaFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, 1).apply {
                setInteger(MediaFormat.KEY_BIT_RATE, 128000)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, bufferSize)
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            }

            mediaCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            mediaCodec.configure(mediaFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            mediaCodec.start()

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            audioRecord.startRecording()

            var audioTrackIndex = -1
            val endTime = System.currentTimeMillis() + durationSeconds * 1000L
            val buffer = ByteArray(bufferSize)

            while (System.currentTimeMillis() < endTime) {
                val bytesRead = audioRecord.read(buffer, 0, bufferSize)
                if (bytesRead > 0) {
                    val inputIndex = mediaCodec.dequeueInputBuffer(10000)
                    if (inputIndex >= 0) {
                        val inputBuffer = mediaCodec.getInputBuffer(inputIndex)!!
                        inputBuffer.clear()
                        inputBuffer.put(buffer, 0, bytesRead)
                        mediaCodec.queueInputBuffer(
                            inputIndex, 0, bytesRead,
                            System.nanoTime() / 1000, 0
                        )
                    }

                    val bufferInfo = MediaCodec.BufferInfo()
                    var outputIndex = mediaCodec.dequeueOutputBuffer(bufferInfo, 10000)
                    while (outputIndex >= 0) {
                        if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                            bufferInfo.size = 0
                        }
                        if (bufferInfo.size > 0) {
                            val outputBuffer = mediaCodec.getOutputBuffer(outputIndex)!!
                            if (audioTrackIndex == -1) {
                                audioTrackIndex = muxer.addTrack(mediaCodec.outputFormat)
                                muxer.start()
                            }
                            outputBuffer.position(bufferInfo.offset)
                            outputBuffer.limit(bufferInfo.offset + bufferInfo.size)
                            muxer.writeSampleData(audioTrackIndex, outputBuffer, bufferInfo)
                        }
                        mediaCodec.releaseOutputBuffer(outputIndex, false)
                        outputIndex = mediaCodec.dequeueOutputBuffer(bufferInfo, 0)
                    }
                }
            }

            Log.d(TAG, "Audio recorded: ${durationSeconds}s, file: ${outputFile.length()} bytes")
            outputFile
        } catch (e: Exception) {
            Log.e(TAG, "Audio recording failed", e)
            FirebaseCrashlytics.getInstance().recordException(e)
            outputFile.delete()
            throw e
        } finally {
            try {
                audioRecord?.stop()
                audioRecord?.release()
            } catch (e: Exception) { /* ignore */ }
            try {
                mediaCodec?.stop()
                mediaCodec?.release()
            } catch (e: Exception) { /* ignore */ }
            try {
                muxer?.stop()
                muxer?.release()
            } catch (e: Exception) { /* ignore */ }
        }
    }

    companion object {
        private const val TAG = "AudioRecordManager"
    }
}
