package com.safenest.child.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.safenest.child.core.data.DataStoreManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class ScheduleBootReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in listOf(
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            "com.htc.intent.action.QUICKBOOT_POWERON"
        )) return

        val pendingResult = goAsync()
        scope.launch {
            try {
                val dataStore = DataStoreManager(context.applicationContext)
                val childId = dataStore.getChildIdSync()

                if (childId == null) {
                    Log.d(TAG, "Not paired yet, skipping schedule sync on boot")
                    return@launch
                }

                val wm = WorkManager.getInstance(context)
                val request = PeriodicWorkRequestBuilder<ScheduleSyncWorker>(
                    SYNC_INTERVAL_MINUTES, TimeUnit.MINUTES
                ).setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                ).build()

                wm.enqueueUniquePeriodicWork(
                    SCHEDULE_SYNC_WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )

                Log.d(TAG, "Schedule sync worker re-queued on boot")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to re-queue schedule sync on boot", e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "ScheduleBootReceiver"
        private const val SCHEDULE_SYNC_WORK_NAME = "schedule_sync"
        private const val SYNC_INTERVAL_MINUTES = 30L
    }
}
