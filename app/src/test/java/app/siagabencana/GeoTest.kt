package app.siagabencana

import app.siagabencana.data.LatLon
import app.siagabencana.data.Quake
import app.siagabencana.data.bearingDegrees
import app.siagabencana.data.compassDirection
import app.siagabencana.data.epicenter
import app.siagabencana.data.formatCoords
import app.siagabencana.data.formatDistanceKm
import app.siagabencana.data.formatFixAge
import app.siagabencana.data.haversineKm
import app.siagabencana.data.parseLatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GeoTest {

    @Test
    fun parsesValidCoordinatesAndRejectsGarbage() {
        assertEquals(LatLon(-4.07, 121.81), parseLatLon("-4.07,121.81"))
        assertEquals(LatLon(0.0, 120.0), parseLatLon(" 0 , 120.0 "))
        assertNull(parseLatLon(""))
        assertNull(parseLatLon("121.81"))
        assertNull(parseLatLon("abc,def"))
        assertNull(parseLatLon("-95.0,120.0"))
        assertNull(parseLatLon("-4.0,190.0"))
    }

    @Test
    fun quakeEpicenterReadsCoordinatesField() {
        val q = Quake(magnitude = 5.0, wilayah = "Laut", coordinates = "-8.33,120.39")
        assertEquals(LatLon(-8.33, 120.39), q.epicenter())
        assertEquals(null, Quake(magnitude = 5.0, wilayah = "Laut").epicenter())
    }

    @Test
    fun haversineMatchesKnownDistances() {
        // Jakarta (Monas) -> Bandung (Gedung Sate) is roughly 120 km.
        val jakarta = LatLon(-6.1754, 106.8272)
        val bandung = LatLon(-6.9025, 107.6188)
        val km = haversineKm(jakarta, bandung)
        assertEquals(119.0, km, 4.0)

        // Same point is zero.
        assertEquals(0.0, haversineKm(jakarta, jakarta), 0.0001)

        // 1 degree of latitude is ~111.2 km everywhere.
        val oneDegree = haversineKm(LatLon(0.0, 100.0), LatLon(1.0, 100.0))
        assertEquals(111.2, oneDegree, 0.5)
    }

    @Test
    fun bearingAndCompassDirectionsAreCorrect() {
        val origin = LatLon(0.0, 100.0)
        assertEquals(0.0, bearingDegrees(origin, LatLon(1.0, 100.0)), 0.5) // north
        assertEquals(90.0, bearingDegrees(origin, LatLon(0.0, 101.0)), 0.5) // east
        assertEquals(180.0, bearingDegrees(origin, LatLon(-1.0, 100.0)), 0.5) // south
        assertEquals(270.0, bearingDegrees(origin, LatLon(0.0, 99.0)), 0.5) // west

        assertEquals("utara", compassDirection(0.0))
        assertEquals("utara", compassDirection(350.0))
        assertEquals("timur laut", compassDirection(45.0))
        assertEquals("timur", compassDirection(90.0))
        assertEquals("tenggara", compassDirection(135.0))
        assertEquals("selatan", compassDirection(180.0))
        assertEquals("barat daya", compassDirection(225.0))
        assertEquals("barat", compassDirection(270.0))
        assertEquals("barat laut", compassDirection(315.0))
        assertEquals("utara", compassDirection(-10.0))
    }

    @Test
    fun formatsDistanceForHumans() {
        assertEquals("< 1 km", formatDistanceKm(0.4))
        assertEquals("± 42 km", formatDistanceKm(42.4))
        assertEquals("± 245 km", formatDistanceKm(243.0))
        assertEquals("± 1.230 km", formatDistanceKm(1234.0))
    }

    @Test
    fun formatsCoordinatesAndFixAge() {
        assertEquals("-6.1754, 106.8272", formatCoords(-6.1754, 106.8272))
        val now = 1_000_000_000L
        assertEquals("baru saja", formatFixAge(now - 2_000L, now))
        assertEquals("12 dtk lalu", formatFixAge(now - 12_000L, now))
        assertEquals("3 mnt lalu", formatFixAge(now - 185_000L, now))
        assertEquals("2 jam lalu", formatFixAge(now - 2 * 3_600_000L, now))
        assertEquals("baru saja", formatFixAge(now + 5_000L, now))
    }
}
