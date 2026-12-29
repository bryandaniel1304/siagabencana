package app.siagabencana.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.siagabencana.data.LatLon
import app.siagabencana.data.Quake
import app.siagabencana.data.bearingDegrees
import app.siagabencana.data.compassDirection
import app.siagabencana.data.epicenter
import app.siagabencana.data.formatCoords
import app.siagabencana.data.formatDistanceKm
import app.siagabencana.data.formatFixAge
import app.siagabencana.data.haversineKm
import app.siagabencana.data.relativeTime
import app.siagabencana.ui.components.ClayButton
import app.siagabencana.ui.components.ClayButtonVariant
import app.siagabencana.ui.components.ClayCard
import app.siagabencana.ui.components.ClayIconButton
import app.siagabencana.ui.components.formatMagnitude
import app.siagabencana.ui.theme.LocalExtraColors
import app.siagabencana.viewmodel.LocationFix
import app.siagabencana.viewmodel.LocationViewModel
import app.siagabencana.viewmodel.hasFineLocationPermission
import app.siagabencana.viewmodel.hasLocationPermission
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val OWNER = "home"
private const val PREFS = "siaga_prefs"
private const val KEY_LOCATION_PROMPTED = "location_prompted"

/**
 * Home section for real device location: asks for the runtime permission once,
 * shows the live position with its accuracy/age, and compares it with the
 * nearest real BMKG quake. Nothing here is simulated — when there is no real
 * fix yet, it says so.
 */
