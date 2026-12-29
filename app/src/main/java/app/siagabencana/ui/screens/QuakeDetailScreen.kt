package app.siagabencana.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.siagabencana.data.Quake
import app.siagabencana.data.isFresh
import app.siagabencana.data.quakeLabel
import app.siagabencana.data.relativeTime
import app.siagabencana.ui.components.ClayCard
import app.siagabencana.ui.components.ClayIconButton
import app.siagabencana.ui.components.Pill
import app.siagabencana.ui.components.PulseRings
import app.siagabencana.ui.components.TopBar
import app.siagabencana.ui.components.formatMagnitude
import app.siagabencana.ui.components.severityPalette
import app.siagabencana.ui.theme.LocalExtraColors

@Composable
fun QuakeDetailScreen(
    quake: Quake?,
    waiting: Boolean,
    onBack: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenGuide: () -> Unit,
) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize()) {
        TopBar(
            title = "Detail Gempa",
            onBack = onBack,
            actions = {
                if (quake != null) {
                    ClayIconButton(
                        icon = Icons.Rounded.Share,
                        contentDescription = "Bagikan info gempa",
                        onClick = { shareQuake(context, quake) },
                    )
                }
            },
        )
        if (quake == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "hero") { DetailHero(quake) }
            item(key = "map") { MapLinkCard(onOpenMap) }
            item(key = "tsunami") { TsunamiStatusCard(quake) }
            item(key = "info") { DetailInfoCard(quake) }
            item(key = "actions") { QuakeActionsCard(onOpenGuide) }
            item(key = "note") {
                Text(
                    text = "Data resmi BMKG. Selalu ikuti arahan petugas di lapangan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun DetailHero(quake: Quake) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val palette = severityPalette(quake.magnitude)
    val fresh = remember(quake.key) { isFresh(quake) }
    ClayCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Pill(
                    text = "Skala ${quakeLabel(quake.magnitude)}",
                    background = palette.bg,
                    foreground = palette.fg,
                )
                Pill(
                    text = relativeTime(quake),
                    background = extras.infoSoft,
                    foreground = colors.primary,
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier.size(168.dp),
                contentAlignment = Alignment.Center,
            ) {
                PulseRings(
                    color = palette.solid,
                    active = fresh,
                    modifier = Modifier.fillMaxSize(),
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "MAGNITUDO",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = formatMagnitude(quake.magnitude),
                        style = MaterialTheme.typography.displayLarge,
                        color = palette.fg,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = quake.wilayah,
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${quake.tanggal} · ${quake.jam}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun TsunamiStatusCard(quake: Quake) {
    val extras = LocalExtraColors.current
    val colors = MaterialTheme.colorScheme
    val potential = quake.isTsunamiPotential
    val safe = !potential &&
        quake.potensi.contains("tidak", ignoreCase = true) &&
        quake.potensi.contains("tsunami", ignoreCase = true)
    val bg: Color
    val fg: Color
    val icon: ImageVector
    val detail: String
    when {
        potential -> {
            bg = extras.dangerSoft
            fg = extras.dangerDeep
            icon = Icons.Rounded.Warning
            detail = "Jauhi pantai dan alur sungai. Ikuti arahan BMKG serta petugas."
        }
        safe -> {
            bg = extras.successSoft
            fg = extras.successDeep
            icon = Icons.Rounded.CheckCircle
            detail = "Tidak ada peringatan tsunami untuk gempa ini."
        }
        else -> {
            bg = colors.surfaceVariant
            fg = colors.onSurfaceVariant
            icon = Icons.Rounded.Info
            detail = "Selalu waspadai informasi resmi dari BMKG."
        }
    }
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        containerColor = bg,
        borderColor = fg.copy(alpha = 0.3f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = quake.tsunamiStatus,
                    style = MaterialTheme.typography.titleMedium,
                    color = fg,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = fg,
                )
            }
        }
    }
}

@Composable
private fun DetailInfoCard(quake: Quake) {
    val colors = MaterialTheme.colorScheme
    ClayCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DetailRow("Waktu", "${quake.tanggal} · ${quake.jam}")
            HorizontalDivider(color = colors.outline.copy(alpha = 0.7f))
            DetailRow("Kedalaman", quake.kedalaman.ifBlank { "-" })
            HorizontalDivider(color = colors.outline.copy(alpha = 0.7f))
            DetailRow(
                "Koordinat",
                if (quake.lintang.isNotBlank() && quake.bujur.isNotBlank()) {
                    "${quake.lintang} · ${quake.bujur}"
                } else {
                    quake.coordinates.ifBlank { "-" }
                },
            )
            HorizontalDivider(color = colors.outline.copy(alpha = 0.7f))
            DetailRow("Dirasakan", quake.dirasakan.ifBlank { "Tidak ada laporan dirasakan" })
            HorizontalDivider(color = colors.outline.copy(alpha = 0.7f))
            DetailRow("Potensi", quake.potensi.ifBlank { "Belum ada keterangan dari BMKG" })
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val colors = MaterialTheme.colorScheme
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier
                .width(92.dp)
                .padding(top = 2.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MapLinkCard(onOpenMap: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpenMap,
        cornerRadius = 24.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(extras.dangerSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Map,
                    contentDescription = null,
                    tint = extras.dangerDeep,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Lihat di peta",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Lokasi epikenter, jarak & arah dari posisimu saat ini.",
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
}

@Composable
private fun QuakeActionsCard(onOpenGuide: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpenGuide,
        cornerRadius = 24.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(extras.infoSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MenuBook,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Apa yang harus dilakukan?",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Panduan evakuasi gempa — bisa dibaca tanpa internet.",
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
}

private fun shareQuake(context: Context, quake: Quake) {
    val text = buildString {
        append("Info gempa BMKG: M ${formatMagnitude(quake.magnitude)}, ${quake.wilayah}. ")
        append("Kedalaman ${quake.kedalaman}. ${quake.jam}, ${quake.tanggal}. ")
        append("${quake.tsunamiStatus}. ")
        append("Sumber: BMKG (bmkg.go.id)")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Bagikan info gempa"))
    }
}
