package app.siagabencana.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime

@Serializable
data class Quake(
    val tanggal: String = "",
    val jam: String = "",
    val dateTime: String = "",
    val coordinates: String = "",
    val lintang: String = "",
    val bujur: String = "",
    val magnitude: Double = 0.0,
    val kedalaman: String = "",
    val wilayah: String = "",
    val potensi: String = "",
    val dirasakan: String = "",
    val shakemap: String? = null,
) {
    /** Stable identity across refreshes. */
    val key: String get() = "$dateTime|$wilayah"

    /** Region text without the BMKG "Pusat gempa berada di ..." boilerplate. */
    val shortRegion: String
        get() = wilayah
            .removePrefix("Pusat gempa berada di ")
            .removePrefix("Pusat gempa berada ")
            .ifBlank { wilayah }
            .replaceFirstChar { it.uppercase() }

    val isTsunamiPotential: Boolean
        get() {
            val p = potensi.lowercase()
            if (p.isBlank() || p.contains("tidak")) return false
            return p.contains("tsunami")
        }

    val tsunamiStatus: String
        get() = when {
            isTsunamiPotential -> "Berpotensi tsunami"
            potensi.contains("tidak", ignoreCase = true) && potensi.contains("tsunami", ignoreCase = true) ->
                "Tidak berpotensi tsunami"
            potensi.isBlank() -> "Belum ada keterangan potensi tsunami"
            else -> "Tidak ada peringatan tsunami dari BMKG"
        }
}

enum class QuakeLevel { LOW, MID, HIGH }

fun quakeLevel(magnitude: Double): QuakeLevel = when {
    magnitude < 4.0 -> QuakeLevel.LOW
    magnitude < 6.0 -> QuakeLevel.MID
    else -> QuakeLevel.HIGH
}

fun quakeLabel(magnitude: Double): String = when {
    magnitude < 3.0 -> "Mikro"
    magnitude < 4.5 -> "Ringan"
    magnitude < 6.0 -> "Sedang"
    magnitude < 7.0 -> "Kuat"
    else -> "Sangat Kuat"
}

fun quakeInstant(quake: Quake): Instant? =
    runCatching { OffsetDateTime.parse(quake.dateTime).toInstant() }.getOrNull()

fun relativeTime(quake: Quake, now: Instant = Instant.now()): String {
    val t = quakeInstant(quake) ?: return quake.tanggal
    val minutes = Duration.between(t, now).toMinutes().coerceAtLeast(0)
    return when {
        minutes < 1 -> "Baru saja"
        minutes < 60 -> "$minutes menit lalu"
        minutes < 60 * 24 -> "${minutes / 60} jam lalu"
        minutes < 60 * 24 * 30 -> "${minutes / (60 * 24)} hari lalu"
        else -> quake.tanggal
    }
}

/** "09:48 WIB" from "09:48:19 WIB". */
fun shortClock(jam: String): String {
    val parts = jam.trim().split(" ")
    val clock = parts.firstOrNull().orEmpty()
    val zone = parts.getOrNull(1).orEmpty()
    val hhmm = clock.split(":").take(2).joinToString(":")
    return listOf(hhmm, zone).filter { it.isNotBlank() }.joinToString(" ")
}

/** Latest significant quake is "fresh" for 6 hours — drives the pulse animation. */
fun isFresh(quake: Quake, now: Instant = Instant.now()): Boolean {
    val t = quakeInstant(quake) ?: return false
    val age = Duration.between(t, now).toMinutes()
    return age in -5..360
}

object BmkgParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun parseLatest(raw: String): Quake? = runCatching {
        val root = json.parseToJsonElement(raw) as JsonObject
        val gempa = (root["Infogempa"] as? JsonObject)?.get("gempa")
        quakeFrom(gempa)
    }.getOrNull()

    fun parseList(raw: String): List<Quake> = runCatching {
        val root = json.parseToJsonElement(raw) as JsonObject
        val gempa = (root["Infogempa"] as? JsonObject)?.get("gempa") ?: return emptyList()
        when (gempa) {
            is JsonArray -> gempa.mapNotNull { quakeFrom(it) }
            is JsonObject -> listOfNotNull(quakeFrom(gempa))
            else -> emptyList()
        }.distinctBy { it.key }
    }.getOrDefault(emptyList())

    private fun quakeFrom(element: JsonElement?): Quake? {
        val o = element as? JsonObject ?: return null
        fun str(key: String): String {
            val e = o[key] ?: return ""
            return if (e is JsonPrimitive) e.contentOrNull.orEmpty() else ""
        }
        val magnitude = str("Magnitude").replace(",", ".").toDoubleOrNull() ?: return null
        val wilayah = str("Wilayah").trim()
        if (wilayah.isBlank()) return null
        return Quake(
            tanggal = str("Tanggal").trim(),
            jam = str("Jam").trim(),
            dateTime = str("DateTime").trim(),
            coordinates = str("Coordinates").trim(),
            lintang = str("Lintang").trim(),
            bujur = str("Bujur").trim(),
            magnitude = magnitude,
            kedalaman = str("Kedalaman").trim(),
            wilayah = wilayah,
            potensi = str("Potensi").trim(),
            dirasakan = str("Dirasakan").trim(),
            shakemap = str("Shakemap").trim().ifBlank { null },
        )
    }
}

data class QuakeFeed(
    val latest: Quake,
    val felt: List<Quake>,
    val recent: List<Quake>,
)
