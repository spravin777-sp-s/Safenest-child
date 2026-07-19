package com.safenest.child.core.worker

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.services.MainMonitoringService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class WatchdogWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dataStore: DataStoreManager
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val childId = dataStore.getChildIdSync()
            if (childId == null) {
                Log.d(TAG, "Device not paired yet. Watchdog skipping.")
                return Result.success()
            }
            Log.d(TAG, "Watchdog check: ensuring monitoring service is running...")
            val intent = Intent(applicationContext, MainMonitoringService::class.java)
            applicationContext.startForegroundService(intent)
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to restart service", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "WatchdogWorker"
    }
}
