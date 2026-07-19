$dir = "C:\Users\HP\safenest-child-android\app\src\main\java\com\safenest\child\core\commands\handlers"

$screenshot = @"
package com.safenest.child.core.commands.handlers

import com.safenest.child.core.capture.ScreenCaptureManager
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import com.safenest.child.core.storage.FirebaseStorageManager
import javax.inject.Inject

class ScreenshotCommandHandler @Inject constructor(
    private val screenCaptureManager: ScreenCaptureManager,
    private val storageManager: FirebaseStorageManager,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val bitmap = screenCaptureManager.capture()
            ?: throw Exception("MediaProjection not available. Setup required.")
        val result = storageManager.uploadScreenshot(bitmap)
        firebaseRepo.saveMediaCapture(
            "screenshot", result.downloadUrl,
            "", result.fileSize, 0, "manual"
        )
        firebaseRepo.updateCommandStatus(
            commandId, "done",
            mapOf("storageUrl" to result.downloadUrl, "timestamp" to System.currentTimeMillis())
        )
    }
}
"@
Set-Content -Path "$dir\ScreenshotCommandHandler.kt" -Value $screenshot

$screenRecord = @"
package com.safenest.child.core.commands.handlers

import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import javax.inject.Inject

class ScreenRecordCommandHandler @Inject constructor(
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        firebaseRepo.updateCommandStatus(
            commandId, "done",
            mapOf("note" to "Screen recording requires user consent via notification")
        )
    }
}
"@
Set-Content -Path "$dir\ScreenRecordCommandHandler.kt" -Value $screenRecord

$cameraSnapshot = @"
package com.safenest.child.core.commands.handlers

import android.content.Context
import android.content.Intent
import com.safenest.child.core.capture.CameraCaptureManager
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import com.safenest.child.core.services.MainMonitoringService
import com.safenest.child.core.storage.FirebaseStorageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject

class CameraSnapshotCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cameraCaptureManager: CameraCaptureManager,
    private val storageManager: FirebaseStorageManager,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val promoteIntent = Intent(context, MainMonitoringService::class.java).apply {
            action = MainMonitoringService.ACTION_PROMOTE_CAMERA
        }
        context.startForegroundService(promoteIntent)
        delay(500)

        try {
            val useFront = params["camera"] as? String == "front"
            val bitmap = cameraCaptureManager.capturePhoto(useFront)
                ?: throw Exception("Camera capture failed")
            val result = storageManager.uploadCameraPhoto(bitmap)
            firebaseRepo.saveMediaCapture(
                "camera", result.downloadUrl,
                "", result.fileSize, 0, "manual"
            )
            firebaseRepo.updateCommandStatus(
                commandId, "done",
                mapOf("storageUrl" to result.downloadUrl)
            )
        } finally {
            val revertIntent = Intent(context, MainMonitoringService::class.java).apply {
                action = MainMonitoringService.ACTION_REVERT_DEFAULT
            }
            context.startForegroundService(revertIntent)
        }
    }
}
"@
Set-Content -Path "$dir\CameraSnapshotCommandHandler.kt" -Value $cameraSnapshot

$ambientRecord = @"
package com.safenest.child.core.commands.handlers

import android.content.Context
import android.content.Intent
import com.safenest.child.core.capture.AudioRecordManager
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import com.safenest.child.core.services.MainMonitoringService
import com.safenest.child.core.storage.FirebaseStorageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject

class AmbientRecordCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioRecordManager: AudioRecordManager,
    private val storageManager: FirebaseStorageManager,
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
            val result = storageManager.uploadAudio(audioFile)
            firebaseRepo.saveMediaCapture(
                "ambient", result.downloadUrl,
                "", result.fileSize, durationSec, "manual"
            )
            firebaseRepo.updateCommandStatus(
                commandId, "done",
                mapOf("storageUrl" to result.downloadUrl, "durationSeconds" to durationSec)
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
"@
Set-Content -Path "$dir\AmbientRecordCommandHandler.kt" -Value $ambientRecord

$lockDevice = @"
package com.safenest.child.core.commands.handlers

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import com.safenest.child.core.receivers.DeviceAdminReceiver
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class LockDeviceCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(context, DeviceAdminReceiver::class.java)

        if (dpm.isAdminActive(admin)) {
            dpm.lockNow()
            firebaseRepo.updateCommandStatus(commandId, "done", mapOf("locked" to true))
        } else {
            throw Exception("Device admin not active")
        }
    }
}
"@
Set-Content -Path "$dir\LockDeviceCommandHandler.kt" -Value $lockDevice

$setAppBlock = @"
package com.safenest.child.core.commands.handlers

import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.firebase.FirebaseRepository
import javax.inject.Inject

