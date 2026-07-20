package com.safenest.child.core.commands.handlers

import android.content.Context
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SendAlertCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val message = params["message"] as? String ?: return
        val notifManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val notif = androidx.core.app.NotificationCompat.Builder(
            context, com.safenest.child.core.SafeNestChildApp.CHANNEL_PARENT_MSG
        )
            .setContentTitle("Message from parent")
            .setContentText(message)
            .setStyle(androidx.core.app.NotificationCompat.BigTextStyle().bigText(message))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)
            .build()
        notifManager.notify(System.currentTimeMillis().toInt(), notif)
        supabaseRepo.updateCommandStatus(
            commandId, "done",
//             mapOf("delivered" to true)
        )
    }
}
