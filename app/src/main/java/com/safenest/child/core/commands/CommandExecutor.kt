package com.safenest.child.core.commands
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class CommandExecutor @Inject constructor() {
    suspend fun execute(commandId: String, type: String, params: Map<String, Any>) {}
}
