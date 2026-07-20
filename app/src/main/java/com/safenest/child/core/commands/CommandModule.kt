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
//     abstract fun bindLockDeviceCommand(handler: LockDeviceCommand): CommandHandler: CommandHandler: CommandHandler

    @Binds
    @IntoMap
    @StringKey("setAppBlock")
//     abstract fun bindSetAppBlockCommand(handler: SetAppBlockCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("blockInternet")
//     abstract fun bindBlockInternetCommand(handler: BlockInternetCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("sendAlert")
//     abstract fun bindSendAlertCommand(handler: SendAlertCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("updateRules")
//     abstract fun bindUpdateRulesCommand(handler: UpdateRulesCommandHandler): CommandHandler

    @Binds
    @IntoMap
    @StringKey("forceSync")
//     abstract fun bindForceSyncCommand(handler: ForceSyncCommandHandler): CommandHandler

    @Binds
//     @IntoMap
//     @StringKey("playSound")
//     abstract fun bindPlaySoundCommand(handler: PlaySoundCommandHandler): CommandHandler

//     @Binds
//     @IntoMap
//     @StringKey("requestLocation")
//     abstract fun bindRequestLocationCommand(handler: RequestLocationCommandHandler): CommandHandler

//     @Binds
//     @IntoMap
//     @StringKey("scheduledCamera")
//     abstract fun bindScheduledCameraCommand(handler: ScheduledCameraCommandHandler): CommandHandler

//     @Binds
//     @IntoMap
//     @StringKey("scheduledVideo")
//     abstract fun bindScheduledVideoCommand(handler: ScheduledVideoCommandHandler): CommandHandler

//     @Binds
//     @IntoMap
//     @StringKey("scheduledAmbient")
//     abstract fun bindScheduledAmbientCommand(handler: ScheduledAmbientCommandHandler): CommandHandler

//     @Binds
//     @IntoMap
//     @StringKey("liveActivity")
//     abstract fun bindLiveActivityCommand(handler: LiveCommandHandler): CommandHandler

//     @Binds
//     @IntoMap
//     @StringKey("schedule_task")
//     abstract fun bindScheduleTaskCommand(handler: ScheduleTaskCommandHandler): CommandHandler
}
