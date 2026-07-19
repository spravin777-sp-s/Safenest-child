package com.safenest.child.core.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.services.MainMonitoringService
import com.safenest.child.core.worker.DataUploadWorker
import com.safenest.child.core.worker.WatchdogWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in listOf(
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            "com.htc.intent.action.QUICKBOOT_POWERON"
        )) return

        val dataStoreManager = DataStoreManager(context.applicationContext)
        val childId = kotlinx.coroutines.runBlocking {
            try {
                dataStoreManager.getChildIdSync()
            } catch (e: Exception) {
                null
            }
        }

        if (childId == null) {
            Log.d(TAG, "Not set up yet, skipping boot start")
            return
        }

        Log.d(TAG, "Boot completed - starting monitoring service")

        try {
            ContextCompat.startForegroundService(
                context, Intent(context, MainMonitoringService::class.java)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start service on boot", e)
        }

        val wm = WorkManager.getInstance(context)
        wm.enqueueUniquePeriodicWork(
            "data_upload",
            ExistingPeriodicWorkPolicy.UPDATE,
            PeriodicWorkRequestBuilder<DataUploadWorker>(5, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setBackoffCriteria(androidx.work.BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
                .build()
        )
        wm.enqueueUniquePeriodicWork(
            "watchdog",
            ExistingPeriodicWorkPolicy.UPDATE,
            PeriodicWorkRequestBuilder<WatchdogWorker>(15, TimeUnit.MINUTES).build()
        )

        Log.d(TAG, "WorkManager tasks scheduled")
    }

    companion object {
        private const val TAG = "BootReceiver"
    }
}
