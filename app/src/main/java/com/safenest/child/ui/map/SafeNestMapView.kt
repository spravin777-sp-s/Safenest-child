package com.safenest.child.ui.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline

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
  val context = LocalContext.current
  var currentMode by remember { mutableStateOf(initialMapMode) }
  var showModeMenu by remember { mutableStateOf(false) }

  val mapView = remember {
    MapView(context).apply {
      setTileSource(MapTileManager.getTileSource(initialMapMode))
      setMultiTouchControls(true)
      isTilesScaledToDpi = true
      minZoomLevel = 3.0
      maxZoomLevel = 20.0
      zoomController.setVisibility(CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT)
    }
  }

  LaunchedEffect(Unit) {
    MapTileManager.configureCache(context)
  }

  Box(modifier = modifier) {
    AndroidView(
      factory = { mapView },
      modifier = Modifier.fillMaxSize(),
      update = { map ->
        map.setTileSource(MapTileManager.getTileSource(currentMode))
        map.overlays.clear()
        
        // Render current child marker
        if (childLat != 0.0 && childLng != 0.0) {
            val childMarker = Marker(map).apply {
                position = GeoPoint(childLat, childLng)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = childName
            }
            map.overlays.add(childMarker)
            map.controller.animateTo(GeoPoint(childLat, childLng), 16.0, 1000L)
        }
        map.invalidate()
      }
    )

    if (showModeToggle) {
      Column(
        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        MapToggleButton(
          icon = if (currentMode == MapTileManager.MapMode.SATELLITE || currentMode == MapTileManager.MapMode.HYBRID) "🛰️" else "🗺️",
          label = currentMode.name,
          onClick = { showModeMenu = !showModeMenu }
        )
      }

      if (showModeMenu) {
        Card(
          modifier = Modifier.align(Alignment.TopEnd).padding(top = 56.dp, end = 8.dp).width(140.dp),
          elevation = CardDefaults.cardElevation(8.dp)
        ) {
          Column {
            MapTileManager.MapMode.values().forEach { mode ->
              Row(
                modifier = Modifier.fillMaxWidth().clickable {
                  currentMode = mode
                  showModeMenu = false
                }.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(mode.name, fontSize = 14.sp)
              }
            }
          }
        }
      }
    }

    FloatingActionButton(
      onClick = {
        if (childLat != 0.0) {
          mapView.controller.animateTo(GeoPoint(childLat, childLng), 17.0, 800L)
        }
      },
      modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
      containerColor = Color.White,
      contentColor = Color(0xFF3D5AFE)
    ) {
      Icon(Icons.Default.MyLocation, "Center on child")
    }
  }

  DisposableEffect(Unit) {
    onDispose { mapView.onDetach() }
  }
}

@Composable
fun MapToggleButton(icon: String, label: String, onClick: () -> Unit) {
  Card(
    modifier = Modifier.clickable(onClick = onClick),
    elevation = CardDefaults.cardElevation(4.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White)
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(icon, fontSize = 18.sp)
      Text(label, fontSize = 9.sp, color = Color.Gray)
    }
  }
}
