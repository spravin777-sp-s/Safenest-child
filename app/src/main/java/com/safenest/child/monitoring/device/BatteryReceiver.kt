package com.safenest.child.monitoring.device

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BatteryReceiver : BroadcastReceiver() {

    @Inject lateinit var supabaseRepo: SupabaseRepository

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BATTERY_CHANGED) return

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale < 0) return

        val pct = (level * 100 / scale.toFloat()).toInt()
        val charging = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ==
            BatteryManager.BATTERY_STATUS_CHARGING

        val pendingResult = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        scope.launch {
            try {
//                 supabaseRepo.updateStatus(
                    mapOf(
                        "batteryLevel" to pct,
                        "batteryCharging" to charging
                    )
//                 )

                if (pct <= 10) {
//                     supabaseRepo.createAlert(
//                         type = "low_battery",
//                         severity = "warning",
//                         title = "Battery Low",
//                         description = "Child device battery is at $pct%",
//                         sourceApp = "system",
// //                         sourceData = mapOf("level" to pct)
//                     )
//                     supabaseRepo.saveDeviceEvent("low_battery", mapOf("level" to pct))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error updating battery from receiver", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "BatteryReceiver"
    }
}
