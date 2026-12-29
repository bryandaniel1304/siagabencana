package app.siagabencana.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.siagabencana.data.LatLon
import app.siagabencana.data.haversineKm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class LocationFix(
    val lat: Double,
    val lon: Double,
    val accuracyM: Float,
    val timeMs: Long,
    val source: String,
)

fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}

fun hasFineLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

/**
 * Live location using the platform LocationManager (no Play Services needed).
 *
 * Only real fixes from the device are exposed: either a recent last-known fix
 * or live updates from GPS / network / fused providers. Fixes older than
 * [MAX_LAST_KNOWN_AGE_MS] are ignored so a stale position is never shown as
 * "current". Each fix carries its accuracy and timestamp, which the UI shows.
 *
 * Screens call [acquire] / [release] with an owner tag while resumed.
 */
class LocationViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val manager = application.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val _location = MutableStateFlow<LocationFix?>(null)
    val location: StateFlow<LocationFix?> = _location.asStateFlow()

    /** Real place name from the platform Geocoder for the current fix, or null if unavailable. */
    private val _place = MutableStateFlow<String?>(null)
    val place: StateFlow<String?> = _place.asStateFlow()

    /** Whether the device's location service (GPS) is switched on in system settings. */
    private val _servicesEnabled = MutableStateFlow(LocationManagerCompat.isLocationEnabled(manager))
    val servicesEnabled: StateFlow<Boolean> = _servicesEnabled.asStateFlow()

    private val owners = mutableSetOf<String>()
    private var listening = false
    private var lastGeocoded: LatLon? = null
    private var lastGeocodeAt = 0L

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) = publish(location)
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
        override fun onProviderEnabled(provider: String) = Unit
        override fun onProviderDisabled(provider: String) = Unit
    }

    /** Fused (when available) plus GPS & network so every device gets fixes. */
    private fun candidateProviders(): List<String> = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
        add(LocationManager.GPS_PROVIDER)
        add(LocationManager.NETWORK_PROVIDER)
    }

    /** Call after returning from a permission dialog, system settings, or ON_RESUME. */
    fun refreshStatus() {
        val enabled = runCatching { LocationManagerCompat.isLocationEnabled(manager) }.getOrDefault(false)
        _servicesEnabled.value = enabled
        if (!hasLocationPermission(app)) {
            _location.value = null
            _place.value = null
            lastGeocoded = null
            stopListening()
            return
        }
        if (!enabled) {
            stopListening()
            return
        }
        if (owners.isNotEmpty()) {
            seedFromLastKnown()
            startListening()
        }
    }

    /** Start receiving live updates for [owner] while its screen is resumed. */
    fun acquire(owner: String) {
        owners.add(owner)
        refreshStatus()
    }

    /** Stop receiving live updates for [owner]; listening stops when no owner remains. */
    fun release(owner: String) {
        owners.remove(owner)
        if (owners.isEmpty()) stopListening()
    }

    /** Ask for an immediate fresh fix (used by the refresh / "my location" buttons). */
    fun refresh() {
        if (!hasLocationPermission(app)) return
        refreshStatus()
        if (!_servicesEnabled.value) return
        seedFromLastKnown()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            candidateProviders().forEach { provider ->
                runCatching {
                    if (provider in manager.allProviders && manager.isProviderEnabled(provider)) {
                        manager.getCurrentLocation(provider, null, ContextCompat.getMainExecutor(app)) { loc ->
                            if (loc != null) publish(loc)
                        }
                    }
                }
            }
        }
        startListening()
    }

    private fun startListening() {
        if (listening || !hasLocationPermission(app)) return
        if (!_servicesEnabled.value) return
        var registered = false
        candidateProviders().forEach { provider ->
            val ok = runCatching {
                if (provider !in manager.allProviders) return@runCatching false
                if (!manager.isProviderEnabled(provider)) return@runCatching false
                manager.requestLocationUpdates(
                    provider,
                    1_500L,
                    0f,
                    listener,
                    Looper.getMainLooper(),
                )
                true
            }.getOrDefault(false)
            registered = registered || ok
        }
        listening = registered
    }

    private fun stopListening() {
        if (!listening) return
        runCatching { manager.removeUpdates(listener) }
        listening = false
    }

    @SuppressLint("MissingPermission")
    private fun seedFromLastKnown() {
        if (!hasLocationPermission(app) || !_servicesEnabled.value) return
        val now = System.currentTimeMillis()
        val candidates = (candidateProviders() + LocationManager.PASSIVE_PROVIDER).mapNotNull { provider ->
            runCatching {
                if (provider in manager.allProviders) manager.getLastKnownLocation(provider) else null
            }.getOrNull()
        }.filter { now - it.time in 0..MAX_LAST_KNOWN_AGE_MS }
        val best = candidates.maxByOrNull { it.time } ?: return
        val current = _location.value
        if (current == null || best.time > current.timeMs) publish(best)
    }

    private fun publish(location: Location) {
        val current = _location.value
        if (current != null && location.time < current.timeMs - 5_000L) return
        _location.value = LocationFix(
            lat = location.latitude,
            lon = location.longitude,
            accuracyM = location.accuracy,
            timeMs = location.time,
            source = location.provider.orEmpty(),
        )
        maybeGeocode(location.latitude, location.longitude)
    }

    private fun maybeGeocode(lat: Double, lon: Double) {
        val now = System.currentTimeMillis()
        val point = LatLon(lat, lon)
        val last = lastGeocoded
        val moved = last == null || haversineKm(last, point) > 500.0
        val stale = now - lastGeocodeAt > 5 * 60_000L
        if (!moved && !stale) return
        lastGeocoded = point
        lastGeocodeAt = now
        geocode(point)
    }

    @Suppress("DEPRECATION")
    private fun geocode(point: LatLon) {
        val geocoder = Geocoder(app, Locale.getDefault())
        if (!Geocoder.isPresent()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching {
                geocoder.getFromLocation(
                    point.lat,
                    point.lon,
                    1,
                    object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            applyAddress(point, addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) = Unit
                    },
                )
            }
        } else {
            viewModelScope.launch {
                val address = withContext(Dispatchers.IO) {
                    runCatching { geocoder.getFromLocation(point.lat, point.lon, 1)?.firstOrNull() }.getOrNull()
                }
                applyAddress(point, address)
            }
        }
    }

    private fun applyAddress(point: LatLon, address: Address?) {
        // Ignore late results if the user has already moved far away.
        val fix = _location.value ?: return
        if (haversineKm(point, LatLon(fix.lat, fix.lon)) > 2_000.0) return
        _place.value = address?.let(::formatPlace)
    }

    private fun formatPlace(address: Address): String? {
        val sub = address.subLocality?.trim().orEmpty()
        val locality = address.locality?.trim().orEmpty()
        val admin = address.adminArea?.trim().orEmpty()
        return buildList {
            if (sub.isNotEmpty()) add(sub)
            // Skip a locality that just repeats the sub-locality ("Gambir" vs "Kecamatan Gambir").
            if (locality.isNotEmpty() && (sub.isEmpty() || !locality.contains(sub, ignoreCase = true))) add(locality)
            if (admin.isNotEmpty()) add(admin)
        }.distinct().joinToString(", ").ifBlank { null }
    }

    override fun onCleared() {
        owners.clear()
        stopListening()
        super.onCleared()
    }

    private companion object {
        /** Older last-known fixes are treated as unknown rather than shown as current. */
        const val MAX_LAST_KNOWN_AGE_MS = 30 * 60_000L
    }
}
