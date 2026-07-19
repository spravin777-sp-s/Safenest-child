package com.safenest.child.ui.map

import android.content.Context
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.MapTileIndex
import java.io.File

object MapTileManager {
    enum class MapMode { STREET, SATELLITE, HYBRID, TERRAIN }
    
    val STREET_TILE_SOURCE: ITileSource = TileSourceFactory.MAPNIK
    
    val GOOGLE_HYBRID: ITileSource = object : OnlineTileSourceBase(
        "Google Hybrid", 0, 20, 256, ".png",
        arrayOf("https://mt0.google.com/vt/lyrs=y&")
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val zoom = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            return "${baseUrl}x=$x&y=$y&z=$zoom"
        }
    }
    
    fun getTileSource(mode: MapMode): ITileSource = when(mode) {
        MapMode.STREET -> STREET_TILE_SOURCE
        else -> GOOGLE_HYBRID
    }
    
    fun configureCache(context: Context) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidBasePath = context.filesDir
            osmdroidTileCache = File(context.cacheDir, "map_tiles")
        }
    }
}
