package com.safenest.child.core.worker
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
class DailyReportWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = Result.success()
}
