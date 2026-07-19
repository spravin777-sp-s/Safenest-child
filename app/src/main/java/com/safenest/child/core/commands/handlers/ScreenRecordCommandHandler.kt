package com.safenest.child.core.commands.handlers

import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.firebase.FirebaseRepository
import javax.inject.Inject

class ScreenRecordCommandHandler @Inject constructor(
    private val firebaseRepo: FirebaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        firebaseRepo.updateCommandStatus(
            commandId, "done",
            mapOf("note" to "Screen recording requires user consent via notification")
        )
    }
}
