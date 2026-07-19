package com.safenest.child.schedule

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.safenest.child.data.model.schedule.MonitoringSchedule
import com.safenest.child.data.model.schedule.MonitoringType
import java.util.concurrent.TimeUnit

object ScheduleManager {

    private const val TAG = "ScheduleManager"
    private const val MIN_INTERVAL_MINUTES = 15L

    fun syncSchedules(context: Context, childId: String, schedules: List<MonitoringSchedule>) {
        val wm = WorkManager.getInstance(context)

        val enabledTypes = schedules.filter { it.enabled }.map { it.type }

        for (type in MonitoringType.values()) {
            val tag = "schedule_${type.firestoreKey}"
            if (type in enabledTypes) {
                val schedule = schedules.first { it.type == type }
                val intervalMinutes = maxOf(schedule.intervalMinutes.toLong(), MIN_INTERVAL_MINUTES)
                val request = PeriodicWorkRequestBuilder<ScheduleWorker>(intervalMinutes, TimeUnit.MINUTES)
                    .setInputData(
                        workDataOf(
                            ScheduleWorker.KEY_CHILD_ID to childId,
                            ScheduleWorker.KEY_MONITORING_TYPE to type.name
                        )
                    )
                    .addTag(tag)
                    .setConstraints(
                        Constraints.Builder()
                            .setRequiresBatteryNotLow(false)
                            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                            .build()
                    )
                    .build()

                wm.enqueueUniquePeriodicWork(
                    tag,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
                Log.d(TAG, "Scheduled $type every $intervalMinutes min")
            } else {
                wm.cancelAllWorkByTag(tag)
                Log.d(TAG, "Cancelled schedule for $type")
            }
        }
    }

    fun cancelAll(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag("schedule_sync")
        for (type in MonitoringType.values()) {
            WorkManager.getInstance(context).cancelAllWorkByTag("schedule_${type.firestoreKey}")
        }
        Log.d(TAG, "All schedule workers cancelled")
    }
}
