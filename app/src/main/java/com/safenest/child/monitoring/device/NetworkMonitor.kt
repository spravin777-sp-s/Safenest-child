package com.safenest.child.monitoring.device

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.Build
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
class NetworkMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository,
    private val db: SafeNestDatabase,
    private val dataStore: DataStoreManager
) {
    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var scope: CoroutineScope? = null
    private var lastVpnState = false

    fun start(coroutineScope: CoroutineScope) {
        scope = coroutineScope
        Log.d(TAG, "Starting Network Monitor...")

        connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        // Dynamic registration of connectivity changes
        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                super.onCapabilitiesChanged(network, capabilities)
                checkNetworkCapabilities(capabilities)
            }

            override fun onLost(network: Network) {
                super.onLost(network)
                updateNetworkStatus("none", "")
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager?.registerNetworkCallback(request, networkCallback!!)
        
        // Initial check
        connectivityManager?.activeNetwork?.let { activeNet ->
            connectivityManager?.getNetworkCapabilities(activeNet)?.let { caps ->
                checkNetworkCapabilities(caps)
            }
        }
    }

    private fun checkNetworkCapabilities(caps: NetworkCapabilities) {
        val isVpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        val networkType = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
            isVpn -> "vpn"
            else -> "other"
        }

        val wifiName = if (networkType == "wifi") getWifiName() else ""

        updateNetworkStatus(networkType, wifiName)

        if (isVpn && !lastVpnState) {
            lastVpnState = true
            triggerVpnAlert()
        } else if (!isVpn) {
            lastVpnState = false
        }
    }

    private fun updateNetworkStatus(type: String, wifiName: String) {
        scope?.launch(Dispatchers.IO) {
            try {
                supabaseRepo.updateStatus(
                    mapOf(
                        "networkType" to type,
                        "wifiName" to wifiName
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to update network status in Firebase", e)
            }
        }
    }

    private fun triggerVpnAlert() {
        scope?.launch(Dispatchers.IO) {
            try {
                val childId = dataStore.getChildIdSync() ?: return@launch
                
                db.eventDao().insert(
                    DeviceEventEntity(
                        childId = childId,
                        type = "vpn_detected",
                        detail = "VPN connection activated.",
                        timestamp = System.currentTimeMillis()
                    )
                )

                supabaseRepo.saveDeviceEvent("vpn_detected", mapOf("active" to true))
                supabaseRepo.createAlert(
                    type = "vpn_detected",
                    severity = "warning",
                    title = "VPN Detected",
                    description = "Child device is using a VPN to bypass filters",
                    sourceApp = "system"
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to record VPN alert", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    private fun getWifiName(): String {
        return try {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            @Suppress("DEPRECATION")
            val info = wm.connectionInfo
            val ssid = info.ssid
            if (ssid != null && ssid != "<unknown ssid>") {
                ssid.replace("\"", "")
            } else ""
        } catch (e: Exception) {
            ""
        }
    }

    fun stop() {
        Log.d(TAG, "Stopping Network Monitor...")
        try {
            networkCallback?.let {
                connectivityManager?.unregisterNetworkCallback(it)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error unregistering network callback", e)
        }
        networkCallback = null
    }

    companion object {
        private const val TAG = "NetworkMonitor"
    }
}
