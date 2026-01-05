package com.lapordab.app.ui.components

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.lapordab.app.ui.theme.GreenPrimary
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

@Composable
fun OsmMapView(
    modifier: Modifier = Modifier,
    latitude: Double = -7.7956,
    longitude: Double = 110.3695,
    zoomLevel: Double = 15.0,
    markerTitle: String = "Lokasi",
    markerSnippet: String = "",
    markerColor: Color = GreenPrimary,
    isClickable: Boolean = false,
    showMarker: Boolean = true,
    onMapClick: ((Double, Double) -> Unit)? = null,
    onMapReady: ((MapView) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Konfigurasi OSMDroid
    LaunchedEffect(Unit) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidTileCache = context.cacheDir
        }
    }

    var mapView by remember { mutableStateOf<MapView?>(null) }
    var currentMarker by remember { mutableStateOf<Marker?>(null) }

    // Handle lifecycle
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView?.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView?.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView?.onDetach()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                mapView = this

                // Setup tile source
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)

                // Disable horizontal scroll wrapping
                isHorizontalMapRepetitionEnabled = false
                isVerticalMapRepetitionEnabled = false

                // Set posisi awal
                controller.setZoom(zoomLevel)
                controller.setCenter(GeoPoint(latitude, longitude))

                // Tambah marker jika diaktifkan
                if (showMarker) {
                    currentMarker = addMarker(
                        this, latitude, longitude,
                        markerTitle, markerSnippet, markerColor, ctx
                    )
                }

                // Handle map click jika diaktifkan
                if (isClickable && onMapClick != null) {
                    val mapEventsReceiver = object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                            p?.let { point ->
                                // Update marker position
                                currentMarker?.let { marker ->
                                    overlays.remove(marker)
                                }
                                currentMarker = addMarker(
                                    this@apply, point.latitude, point.longitude,
                                    markerTitle, markerSnippet, markerColor, ctx
                                )
                                invalidate()

                                // Callback
                                onMapClick(point.latitude, point.longitude)
                            }
                            return true
                        }

                        override fun longPressHelper(p: GeoPoint?): Boolean = false
                    }
                    overlays.add(0, MapEventsOverlay(mapEventsReceiver))
                }

                onMapReady?.invoke(this)
            }
        },
        update = { map ->
            // Update posisi dan marker saat data berubah
            map.controller.setCenter(GeoPoint(latitude, longitude))

            // Update marker
            if (showMarker) {
                currentMarker?.let { marker ->
                    map.overlays.remove(marker)
                }
                currentMarker = addMarker(
                    map, latitude, longitude,
                    markerTitle, markerSnippet, markerColor, context
                )
            }

            map.invalidate()
        }
    )
}

private fun addMarker(
    mapView: MapView,
    latitude: Double,
    longitude: Double,
    title: String,
    snippet: String,
    color: Color,
    context: android.content.Context
): Marker {
    val marker = Marker(mapView).apply {
        position = GeoPoint(latitude, longitude)
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        this.title = title
        this.snippet = snippet

        // Custom colored icon
        try {
            val drawable = ContextCompat.getDrawable(
                context,
                android.R.drawable.ic_menu_mylocation
            )?.mutate()
            drawable?.let {
                DrawableCompat.setTint(it, color.toArgb())
                icon = it
            }
        } catch (e: Exception) {
            // Use default marker
        }
    }
    mapView.overlays.add(marker)
    return marker
}