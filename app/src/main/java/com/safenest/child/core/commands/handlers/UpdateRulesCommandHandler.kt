package com.safenest.child.core.commands.handlers

import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.enforcement.RulesManager
import com.safenest.child.core.supabase.SupabaseRepository
import javax.inject.Inject

class UpdateRulesCommandHandler @Inject constructor(
    private val rulesManager: RulesManager,
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        rulesManager.refreshFromFirebase()
        supabaseRepo.updateCommandStatus(
            commandId, "done",
//             mapOf("rulesUpdated" to true)
        )
    }
}
