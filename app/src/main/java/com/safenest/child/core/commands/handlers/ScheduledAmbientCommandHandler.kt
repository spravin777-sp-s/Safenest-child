package com.safenest.child.core.commands.handlers

import android.content.Context
import android.content.Intent
import com.safenest.child.core.capture.AudioRecordManager
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.supabase.SupabaseRepository
import com.safenest.child.core.services.MainMonitoringService
import com.safenest.child.data.remote.CloudinaryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject

class ScheduledAmbientCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioRecordManager: AudioRecordManager,
    private val cloudinaryManager: CloudinaryManager,
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val intervalSeconds = (params["intervalSeconds"] as? Number)?.toInt() ?: 60
        val totalRecordings = (params["totalRecordings"] as? Number)?.toInt() ?: 5
        val recordingDuration = (params["recordingDuration"] as? Number)?.toInt() ?: 30

        supabaseRepo.updateCommandStatus(commandId, "executing")

        com.safenest.child.core.commands.GlobalCommandScope.launchCommand {
            val promoteIntent = Intent(context, MainMonitoringService::class.java).apply {
                action = MainMonitoringService.ACTION_PROMOTE_MICROPHONE
            }
            context.startForegroundService(promoteIntent)
            delay(500)

            try {
                for (i in 1..totalRecordings) {
                    try {
                        val audioFile = audioRecordManager.recordAudio(recordingDuration)
                        val result = cloudinaryManager.uploadAudio(audioFile, isSos = false)
//                         supabaseRepo.saveMediaCapture("scheduled_ambient", result.secureUrl, "", result.fileSize, recordingDuration, "scheduled")
                        audioFile.delete()

                        supabaseRepo.updateCommandStatus(commandId, "executing",
                            org.json.JSONObject(mapOf("progress" to "$i/$totalRecordings", "currentRecording" to i) as Map<*, *>).toString())

                        if (i < totalRecordings) delay(intervalSeconds * 1000L)
                    } catch (e: Exception) {
                        supabaseRepo.updateCommandStatus(commandId, "failed",
                            org.json.JSONObject(mapOf("error" to "Recording $i failed: ${e.message}", "completedRecordings" to (i - 1)) as Map<*, *>).toString())
                        return@launchCommand
                    }
                }

                supabaseRepo.updateCommandStatus(commandId, "done",
                    org.json.JSONObject(mapOf("totalRecordings" to totalRecordings, "intervalSeconds" to intervalSeconds, "recordingDuration" to recordingDuration) as Map<*, *>).toString())
            } finally {
                val revertIntent = Intent(context, MainMonitoringService::class.java).apply {
                    action = MainMonitoringService.ACTION_REVERT_DEFAULT
                }
                context.startForegroundService(revertIntent)
            }
        }
    }
}
