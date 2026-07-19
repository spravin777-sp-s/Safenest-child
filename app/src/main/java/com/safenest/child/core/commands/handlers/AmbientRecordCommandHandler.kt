package com.safenest.child.core.commands.handlers

import android.content.Context
import android.content.Intent
import com.safenest.child.core.capture.AudioRecordManager
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import com.safenest.child.core.services.MainMonitoringService
import com.safenest.child.data.remote.CloudinaryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject

class AmbientRecordCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioRecordManager: AudioRecordManager,
    private val cloudinaryManager: CloudinaryManager,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val promoteIntent = Intent(context, MainMonitoringService::class.java).apply {
            action = MainMonitoringService.ACTION_PROMOTE_MICROPHONE
        }
        context.startForegroundService(promoteIntent)
        delay(500)

        try {
            val durationSec = (params["durationSeconds"] as? Number)?.toInt() ?: 30
            val audioFile = audioRecordManager.recordAudio(durationSec)
            val result = cloudinaryManager.uploadAudio(audioFile, isSos = false)
            firebaseRepo.saveMediaCapture(
                "ambient", result.secureUrl,
                "", result.fileSize, durationSec, "manual"
            )
            firebaseRepo.updateCommandStatus(
                commandId, "done",
                mapOf("storageUrl" to result.secureUrl, "durationSeconds" to durationSec)
            )
            audioFile.delete()
        } finally {
            val revertIntent = Intent(context, MainMonitoringService::class.java).apply {
                action = MainMonitoringService.ACTION_REVERT_DEFAULT
            }
            context.startForegroundService(revertIntent)
        }
    }
}
