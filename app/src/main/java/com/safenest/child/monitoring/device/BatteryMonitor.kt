package com.safenest.child.monitoring.device

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BatteryMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository,
    private val db: SafeNestDatabase,
    private val dataStore: DataStoreManager
) {
    private var batteryReceiver: BroadcastReceiver? = null
    private var scope: CoroutineScope? = null
    private var lastAlertedLevel = -1

    fun start(coroutineScope: CoroutineScope) {
        scope = coroutineScope
        Log.d(TAG, "Starting Battery Monitor...")

        // Update status immediately
        updateBatteryStatus()

        // Register battery receiver dynamically for real-time status updates
        batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == Intent.ACTION_BATTERY_CHANGED) {
                    processBatteryIntent(intent)
                }
            }
        }

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(batteryReceiver, filter)
    }

    private fun updateBatteryStatus() {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val intent = context.registerReceiver(null, filter)
        if (intent != null) {
            processBatteryIntent(intent)
        }
    }

    private fun processBatteryIntent(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0) return

        val pct = (level * 100 / scale.toFloat()).toInt()
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

        scope?.launch(Dispatchers.IO) {
            try {
                supabaseRepo.updateBattery(pct, isCharging)

                if (pct <= 10 && pct != lastAlertedLevel) {
                    lastAlertedLevel = pct
                    val childId = dataStore.getChildIdSync() ?: return@launch
                    
                    db.eventDao().insert(
                        DeviceEventEntity(
                            childId = childId,
                            type = "low_battery",
                            detail = "Battery level is critically low: $pct%",
                            timestamp = System.currentTimeMillis()
                        )
                    )

                    supabaseRepo.saveDeviceEvent("low_battery", mapOf("level" to pct))
                    supabaseRepo.createAlert(
                        type = "battery_critical",
                        severity = "warning",
                        title = "Battery critically low",
                        description = "Child device battery is at $pct%",
                        sourceApp = "system"
                    )
                } else if (pct > 10) {
                    lastAlertedLevel = -1 // Reset alert trigger when charged above 10%
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to update battery status in Firebase", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    fun stop() {
        Log.d(TAG, "Stopping Battery Monitor...")
        try {
            batteryReceiver?.let {
                context.unregisterReceiver(it)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Receiver not registered or already unregistered", e)
        }
        batteryReceiver = null
    }

    companion object {
        private const val TAG = "BatteryMonitor"
    }
}
