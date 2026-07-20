package com.safenest.child.core.commands.handlers

import android.content.Context
import android.media.RingtoneManager
import com.safenest.child.core.commands.CommandHandler
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject

class PlaySoundCommandHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository
) : CommandHandler {
    override suspend fun execute(commandId: String, params: Map<String, Any>) {
        val ringtone = RingtoneManager.getRingtone(
            context, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        )
        ringtone?.play()
        delay(5000)
        ringtone?.stop()
        supabaseRepo.updateCommandStatus(
            commandId, "done",
//             mapOf("played" to true)
        )
    }
}
