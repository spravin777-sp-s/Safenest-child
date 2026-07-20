package com.safenest.child.core.commands.handlers

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.supabase.SupabaseRepository
import com.safenest.child.core.receivers.DeviceAdminReceiver
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class LockDeviceCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(context, DeviceAdminReceiver::class.java)

        if (dpm.isAdminActive(admin)) {
            dpm.lockNow()
//             supabaseRepo.updateCommandStatus(commandId, "done", mapOf("locked" to true))
        } else {
            throw Exception("Device admin not active")
        }
    }
}
