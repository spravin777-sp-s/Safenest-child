package com.safenest.child.core.commands

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object GlobalCommandScope : CoroutineScope by CoroutineScope(SupervisorJob() + Dispatchers.IO) {
    fun launchCommand(block: suspend CoroutineScope.() -> Unit) = launch { block() }
}
