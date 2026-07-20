package com.safenest.child.core.commands.handlers

import android.app.admin.DevicePolicyManager
import android.content.Context
import com.safenest.child.core.commands.CommandHandler
import javax.inject.Inject

class WipeDataCommandHandler @Inject constructor(
    private val context: Context,
    private val devicePolicyManager: DevicePolicyManager
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        try {
            // ONLY execute if we have device admin rights
            devicePolicyManager.wipeData(DevicePolicyManager.WIPE_EXTERNAL_STORAGE)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
