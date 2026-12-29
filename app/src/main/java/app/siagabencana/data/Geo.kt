package app.siagabencana.data

import java.util.Locale
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** WGS84 point used for map and distance calculations. */
data class LatLon(val lat: Double, val lon: Double)

/** Parses BMKG's "Coordinates" field, e.g. "-4.07,121.81". */
fun parseLatLon(raw: String): LatLon? {
    val parts = raw.split(",").map { it.trim() }
    if (parts.size != 2) return null
    val lat = parts[0].toDoubleOrNull() ?: return null
    val lon = parts[1].toDoubleOrNull() ?: return null
    if (lat !in -90.0..90.0 || lon !in -180.0..180.0) return null
    return LatLon(lat, lon)
}

/** Epicenter of a BMKG quake, or null when coordinates are missing/invalid. */
fun Quake.epicenter(): LatLon? = parseLatLon(coordinates)

/** Great-circle distance in kilometres. */
fun haversineKm(from: LatLon, to: LatLon): Double {
    val r = 6371.0088
    val dLat = Math.toRadians(to.lat - from.lat)
    val dLon = Math.toRadians(to.lon - from.lon)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(from.lat)) * cos(Math.toRadians(to.lat)) *
        sin(dLon / 2) * sin(dLon / 2)
    return 2 * r * asin(sqrt(a.coerceIn(0.0, 1.0)))
}

/** Initial bearing from [from] to [to] in degrees, clockwise from true north. */
fun bearingDegrees(from: LatLon, to: LatLon): Double {
    val phi1 = Math.toRadians(from.lat)
    val phi2 = Math.toRadians(to.lat)
    val dLon = Math.toRadians(to.lon - from.lon)
    val y = sin(dLon) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
    return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
}

private val compass8 = listOf(
    "utara", "timur laut", "timur", "tenggara",
    "selatan", "barat daya", "barat", "barat laut",
)

/** Indonesian 8-point compass label, e.g. 225° -> "barat daya". */
fun compassDirection(bearing: Double): String {
    val normalized = ((bearing % 360.0) + 360.0) % 360.0
    val index = ((normalized + 22.5) / 45.0).toInt() % 8
    return compass8[index]
}

/** "± 123 km", "± 1.234 km", or "< 1 km". */
fun formatDistanceKm(km: Double): String = when {
    km < 1.0 -> "< 1 km"
    km < 100.0 -> "± ${km.roundToInt()} km"
    km < 1000.0 -> "± ${(km / 5.0).roundToInt() * 5} km"
    else -> "± " + String.format(Locale.US, "%,d", (km / 10.0).roundToInt() * 10).replace(',', '.') + " km"
}

/** "-6.1754, 106.8272" — plain WGS84 coordinates, 4 decimals (~11 m). */
fun formatCoords(lat: Double, lon: Double): String =
    String.format(Locale.US, "%.4f, %.4f", lat, lon)

/** Human age of a real location fix, e.g. "baru saja", "12 dtk lalu", "3 mnt lalu". */
fun formatFixAge(timeMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    val seconds = ((nowMs - timeMs) / 1000L).coerceAtLeast(0L)
    return when {
        seconds < 5 -> "baru saja"
        seconds < 60 -> "$seconds dtk lalu"
        seconds < 3600 -> "${seconds / 60} mnt lalu"
        else -> "${seconds / 3600} jam lalu"
    }
}
