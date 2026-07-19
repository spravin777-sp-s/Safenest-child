package com.safenest.child.core.commands

interface CommandHandler {
    suspend fun execute(commandId: String, params: Map<String, Any>)
}
