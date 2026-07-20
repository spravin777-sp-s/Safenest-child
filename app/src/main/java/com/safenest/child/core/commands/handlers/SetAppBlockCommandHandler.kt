package com.safenest.child.core.commands.handlers

import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.supabase.SupabaseRepository
import javax.inject.Inject

class SetAppBlockCommandHandler @Inject constructor(
    private val dataStore: DataStoreManager,
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val blocked = params["blocked"] as? Boolean ?: false
        @Suppress("UNCHECKED_CAST")
        val apps = (params["apps"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
        dataStore.setBlockedApps(apps)
        dataStore.setMasterBlock(blocked)
        supabaseRepo.updateCommandStatus(
            commandId, "done",
//             mapOf("masterBlock" to blocked, "appsBlocked" to apps.size)
        )
    }
}
