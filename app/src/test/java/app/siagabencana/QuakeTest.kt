package app.siagabencana

import app.siagabencana.data.BmkgParser
import app.siagabencana.data.Quake
import app.siagabencana.data.QuakeLevel
import app.siagabencana.data.quakeLabel
import app.siagabencana.data.quakeLevel
import app.siagabencana.data.relativeTime
import app.siagabencana.data.shortClock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class QuakeTest {

    private val latestJson = """
        {"Infogempa":{"gempa":{"Tanggal":"17 Des 2026","Jam":"09:48:19 WIB",
        "DateTime":"2026-12-17T02:48:19+00:00","Coordinates":"-4.07,121.81",
        "Lintang":"4.07 LS","Bujur":"121.81 BT","Magnitude":"2.8","Kedalaman":"10 km",
        "Wilayah":"Pusat gempa berada di darat 9 km Barat Daya Kolaka Timur",
        "Potensi":"Gempa ini dirasakan untuk diteruskan pada masyarakat",
        "Dirasakan":"II - III Kolaka Timur","Shakemap":"20261217094819.mmi.jpg"}}}
    """.trimIndent()

    private val feltJson = """
        {"Infogempa":{"gempa":[
        {"Tanggal":"17 Des 2026","Jam":"09:48:19 WIB","DateTime":"2026-12-17T02:48:19+00:00",
        "Magnitude":"2.8","Kedalaman":"10 km","Wilayah":"Pusat gempa berada di darat 9 km Barat Daya Kolaka Timur",
        "Potensi":"Tidak berpotensi tsunami","Dirasakan":"II - III Kolaka Timur"},
        {"Tanggal":"16 Des 2026","Jam":"07:47:27 WIB","DateTime":"2026-12-16T00:47:27+00:00",
        "Magnitude":"3.8","Kedalaman":"9 km","Wilayah":"Pusat gempa berada di laut 33 km utara Ruteng Manggarai NTT",
        "Potensi":"Tidak berpotensi tsunami","Dirasakan":"III Kab. Manggarai"},
        {"Tanggal":"16 Des 2026","Jam":"07:47:27 WIB","DateTime":"2026-12-16T00:47:27+00:00",
        "Magnitude":"3.8","Kedalaman":"9 km","Wilayah":"Pusat gempa berada di laut 33 km utara Ruteng Manggarai NTT",
        "Potensi":"Tidak berpotensi tsunami","Dirasakan":"III Kab. Manggarai"},
        {"Tanggal":"rusak","Wilayah":"Tanpa magnitudo"}
        ]}}
    """.trimIndent()

    private fun quake(mag: Double, potensi: String = "") = Quake(
        magnitude = mag,
        potensi = potensi,
        wilayah = "Pusat gempa berada di laut 50 km barat laut Palu",
        dateTime = "2026-12-17T02:48:19+00:00",
        tanggal = "17 Des 2026",
        jam = "09:48:19 WIB",
    )

    @Test
    fun parsesLatestQuakeFromBmkgPayload() {
        val q = BmkgParser.parseLatest(latestJson)
        assertNotNull(q)
        q!!
        assertEquals(2.8, q.magnitude, 0.0001)
        assertEquals("10 km", q.kedalaman)
        assertEquals("II - III Kolaka Timur", q.dirasakan)
        assertEquals("Darat 9 km Barat Daya Kolaka Timur", q.shortRegion)
        assertEquals("09:48 WIB", shortClock(q.jam))
        assertFalse(q.isTsunamiPotential)
    }

    @Test
    fun parsesFeltListDeduplicatesAndSkipsMalformedRows() {
        val list = BmkgParser.parseList(feltJson)
        assertEquals(2, list.size)
        assertEquals(2.8, list[0].magnitude, 0.0001)
        assertEquals(3.8, list[1].magnitude, 0.0001)
        assertEquals("Tidak berpotensi tsunami", list[0].tsunamiStatus)
    }

    @Test
    fun invalidPayloadReturnsNullAndEmptyList() {
        assertNull(BmkgParser.parseLatest("<html>bukan json</html>"))
        assertTrue(BmkgParser.parseList("").isEmpty())
    }

    @Test
    fun detectsTsunamiPotentialFromText() {
        assertTrue(quake(7.4, "Berpotensi tsunami untuk wilayah Pantai Barat Sumatra").isTsunamiPotential)
        assertEquals("Berpotensi tsunami", quake(7.4, "Berpotensi tsunami").tsunamiStatus)
        assertFalse(quake(5.0, "Tidak berpotensi tsunami").isTsunamiPotential)
        assertEquals("Tidak berpotensi tsunami", quake(5.0, "Tidak berpotensi tsunami").tsunamiStatus)
        assertFalse(quake(3.0, "Gempa ini dirasakan untuk diteruskan pada masyarakat").isTsunamiPotential)
    }

    @Test
    fun classifiesMagnitudeLevelsAndLabels() {
        assertEquals(QuakeLevel.LOW, quakeLevel(2.8))
        assertEquals(QuakeLevel.LOW, quakeLevel(3.9))
        assertEquals(QuakeLevel.MID, quakeLevel(4.0))
        assertEquals(QuakeLevel.MID, quakeLevel(5.9))
        assertEquals(QuakeLevel.HIGH, quakeLevel(6.0))
        assertEquals("Mikro", quakeLabel(2.8))
        assertEquals("Ringan", quakeLabel(4.0))
        assertEquals("Sedang", quakeLabel(5.4))
        assertEquals("Kuat", quakeLabel(6.5))
        assertEquals("Sangat Kuat", quakeLabel(7.2))
    }

    @Test
    fun formatsRelativeTimeInIndonesian() {
        val now = Instant.parse("2026-12-17T03:03:19Z")
        assertEquals("15 menit lalu", relativeTime(quake(3.0), now))
        assertEquals("2 jam lalu", relativeTime(quake(3.0), Instant.parse("2026-12-17T04:50:00Z")))
        assertEquals("Baru saja", relativeTime(quake(3.0), Instant.parse("2026-12-17T02:48:40Z")))
    }
}
