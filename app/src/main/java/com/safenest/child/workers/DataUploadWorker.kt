package com.safenest.child.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safenest.child.data.remote.SupabaseManager

class DataUploadWorker(
    context: Context,
    params: WorkerParameters,
    private val supabaseManager: SupabaseManager
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val syncType = inputData.getString("syncType") ?: "regular"
        // Stub implementation
        return Result.success()
    }
}
