package com.safenest.child.core.commands.handlers

import android.content.Context
import android.content.Intent
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.enforcement.SafeNestVpnService
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class BlockInternetCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dataStore: DataStoreManager,
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val block = params["block"] as? Boolean ?: false
        dataStore.setInternetBlocked(block)
        val intent = Intent(context, SafeNestVpnService::class.java).apply {
            putExtra("action", if (block) "block_internet" else "allow_internet")
        }
        context.startForegroundService(intent)
        supabaseRepo.updateCommandStatus(
            commandId, "done",
//             mapOf("internetBlocked" to block)
        )
    }
}
