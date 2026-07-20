package com.safenest.child.core.commands.handlers

import android.content.Context
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.supabase.SupabaseRepository
import com.safenest.child.core.worker.DataUploadWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ForceSyncCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val request = androidx.work.OneTimeWorkRequestBuilder<DataUploadWorker>()
            .setConstraints(
                androidx.work.Constraints.Builder()
                    .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                    .build()
            )
            .build()
        androidx.work.WorkManager.getInstance(context).enqueue(request)
        supabaseRepo.updateCommandStatus(
            commandId, "done",
//             mapOf("syncTriggered" to true)
        )
    }
}
