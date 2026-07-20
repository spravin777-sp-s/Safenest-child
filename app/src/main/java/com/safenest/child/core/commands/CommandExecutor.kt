package com.safenest.child.core.commands

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.supabase.SupabaseRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommandExecutor @Inject constructor(
    private val supabaseRepo: SupabaseRepository,
    private val commandHandlers: Map<String, @JvmSuppressWildcards CommandHandler>
) {
    suspend fun execute(commandId: String, type: String, params: Map<String, Any>) {
        try {
            supabaseRepo.updateCommandStatus(commandId, "executing")

            val handler = commandHandlers[type]
            if (handler != null) {
                handler.execute(commandId, params)
            } else {
                supabaseRepo.updateCommandStatus(
                    commandId, "failed",
//                     mapOf("error" to "Unknown command: $type")
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Command execution failed for type: $type", e)
            FirebaseCrashlytics.getInstance().recordException(e)
            supabaseRepo.updateCommandStatus(
                commandId, "failed",
//                 mapOf("error" to (e.message ?: "Execution failed"))
            )
        }
    }

    companion object {
        private const val TAG = "CommandExecutor"
    }
}
