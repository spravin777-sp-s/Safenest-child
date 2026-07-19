package com.safenest.child.core.commands.handlers

import android.content.Context
import android.util.Log
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.commands.CommandExecutor
import com.safenest.child.core.firebase.FirebaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Provider

class ScheduleTaskCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseRepo: FirebaseRepository,
    private val commandExecutorProvider: Provider<CommandExecutor>
) : CommandHandler {

    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val scheduleType = params["scheduleType"] as? String ?: return
        val startTimeStr = params["startTime"] as? String ?: "12:00 AM"
        val endTimeStr = params["endTime"] as? String ?: "11:59 PM"
        val intervalSeconds = (params["intervalSeconds"] as? Number)?.toInt() ?: 300
        val durationSeconds = (params["durationSeconds"] as? Number)?.toInt() ?: 30

        firebaseRepo.updateCommandStatus(commandId, "executing", mapOf("status" to "waiting for start time"))

        com.safenest.child.core.commands.GlobalCommandScope.launchCommand {
            try {
                // simple time matching
                while (true) {
                    val now = Calendar.getInstance()
                    val format = SimpleDateFormat("h:mm a", Locale.US)
                    val currentTimeStr = format.format(now.time)

                    val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
                    val startMinutes = parseTimeStr(startTimeStr)
                    val endMinutes = parseTimeStr(endTimeStr)

                    val isWithinWindow = if (startMinutes <= endMinutes) {
                        currentMinutes in startMinutes..endMinutes
                    } else {
                        currentMinutes >= startMinutes || currentMinutes <= endMinutes
                    }

                    if (isWithinWindow) {
                        firebaseRepo.updateCommandStatus(commandId, "executing", mapOf("status" to "running task"))
                        
                        // Execute the corresponding sub-command
                        when (scheduleType) {
                            "camera" -> {
                                commandExecutorProvider.get().execute(
                                    commandId + "_sub",
                                    "cameraSnapshot",
                                    mapOf("camera" to "front")
                                )
                            }
                            "video" -> {
                                commandExecutorProvider.get().execute(
                                    commandId + "_sub",
                                    "scheduledVideo",
                                    mapOf("durationSeconds" to durationSeconds, "captureFront" to true, "captureBack" to true)
                                )
                            }
                            "ambient" -> {
                                commandExecutorProvider.get().execute(
                                    commandId + "_sub",
                                    "scheduledAmbient",
                                    mapOf("intervalSeconds" to intervalSeconds, "totalRecordings" to 1, "recordingDuration" to durationSeconds)
                                )
                            }
                            "screenshot" -> {
                                commandExecutorProvider.get().execute(
                                    commandId + "_sub",
                                    "screenshot",
                                    mapOf<String, Any>()
                                )
                            }
                        }
                    }

                    delay(intervalSeconds * 1000L)
                }
            } catch (e: Exception) {
                firebaseRepo.updateCommandStatus(commandId, "failed", mapOf("error" to (e.message ?: "Unknown error")))
            }
        }
    }

    private fun parseTimeStr(time: String): Int {
        try {
            val format = SimpleDateFormat("h:mm a", Locale.US)
            val date = format.parse(time) ?: return 0
            val cal = Calendar.getInstance().apply { setTime(date) }
            return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        } catch (e: Exception) {
            return 0
        }
    }
}
