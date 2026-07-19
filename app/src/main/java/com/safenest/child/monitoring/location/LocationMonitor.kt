package com.safenest.child.monitoring.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.LocationEntity
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository,
    private val db: SafeNestDatabase,
    private val dataStore: DataStoreManager
) {
    private val fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)
    private var locationCallback: LocationCallback? = null

    private val _currentLocation = MutableStateFlow<LocationData?>(null)
    val currentLocation: StateFlow<LocationData?> = _currentLocation.asStateFlow()

    private var scope: CoroutineScope? = null

    @SuppressLint("MissingPermission")
    fun startTracking(coroutineScope: CoroutineScope? = null) {
        scope = coroutineScope
        Log.d(TAG, "Starting Location Tracking...")

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 60000L)
            .setMinUpdateIntervalMillis(5000L)
            .setMinUpdateDistanceMeters(20f)
            .setWaitForAccurateLocation(true)
            .setMaxUpdates(Int.MAX_VALUE)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { loc ->
                    val data = LocationData(
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        accuracy = loc.accuracy.toDouble(),
                        speed = loc.speed.toDouble(),
                        altitude = loc.altitude,
                        timestamp = System.currentTimeMillis()
                    )
                    _currentLocation.value = data

                    scope?.launch(Dispatchers.IO) {
                        handleLocationUpdate(data)
                    }
                }
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback!!,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "Location permission not granted", e)
            FirebaseCrashlytics.getInstance().recordException(e)
        }
    }

    @SuppressLint("MissingPermission")
    fun requestSingleUpdate() {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val data = LocationData(
                        latitude = it.latitude,
                        longitude = it.longitude,
                        accuracy = it.accuracy.toDouble(),
                        speed = it.speed.toDouble(),
                        altitude = it.altitude,
                        timestamp = System.currentTimeMillis()
                    )
                    _currentLocation.value = data
                    scope?.launch(Dispatchers.IO) {
                        handleLocationUpdate(data)
                    }
                }
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Location permission not granted", e)
        }
    }

    private suspend fun handleLocationUpdate(location: LocationData) {
        try {
            val networkType = getNetworkType()
            val wifiName = getWifiName()

            // Zero latency Supabase update - launch concurrently
            scope?.launch(Dispatchers.IO) {
                try {
                    supabaseRepo.updateLiveLocation(
                        location.latitude, location.longitude,
                        location.accuracy, location.speed,
                        networkType, wifiName
                    )
                    Log.d(TAG, "Zero latency Supabase update successful")
                } catch (e: Exception) {
                    Log.w(TAG, "Supabase write failed, buffered in Room", e)
                }
            }

            val childId = dataStore.getChildIdSync() ?: return
            db.locationDao().insert(
                LocationEntity(
                    childId = childId,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracy = location.accuracy,
                    speed = location.speed,
                    altitude = location.altitude,
                    networkType = networkType,
                    wifiName = wifiName,
                    timestamp = location.timestamp,
                    isUploaded = false
                )
            )

            scope?.launch(Dispatchers.IO) {
                val address = reverseGeocode(location.latitude, location.longitude)
                if (address.isNotEmpty()) {
                    val lastId = db.locationDao().getLastId()
                    db.locationDao().updateAddress(lastId, address)
                }
            }

            scope?.launch(Dispatchers.IO) {
                checkGeofences(location)
            }

            Log.d(TAG, "Location updated: Lat=${location.latitude}, Lng=${location.longitude}")
        } catch (e: Exception) {
            Log.e(TAG, "Error handling location update", e)
            FirebaseCrashlytics.getInstance().recordException(e)
        }
    }

    private suspend fun checkGeofences(location: LocationData) {
        try {
            val zones = dataStore.getZonesCache()
            if (zones.isEmpty()) return

            for (zone in zones) {
                val zoneId = (zone["id"] as? String) ?: (zone["zoneId"] as? String) ?: continue
                val zoneName = (zone["name"] as? String) ?: (zone["zoneName"] as? String) ?: "Unnamed Zone"
                val zoneLat = (zone["latitude"] as? Number)?.toDouble() ?: continue
                val zoneLng = (zone["longitude"] as? Number)?.toDouble() ?: continue
                val radius = (zone["radius"] as? Number)?.toFloat() ?: 100f

                val results = FloatArray(1)
                android.location.Location.distanceBetween(
                    location.latitude, location.longitude,
                    zoneLat, zoneLng,
                    results
                )
                val distance = results[0]
                val isCurrentlyInside = distance <= radius
                val wasInside = dataStore.isInsideZone(zoneId)

                if (isCurrentlyInside != wasInside) {
                    dataStore.setInsideZone(zoneId, isCurrentlyInside)
                    val eventType = if (isCurrentlyInside) "enter" else "exit"
                    val transitionText = if (isCurrentlyInside) "entered" else "exited"

                    try {
                        val alertType = "geofence_$eventType"
                        val severity = if (eventType == "enter" && zone["type"] == "danger") "critical" else "info"
                        val zoneType = (zone["type"] as? String) ?: "custom"

                        supabaseRepo.saveGeofenceEvent(
                            zoneId = zoneId,
                            zoneName = zoneName,
                            type = eventType,
                            lat = location.latitude,
                            lng = location.longitude
                        )
                        supabaseRepo.createAlert(
                            type = alertType,
                            severity = severity,
                            title = "Geofence Alert",
                            description = "Child $transitionText zone: $zoneName",
                            sourceApp = "system",
                            sourceData = mapOf(
                                "zoneName" to zoneName,
                                "zoneType" to zoneType,
                                "lat" to location.latitude,
                                "lng" to location.longitude
                            )
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to upload geofence event", e)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking geofences", e)
        }
    }

    private fun reverseGeocode(lat: Double, lng: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            addresses?.firstOrNull()?.getAddressLine(0) ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    private fun getNetworkType(): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return "none"
        val caps = cm.getNetworkCapabilities(network) ?: return "none"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
            else -> "other"
        }
    }

    private fun getWifiName(): String {
        return try {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            @Suppress("DEPRECATION")
            wm.connectionInfo.ssid.replace("\"", "")
        } catch (e: Exception) {
            ""
        }
    }

    fun stopTracking() {
        Log.d(TAG, "Stopping Location Tracking.")
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
        locationCallback = null
    }

    companion object {
        private const val TAG = "LocationMonitor"
    }
}

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Double,
    val speed: Double,
    val altitude: Double,
    val timestamp: Long
)
