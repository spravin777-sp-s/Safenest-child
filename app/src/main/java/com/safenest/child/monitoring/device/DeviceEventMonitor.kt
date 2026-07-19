package com.safenest.child.monitoring.device

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.telephony.TelephonyManager
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceEventMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository,
    private val db: SafeNestDatabase,
    private val dataStore: DataStoreManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var receiver: android.content.BroadcastReceiver? = null

    fun start() {
        Log.d(TAG, "Starting Device Event Monitor...")
        updateBatteryStatus()
        registerDeviceEventReceivers()
    }

    private fun registerDeviceEventReceives() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction("android.intent.action.ACTION_POWER_CONNECTED")
            addAction("android.intent.action.ACTION_POWER_DISCONNECTED")
            addAction("android.intent.action.BATTERY_LOW")
            addAction("android.intent.action.SIM_STATE_CHANGED")
        }

        receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                when (intent.action) {
                    Intent.ACTION_SCREEN_ON -> {
                        scope.launch {
                            supabaseRepo.updateScreenOn(true)
                            supabaseRepo.saveDeviceEvent("screen_on", mapOf("event" to "User turned screen on"))
                        }
                    }
                    Intent.ACTION_SCREEN_OFF -> {
                        scope.launch {
                            supabaseRepo.updateScreenOn(false)
                            supabaseRepo.saveDeviceEvent("screen_off", mapOf("event" to "User turned screen off"))
                        }
                    }
                    Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                        val enabled = intent.getBooleanExtra("state", false)
                        scope.launch {
                            supabaseRepo.saveDeviceEvent(
                                "airplane_mode",
                                mapOf("enabled" to enabled)
                            )
                            if (enabled) {
                                supabaseRepo.updateStatus(
                                    mapOf("online" to false, "networkType" to "airplane_mode")
                                )
                            }
                        }
                    }
                    "android.intent.action.ACTION_POWER_CONNECTED" -> {
                        scope.launch {
                            supabaseRepo.saveDeviceEvent(
                                "charging_started", mapOf("charging" to true)
                            )
                        }
                    }
                    "android.intent.action.ACTION_POWER_DISCONNECTED" -> {
                        scope.launch {
                            supabaseRepo.saveDeviceEvent(
                                "charging_stopped", mapOf("charging" to false)
                            )
                        }
                    }
                    "android.intent.action.BATTERY_LOW" -> {
                        scope.launch {
                            supabaseRepo.saveDeviceEvent("low_battery", mapOf())
                            supabaseRepo.createAlert(
                                type = "low_battery",
                                severity = "warning",
                                title = "Battery Low",
                                description = "Child device battery is low",
                                sourceApp = "system"
                            )
                        }
                    }
                    "android.intent.action.SIM_STATE_CHANGED" -> {
                        val state = intent.getStringExtra("ss")
                        if (state == "LOADED") {
                            scope.launch {
                                val tm = ctx.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
                                @Suppress("DEPRECATION")
                                val newNumber = try {
                                    tm.line1Number ?: "Unknown"
                                } catch (e: SecurityException) {
                                    "Permission Denied"
                                }
                                supabaseRepo.saveDeviceEvent("sim_changed", mapOf("newNumber" to newNumber))
                                supabaseRepo.createAlert(
                                    type = "sim_changed",
                                    severity = "critical",
                                    title = "SIM Card Changed",
                                    description = "A new SIM card was loaded on the device",
                                    sourceApp = "system",
                                    sourceData = mapOf("newNumber" to newNumber)
                                )
                            }
                        }
                    }
                }
            }
        }

        context.registerReceiver(receiver, filter)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(
                    network: android.net.Network,
                    caps: NetworkCapabilities
                ) {
                    val isVpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                    if (isVpn) {
                        scope.launch {
                            supabaseRepo.saveDeviceEvent("vpn_detected", mapOf("active" to true))
                            supabaseRepo.createAlert(
                                type = "vpn_detected",
                                severity = "warning",
                                title = "VPN Detected",
                                description = "Child device is using a VPN",
                                sourceApp = "system",
                                sourceData = mapOf("vpnApp" to "VPN")
                            )
                        }
                    }

                    val networkType = when {
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
                        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
                        else -> "none"
                    }
                    scope.launch {
                        supabaseRepo.updateStatus(mapOf("networkType" to networkType))
                    }
                }
            })
        }
    }

    private fun registerDeviceEventReceivers() {
        registerDeviceEventReceives()
    }

    fun updateBatteryStatus() {
        scope.launch {
            try {
                val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { ifilter ->
                    context.registerReceiver(null, ifilter)
                }

                val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
                val batteryPct = if (scale > 0) (level * 100 / scale.toFloat()).toInt() else 0

                val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL

                supabaseRepo.updateStatus(
                    mapOf(
                        "batteryLevel" to batteryPct,
                        "batteryCharging" to isCharging
                    )
                )

                if (batteryPct < 10) {
                    val childId = dataStore.getChildIdSync() ?: return@launch
                    db.eventDao().insert(
                        DeviceEventEntity(
                            childId = childId,
                            type = "battery_critical",
                            detail = "Battery level: $batteryPct%",
                            timestamp = System.currentTimeMillis(),
                            isUploaded = false
                        )
                    )
                    try {
                        supabaseRepo.createAlert(
                            type = "low_battery",
                            severity = "warning",
                            title = "Battery Low",
                            description = "Battery level is at $batteryPct%",
                            sourceApp = "system",
                            sourceData = mapOf("level" to batteryPct)
                        )
                    } catch (e: Exception) {
                        Log.w(TAG, "Firebase alert failed, buffered in Room", e)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error updating battery status", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    fun stop() {
        try {
            receiver?.let { context.unregisterReceiver(it) }
            receiver = null
        } catch (e: Exception) {
            // Already unregistered
        }
        Log.d(TAG, "Stopping Device Event Monitor...")
    }

    companion object {
        private const val TAG = "DeviceEventMonitor"
    }
}