class SetAppBlockCommandHandler @Inject constructor(
    private val dataStore: DataStoreManager,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val blocked = params["blocked"] as? Boolean ?: false
        @Suppress("UNCHECKED_CAST")
        val apps = (params["apps"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
        dataStore.setBlockedApps(apps)
        dataStore.setMasterBlock(blocked)
        firebaseRepo.updateCommandStatus(
            commandId, "done",
            mapOf("masterBlock" to blocked, "appsBlocked" to apps.size)
        )
    }
}
"@
Set-Content -Path "$dir\SetAppBlockCommandHandler.kt" -Value $setAppBlock

$blockInternet = @"
package com.safenest.child.core.commands.handlers

import android.content.Context
import android.content.Intent
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.enforcement.SafeNestVpnService
import com.safenest.child.core.firebase.FirebaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class BlockInternetCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dataStore: DataStoreManager,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val block = params["block"] as? Boolean ?: false
        dataStore.setInternetBlocked(block)
        val intent = Intent(context, SafeNestVpnService::class.java).apply {
            putExtra("action", if (block) "block_internet" else "allow_internet")
        }
        context.startForegroundService(intent)
        firebaseRepo.updateCommandStatus(
            commandId, "done",
            mapOf("internetBlocked" to block)
        )
    }
}
"@
Set-Content -Path "$dir\BlockInternetCommandHandler.kt" -Value $blockInternet

$sendAlert = @"
package com.safenest.child.core.commands.handlers

import android.content.Context
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SendAlertCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val message = params["message"] as? String ?: return
        val notifManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val notif = androidx.core.app.NotificationCompat.Builder(
            context, com.safenest.child.core.SafeNestChildApp.CHANNEL_PARENT_MSG
        )
            .setContentTitle("Message from parent")
            .setContentText(message)
            .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(message))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)
            .build()
        notifManager.notify(System.currentTimeMillis().toInt(), notif)
        firebaseRepo.updateCommandStatus(
            commandId, "done",
            mapOf("delivered" to true)
        )
    }
}
"@
Set-Content -Path "$dir\SendAlertCommandHandler.kt" -Value $sendAlert

$updateRules = @"
package com.safenest.child.core.commands.handlers

import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.enforcement.RulesManager
import com.safenest.child.core.firebase.FirebaseRepository
import javax.inject.Inject

class UpdateRulesCommandHandler @Inject constructor(
    private val rulesManager: RulesManager,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        rulesManager.refreshFromFirebase()
        firebaseRepo.updateCommandStatus(
            commandId, "done",
            mapOf("rulesUpdated" to true)
        )
    }
}
"@
Set-Content -Path "$dir\UpdateRulesCommandHandler.kt" -Value $updateRules

$forceSync = @"
package com.safenest.child.core.commands.handlers

import android.content.Context
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import com.safenest.child.core.worker.DataUploadWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ForceSyncCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val request = androidx.work.OneTimeWorkRequestBuilder<DataUploadWorker>()
            .setConstraints(
                androidx.work.Constraints.Builder()
                    .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                    .build()
            )
            .build()
        androidx.work.WorkManager.getInstance(context).enqueue(request)
        firebaseRepo.updateCommandStatus(
            commandId, "done",
            mapOf("syncTriggered" to true)
        )
    }
}
"@
Set-Content -Path "$dir\ForceSyncCommandHandler.kt" -Value $forceSync

$playSound = @"
package com.safenest.child.core.commands.handlers

import android.content.Context
import android.media.RingtoneManager
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject

class PlaySoundCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val ringtone = RingtoneManager.getRingtone(
            context, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        )
        ringtone?.play()
        delay(5000)
        ringtone?.stop()
        firebaseRepo.updateCommandStatus(
            commandId, "done",
            mapOf("played" to true)
        )
    }
}
"@
Set-Content -Path "$dir\PlaySoundCommandHandler.kt" -Value $playSound

$requestLocation = @"
package com.safenest.child.core.commands.handlers

import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import javax.inject.Inject

class RequestLocationCommandHandler @Inject constructor(
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        firebaseRepo.updateCommandStatus(
            commandId, "done",
            mapOf("note" to "Location auto-updates every 30 seconds")
        )
    }
}
"@
Set-Content -Path "$dir\RequestLocationCommandHandler.kt" -Value $requestLocation

$commandModule = @"
package com.safenest.child.core.commands

import com.safenest.child.core.commands.handlers.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap
import dagger.multibindings.StringKey

@Module
@InstallIn(SingletonComponent::class)
abstract class CommandModule {

    @Binds
    @IntoMap
    @StringKey("screenshot")
    abstract fun bindScreenshotCommand(handler: ScreenshotCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("screenRecord")
    abstract fun bindScreenRecordCommand(handler: ScreenRecordCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("cameraSnapshot")
    abstract fun bindCameraSnapshotCommand(handler: CameraSnapshotCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("ambientRecord")
    abstract fun bindAmbientRecordCommand(handler: AmbientRecordCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("lockDevice")
    abstract fun bindLockDeviceCommand(handler: LockDeviceCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("setAppBlock")
    abstract fun bindSetAppBlockCommand(handler: SetAppBlockCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("blockInternet")
    abstract fun bindBlockInternetCommand(handler: BlockInternetCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("sendAlert")
    abstract fun bindSendAlertCommand(handler: SendAlertCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("updateRules")
    abstract fun bindUpdateRulesCommand(handler: UpdateRulesCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("forceSync")
    abstract fun bindForceSyncCommand(handler: ForceSyncCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("playSound")
    abstract fun bindPlaySoundCommand(handler: PlaySoundCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("requestLocation")
    abstract fun bindRequestLocationCommand(handler: RequestLocationCommandHandler): CommandHandler
}
"@
Set-Content -Path "C:\Users\HP\safenest-child-android\app\src\main\java\com\safenest\child\core\commands\CommandModule.kt" -Value $commandModule
