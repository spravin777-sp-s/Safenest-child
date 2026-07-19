package com.safenest.child.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// STUBS for missing types
data class LocationPoint(
    val latitude: Double, val longitude: Double, 
    val address: String = "", val formattedTime: String = "", 
    val geofenceEvent: GeofenceEvent? = null
)
data class GeofenceEvent(val type: String, val zoneName: String)
data class GeofenceZone(
    val name: String, val type: String, val latitude: Double, 
    val longitude: Double, val radiusMeters: Double, val isActive: Boolean = true
)

@Composable
fun SafeNestMapView(
  modifier: Modifier = Modifier,
  childLat: Double = 0.0,
  childLng: Double = 0.0,
  childName: String = "Child",
  locationHistory: List<LocationPoint> = emptyList(),
  geofences: List<GeofenceZone> = emptyList(),
  initialMapMode: MapTileManager.MapMode = MapTileManager.MapMode.HYBRID,
  showModeToggle: Boolean = true,
  showRouteArrows: Boolean = true,
  onLocationTap: ((LocationPoint) -> Unit)? = null,
  onGeofenceTap: ((GeofenceZone) -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.DarkGray),
        contentAlignment = Alignment.Center
    ) {
        Text("Map is temporarily disabled (osmdroid missing)", color = Color.White)
    }
}
