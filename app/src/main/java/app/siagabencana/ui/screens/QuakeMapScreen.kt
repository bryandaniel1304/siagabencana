package app.siagabencana.ui.screens

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.DashPathEffect
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.siagabencana.R
import app.siagabencana.data.LatLon
import app.siagabencana.data.Quake
import app.siagabencana.data.bearingDegrees
import app.siagabencana.data.compassDirection
import app.siagabencana.data.epicenter
import app.siagabencana.data.formatDistanceKm
import app.siagabencana.data.haversineKm
import app.siagabencana.data.shortClock
import app.siagabencana.data.formatFixAge
import app.siagabencana.ui.components.ClayButton
import app.siagabencana.ui.components.ClayButtonVariant
import app.siagabencana.ui.components.ClayCard
import app.siagabencana.ui.components.ClayIconButton
import app.siagabencana.ui.components.MagnitudeBadge
import app.siagabencana.ui.components.Pill
import app.siagabencana.ui.components.TopBar
import app.siagabencana.ui.theme.LocalExtraColors
import app.siagabencana.viewmodel.LocationFix
import app.siagabencana.viewmodel.LocationViewModel
import app.siagabencana.viewmodel.hasLocationPermission
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline

@Composable
fun QuakeMapScreen(
    quake: Quake?,
    waiting: Boolean,
    onBack: () -> Unit,
    locationVm: LocationViewModel,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val fix by locationVm.location.collectAsStateWithLifecycle()
    val place by locationVm.place.collectAsStateWithLifecycle()
    var hasPermission by remember { mutableStateOf(hasLocationPermission(context)) }
    var deniedOnce by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        val granted = hasLocationPermission(context)
        hasPermission = granted
        if (granted) deniedOnce = false else deniedOnce = true
        locationVm.refreshStatus()
        if (granted) locationVm.refresh()
    }
    val requestPermission = {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ),
        )
    }

    // Re-check permission after the user returns from system Settings.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = hasLocationPermission(context)
                if (granted != hasPermission) {
                    hasPermission = granted
                    if (granted) deniedOnce = false
                }
                locationVm.refreshStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Live updates only while this screen is resumed and permission is granted.
    DisposableEffect(lifecycleOwner, hasPermission) {
        if (!hasPermission) {
            locationVm.release(OWNER_MAP)
            onDispose { }
        } else {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> {
                        locationVm.refreshStatus()
                        locationVm.acquire(OWNER_MAP)
                    }
                    Lifecycle.Event.ON_PAUSE -> locationVm.release(OWNER_MAP)
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                locationVm.refreshStatus()
                locationVm.acquire(OWNER_MAP)
            }
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                locationVm.release(OWNER_MAP)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopBar(title = "Peta Gempa", onBack = onBack)
        if (quake == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (waiting) {
                    CircularProgressIndicator()
                } else {
                    Text(
                        text = "Data gempa tidak ditemukan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            return@Column
        }

        val quakePoint = remember(quake.key) { quake.epicenter() }
        val mapView = remember {
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                minZoomLevel = 3.0
                maxZoomLevel = 18.0
                setHorizontalMapRepetitionEnabled(false)
                setVerticalMapRepetitionEnabled(false)
                contentDescription = "Peta lokasi gempa dan posisimu"
            }
        }
        DisposableEffect(mapView) {
            mapView.onResume()
            onDispose {
                mapView.onPause()
                mapView.onDetach()
            }
        }

        val overlays = remember(mapView) { MapOverlays(mapView) }
        LaunchedEffect(quake.key, quakePoint) {
            if (quakePoint != null) {
                mapView.controller.setZoom(if (quake.magnitude >= 6.0) 6.5 else 7.5)
                mapView.controller.setCenter(GeoPoint(quakePoint.lat, quakePoint.lon))
            } else {
                mapView.controller.setZoom(4.5)
                mapView.controller.setCenter(GeoPoint(-2.5, 118.0))
            }
        }
        LaunchedEffect(quake.key, quakePoint, fix) {
            overlays.render(quake, quakePoint, fix)
        }

        // Once we have both points, frame them together (with room for the bottom card).
        var framedFor by rememberSaveable { mutableStateOf<String?>(null) }
        LaunchedEffect(quake.key, fix != null) {
            val f = fix
            if (f != null && quakePoint != null && framedFor != quake.key) {
                framedFor = quake.key
                mapView.post {
                    val box = frameBoth(quakePoint, LatLon(f.lat, f.lon))
                    mapView.zoomToBoundingBox(box, true, 96)
                }
            }
        }

        val focusZoom = if (quake.magnitude >= 6.0) 6.5 else 7.5
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        ) {
            AndroidView(
                factory = { mapView },
                modifier = Modifier.fillMaxSize(),
            )

            if (quakePoint == null) {
                ClayCard(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp),
                    cornerRadius = 18.dp,
                ) {
                    Text(
                        text = "Koordinat gempa tidak tersedia di data BMKG ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }

            // Map controls (top-right, always reachable above the bottom card).
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ClayIconButton(
                    icon = Icons.Rounded.Place,
                    contentDescription = "Fokus ke lokasi gempa",
                    onClick = {
                        quakePoint?.let {
                            mapView.controller.animateTo(GeoPoint(it.lat, it.lon), focusZoom, 450L)
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.surface,
                    tint = Color(0xFFDC2626),
                    borderColor = Color(0xFFDC2626).copy(alpha = 0.35f),
                )
                ClayIconButton(
                    icon = Icons.Rounded.MyLocation,
                    contentDescription = if (hasPermission) "Fokus ke lokasiku" else "Aktifkan lokasi",
                    onClick = {
                        if (!hasPermission) {
                            requestPermission()
                        } else {
                            val f = fix
                            if (f != null) {
                                mapView.controller.animateTo(
                                    GeoPoint(f.lat, f.lon),
                                    maxOf(mapView.zoomLevelDouble, 10.0),
                                    450L,
                                )
                            } else {
                                locationVm.refresh()
                            }
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.surface,
                    tint = if (hasPermission) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    borderColor = if (hasPermission) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
            ) {
                MapInfoCard(
                    quake = quake,
                    quakePoint = quakePoint,
                    fix = fix,
                    place = place,
                    hasPermission = hasPermission,
                    deniedOnce = deniedOnce,
                    onRequestPermission = requestPermission,
                    onOpenSettings = { openAppSettings(context) },
                    onOpenOfficialTsunami = { openOfficialTsunami(context) },
                )
            }
        }
    }
}

@Composable
private fun MapInfoCard(
    quake: Quake,
    quakePoint: LatLon?,
    fix: LocationFix?,
    place: String?,
    hasPermission: Boolean,
    deniedOnce: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOfficialTsunami: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val potential = quake.isTsunamiPotential

    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 26.dp,
        borderColor = if (potential) extras.danger.copy(alpha = 0.45f) else colors.outline,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MagnitudeBadge(magnitude = quake.magnitude, width = 52.dp, height = 56.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = quake.shortRegion,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${shortClock(quake.jam)} · ${quake.tanggal}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (potential) {
                    Spacer(Modifier.width(8.dp))
                    Pill(
                        text = "Waspada tsunami",
                        background = extras.dangerSoft,
                        foreground = extras.dangerDeep,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = colors.outline.copy(alpha = 0.7f))
            Spacer(Modifier.height(12.dp))

            when {
                !hasPermission -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (deniedOnce) {
                                "Izin lokasi ditolak. Aktifkan lewat Pengaturan agar jarak & arah gempa dari posisimu terlihat."
                            } else {
                                "Aktifkan lokasi untuk melihat jarak & arah gempa dari posisimu."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    ClayButton(
                        text = if (deniedOnce) "Buka pengaturan lokasi" else "Aktifkan lokasi",
                        onClick = if (deniedOnce) onOpenSettings else onRequestPermission,
                        variant = ClayButtonVariant.Primary,
                        modifier = Modifier.fillMaxWidth(),
                        leading = {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = colors.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                    )
                }
                fix == null -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = colors.primary,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Mencari sinyal lokasi…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface,
                        )
                    }
                }
                else -> {
                    val userPoint = remember(fix.lat, fix.lon) { LatLon(fix.lat, fix.lon) }
                    val distanceText = remember(userPoint, quakePoint) {
                        if (quakePoint == null) {
                            "Koordinat gempa tidak tersedia"
                        } else {
                            val km = haversineKm(userPoint, quakePoint)
                            if (km < 1.0) {
                                "Gempa < 1 km dari lokasimu"
                            } else {
                                val dir = compassDirection(bearingDegrees(userPoint, quakePoint))
                                "${formatDistanceKm(km)} ke arah $dir dari lokasimu"
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(extras.infoSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NearMe,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = distanceText,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                            )
                            val accuracy = fix.accuracyM.toInt().coerceAtLeast(1)
                            Text(
                                text = "Akurasi ± $accuracy m · ${formatFixAge(fix.timeMs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                            if (!place.isNullOrBlank()) {
                                Text(
                                    text = place,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = potential,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(extras.dangerSoft)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = extras.dangerDeep,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "BMKG menyatakan gempa ini berpotensi tsunami. Jauhi pantai, sungai, dan muara. " +
                                "Ikuti informasi resmi BMKG.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.dangerDeep,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    ClayButton(
                        text = "Info tsunami resmi BMKG (InaTEWS)",
                        onClick = onOpenOfficialTsunami,
                        variant = ClayButtonVariant.Danger,
                        modifier = Modifier.fillMaxWidth(),
                        leading = {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = colors.onPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                    )
                }
            }

            if (!potential) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val safe = quake.potensi.contains("tidak", ignoreCase = true) &&
                        quake.potensi.contains("tsunami", ignoreCase = true)
                    Icon(
                        imageVector = if (safe) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                        contentDescription = null,
                        tint = if (safe) extras.successDeep else colors.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = quake.tsunamiStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (safe) extras.successDeep else colors.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LegendDot(color = Color(0xFFDC2626), label = "Epikenter")
                if (hasPermission) {
                    LegendDot(color = Color(0xFF2563EB), label = "Lokasimu")
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Peta © OpenStreetMap contributors",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

private const val OWNER_MAP = "map"
private const val BMKG_INATEWS_URL = "https://inatews.bmkg.go.id/"

private fun openAppSettings(context: android.content.Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    )
    runCatching { context.startActivity(intent) }
}

/** Opens BMKG's official InaTEWS earthquake/tsunami monitoring page in the browser. */
private fun openOfficialTsunami(context: android.content.Context) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BMKG_INATEWS_URL))) }
}

/** Bounding box around both points, expanded south so the bottom card doesn't hide them. */
internal fun frameBoth(quake: LatLon, user: LatLon): BoundingBox {
    val latMin = minOf(quake.lat, user.lat)
    val latMax = maxOf(quake.lat, user.lat)
    val lonMin = minOf(quake.lon, user.lon)
    val lonMax = maxOf(quake.lon, user.lon)
    val latSpan = (latMax - latMin).coerceAtLeast(0.08)
    val lonSpan = (lonMax - lonMin).coerceAtLeast(0.08)
    val latPad = latSpan * 0.45
    val lonPad = lonSpan * 0.2
    return BoundingBox(
        latMax + latPad * 0.4,
        lonMax + lonPad,
        latMin - latPad * 1.5,
        lonMin - lonPad,
    )
}

/** Owns the osmdroid overlays for one MapView: real markers, accuracy circle, connector. */
private class MapOverlays(private val mapView: MapView) {

    private val density = mapView.resources.displayMetrics.density
    private val quakeMarker = Marker(mapView)
    private val userMarker = Marker(mapView)
    private val accuracyCircle = Polygon()
    private val connector = Polyline()

    init {
        val quakeIcon = ContextCompat.getDrawable(mapView.context, R.drawable.ic_map_quake)
        quakeMarker.icon = quakeIcon
        quakeMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        quakeMarker.title = ""
        quakeMarker.setOnMarkerClickListener { _, _ -> true }

        val userIcon = ContextCompat.getDrawable(mapView.context, R.drawable.ic_map_user)
        userMarker.icon = userIcon
        userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        userMarker.title = ""
        userMarker.setOnMarkerClickListener { _, _ -> true }

        accuracyCircle.fillPaint.color = AndroidColor.argb(30, 37, 99, 235)
        accuracyCircle.outlinePaint.color = AndroidColor.argb(110, 37, 99, 235)
        accuracyCircle.outlinePaint.strokeWidth = 1.5f * density

        connector.outlinePaint.color = AndroidColor.argb(200, 37, 99, 235)
        connector.outlinePaint.strokeWidth = 3f * density
        connector.outlinePaint.pathEffect = DashPathEffect(floatArrayOf(9f * density, 8f * density), 0f)
        connector.setGeodesic(true)

        // Z-order: accuracy area first, then line, then markers on top.
        mapView.overlays.add(accuracyCircle)
        mapView.overlays.add(connector)
        mapView.overlays.add(quakeMarker)
        mapView.overlays.add(userMarker)

        accuracyCircle.isEnabled = false
        connector.isEnabled = false
        quakeMarker.isEnabled = false
        userMarker.isEnabled = false
    }

    fun render(quake: Quake, epicenter: LatLon?, fix: LocationFix?) {
        if (epicenter != null) {
            quakeMarker.position = GeoPoint(epicenter.lat, epicenter.lon)
            quakeMarker.isEnabled = true
        } else {
            quakeMarker.isEnabled = false
        }

        if (fix != null) {
            val u = GeoPoint(fix.lat, fix.lon)
            userMarker.position = u
            userMarker.isEnabled = true
            accuracyCircle.setPoints(
                Polygon.pointsAsCircle(u, fix.accuracyM.toDouble().coerceAtLeast(10.0)),
            )
            accuracyCircle.isEnabled = true
            if (epicenter != null) {
                connector.setPoints(listOf(u, GeoPoint(epicenter.lat, epicenter.lon)))
                connector.isEnabled = true
            } else {
                connector.isEnabled = false
            }
        } else {
            userMarker.isEnabled = false
            accuracyCircle.isEnabled = false
            connector.isEnabled = false
        }
        mapView.invalidate()
    }
}
