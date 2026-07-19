package com.safenest.child.monitoring.health

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthMonitor @Inject constructor(
    private val context: Context
) {
    private val _healthData = MutableStateFlow(HealthData())
    val healthData: StateFlow<HealthData> = _healthData.asStateFlow()

    fun updateHealthStatus() {
        Log.d(TAG, "Updating Device Health Status...")
        val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { ifilter ->
            context.registerReceiver(null, ifilter)
        }

        // Battery Logic
        val status: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging: Boolean = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL

        val level: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (scale > 0) (level * 100 / scale.toFloat()).toInt() else 0

        // Network Logic
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        
        var networkType = "Offline"
        if (capabilities != null) {
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                networkType = "WiFi"
            } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                networkType = "Cellular"
            }
        }

        val newData = HealthData(
            batteryLevel = batteryPct,
            isCharging = isCharging,
            networkType = networkType,
            osVersion = Build.VERSION.RELEASE,
            deviceModel = Build.MODEL
        )

        _healthData.value = newData
        Log.d(TAG, "Health updated: Battery=$batteryPct%, Charging=$isCharging, Net=$networkType")
        
        // In the full architecture, this data is periodically written to the Realtime DB 'status' node.
    }

    companion object {
        private const val TAG = "HealthMonitor"
    }
}

data class HealthData(
    val batteryLevel: Int = 0,
    val isCharging: Boolean = false,
    val networkType: String = "Unknown",
    val osVersion: String = "",
    val deviceModel: String = ""
)
