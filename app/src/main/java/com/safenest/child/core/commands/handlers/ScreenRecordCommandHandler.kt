package com.safenest.child.core.commands.handlers

import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.supabase.SupabaseRepository
import javax.inject.Inject

class ScreenRecordCommandHandler @Inject constructor(
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        supabaseRepo.updateCommandStatus(
            commandId, "done",
//             mapOf("note" to "Screen recording requires user consent via notification")
        )
    }
}
