package com.safenest.child.core.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safenest.child.core.firebase.DailyReportGenerator
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class DailyReportWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val reportGenerator: DailyReportGenerator
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            Log.d(TAG, "Generating daily report...")
            reportGenerator.generateAndSave()
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate daily report", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "DailyReportWorker"
    }
}
