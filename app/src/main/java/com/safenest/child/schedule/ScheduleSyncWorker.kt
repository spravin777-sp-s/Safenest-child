package com.safenest.child.schedule

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.data.repository.schedule.ScheduleRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ScheduleSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dataStore: DataStoreManager,
    private val scheduleRepo: ScheduleRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val childId = dataStore.getChildIdSync() ?: return Result.failure()

        return try {
            val schedulesResult = scheduleRepo.getAllSchedules(childId)
            if (schedulesResult.isFailure) {
                Log.e(TAG, "Failed to load schedules", schedulesResult.exceptionOrNull())
                return if (runAttemptCount < 3) Result.retry() else Result.failure()
            }

            val schedules = schedulesResult.getOrNull() ?: emptyList()
            ScheduleManager.syncSchedules(applicationContext, childId, schedules)
            Log.d(TAG, "Synced ${schedules.size} schedules")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Schedule sync failed", e)
            FirebaseCrashlytics.getInstance().recordException(e)
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        private const val TAG = "ScheduleSyncWorker"
    }
}