@Composable
fun LocationSection(
    locationVm: LocationViewModel,
    quakes: List<Quake>,
    onQuakeClick: (Quake) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val fix by locationVm.location.collectAsStateWithLifecycle()
    val place by locationVm.place.collectAsStateWithLifecycle()
    val servicesEnabled by locationVm.servicesEnabled.collectAsStateWithLifecycle()

    var hasAny by remember { mutableStateOf(hasLocationPermission(context)) }
    var hasFine by remember { mutableStateOf(hasFineLocationPermission(context)) }
    var deniedOnce by rememberSaveable { mutableStateOf(false) }
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        val any = hasLocationPermission(context)
        hasAny = any
        hasFine = hasFineLocationPermission(context)
        if (!any) deniedOnce = true
        locationVm.refreshStatus()
        if (any) locationVm.refresh()
    }

    val requestPermission = {
        if (deniedOnce) {
            openAppDetails(context)
        } else {
            launcher.launch(permissions)
        }
    }

    // Ask once on first launch (Android shows its own precise/approximate choice).
    LaunchedEffect(Unit) {
        if (!hasAny && !prefs.getBoolean(KEY_LOCATION_PROMPTED, false)) {
            prefs.edit().putBoolean(KEY_LOCATION_PROMPTED, true).apply()
            launcher.launch(permissions)
        }
    }

    // Re-check on resume (back from Settings) and stream live fixes while resumed.
    DisposableEffect(lifecycleOwner, hasAny) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    val any = hasLocationPermission(context)
                    hasAny = any
                    hasFine = hasFineLocationPermission(context)
                    locationVm.refreshStatus()
                    if (any) locationVm.acquire(OWNER) else locationVm.release(OWNER)
                }
                Lifecycle.Event.ON_PAUSE -> locationVm.release(OWNER)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (hasAny) {
            locationVm.refreshStatus()
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                locationVm.acquire(OWNER)
            }
        } else {
            locationVm.release(OWNER)
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            locationVm.release(OWNER)
        }
    }

    // Ticks every second so "baru saja" / "12 dtk lalu" stays truthful.
    val now by produceState(System.currentTimeMillis(), fix?.timeMs) {
        while (true) {
            value = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val f = fix
    if (!hasAny) {
        NoticeCard(
            modifier = modifier,
            icon = Icons.Rounded.MyLocation,
            title = "Aktifkan akses lokasi",
            body = if (deniedOnce) {
                "Izin lokasi ditolak. Buka Pengaturan → Izin → Lokasi, lalu pilih \"Lokasi presisi\" agar posisimu akurat."
            } else {
                "Izinkan SiagaBencana memakai lokasi presisi (GPS) untuk menampilkan posisimu saat ini dan gempa terdekat. Data lokasi hanya diproses di perangkat ini."
            },
            buttonText = if (deniedOnce) "Buka pengaturan lokasi" else "Izinkan lokasi",
            onClick = requestPermission,
        )
        return
    }
    if (!servicesEnabled) {
        NoticeCard(
            modifier = modifier,
            icon = Icons.Rounded.LocationOff,
            title = "Lokasi perangkat nonaktif",
            body = "GPS/lokasi HP sedang mati. Aktifkan agar aplikasi bisa mengetahui posisimu saat ini.",
            buttonText = "Aktifkan lokasi",
            onClick = { openLocationSettings(context) },
        )
        return
    }
    if (f == null) {
        SearchingCard(
            modifier = modifier,
            onRefresh = { locationVm.refresh() },
        )
        return
    }

    CurrentLocationCard(
        modifier = modifier,
        fix = f,
        place = place,
        age = formatFixAge(f.timeMs, now),
        fineGranted = hasFine,
        quakes = quakes,
        onRefresh = { locationVm.refresh() },
        onEnablePrecise = { openAppDetails(context) },
        onQuakeClick = onQuakeClick,
    )
}

@Composable
private fun CurrentLocationCard(
    modifier: Modifier,
    fix: LocationFix,
    place: String?,
    age: String,
    fineGranted: Boolean,
    quakes: List<Quake>,
    onRefresh: () -> Unit,
    onEnablePrecise: () -> Unit,
    onQuakeClick: (Quake) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val userPoint = remember(fix.lat, fix.lon) { LatLon(fix.lat, fix.lon) }
    val nearest = remember(userPoint, quakes) {
        quakes.mapNotNull { quake ->
            quake.epicenter()?.let { e -> Triple(quake, e, haversineKm(userPoint, e)) }
        }.minByOrNull { it.third }
    }
    val accuracy = fix.accuracyM.roundToInt().coerceAtLeast(1)

    ClayCard(modifier = modifier.fillMaxWidth(), cornerRadius = 24.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(extras.infoSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "LOKASI KAMU",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = place ?: "Lokasi saat ini",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(6.dp))
                ClayIconButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "Perbarui lokasi",
                    onClick = onRefresh,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${formatCoords(fix.lat, fix.lon)} · akurasi ± $accuracy m · $age",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            if (!fineGranted) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Izin yang diberikan hanya perkiraan (bukan presisi). Aktifkan \"Lokasi presisi\" agar akurat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = extras.warning,
                )
                Spacer(Modifier.height(6.dp))
                ClayButton(
                    text = "Aktifkan lokasi presisi",
                    onClick = onEnablePrecise,
                    modifier = Modifier.fillMaxWidth(),
                    variant = ClayButtonVariant.Ghost,
                )
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = colors.outline.copy(alpha = 0.7f))
            Spacer(Modifier.height(12.dp))
            Text(
                text = "SEKITAR LOKASIMU · GEMPA TERDEKAT",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp),
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            if (nearest == null) {
                Text(
                    text = "Belum ada data gempa BMKG berkoordinat untuk dibandingkan dengan lokasimu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            } else {
                val (quake, epicenter, km) = nearest
                val direction = remember(userPoint, epicenter) {
                    compassDirection(bearingDegrees(userPoint, epicenter))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(extras.infoSoft)
                        .clickable(role = Role.Button) { onQuakeClick(quake) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "M ${formatMagnitude(quake.magnitude)} · ${quake.shortRegion}",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${formatDistanceKm(km)} ke arah $direction · ${relativeTime(quake)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Lokasi asli dari GPS/HP-mu · hanya diproses di perangkat ini.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SearchingCard(modifier: Modifier, onRefresh: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    ClayCard(modifier = modifier.fillMaxWidth(), cornerRadius = 24.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.5.dp,
                    color = colors.primary,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Mencari sinyal lokasi…",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Menunggu data lokasi asli dari GPS/HP. Coba di dekat jendela atau area terbuka.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            ClayButton(
                text = "Coba perbarui",
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth(),
                variant = ClayButtonVariant.Ghost,
                leading = {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun NoticeCard(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    buttonText: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    ClayCard(modifier = modifier.fillMaxWidth(), cornerRadius = 24.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(extras.infoSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            ClayButton(
                text = buttonText,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                variant = ClayButtonVariant.Primary,
                leading = {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
        }
    }
}

private fun openAppDetails(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    )
    runCatching { context.startActivity(intent) }
}

private fun openLocationSettings(context: Context) {
    runCatching { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
}
