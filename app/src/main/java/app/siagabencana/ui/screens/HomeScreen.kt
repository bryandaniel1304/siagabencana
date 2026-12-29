package app.siagabencana.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.siagabencana.data.KIT_TOTAL
import app.siagabencana.data.Quake
import app.siagabencana.data.formatFixAge
import app.siagabencana.data.isFresh
import app.siagabencana.data.quakeLabel
import app.siagabencana.data.relativeTime
import app.siagabencana.data.safetyTips
import app.siagabencana.data.shortClock
import app.siagabencana.ui.components.ClayCard
import app.siagabencana.ui.components.ClayIconButton
import app.siagabencana.ui.components.ErrorCard
import app.siagabencana.ui.components.OfflineBanner
import app.siagabencana.ui.components.Pill
import app.siagabencana.ui.components.ProgressRing
import app.siagabencana.ui.components.PulseRings
import app.siagabencana.ui.components.QuakeRow
import app.siagabencana.ui.components.SectionHeader
import app.siagabencana.ui.components.SkeletonBlock
import app.siagabencana.ui.components.formatMagnitude
import app.siagabencana.ui.components.rememberReduceMotion
import app.siagabencana.ui.components.severityPalette
import app.siagabencana.ui.theme.LocalExtraColors
import app.siagabencana.viewmodel.LocationViewModel
import app.siagabencana.viewmodel.QuakeUiState
import app.siagabencana.viewmodel.QuakeViewModel
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    state: QuakeUiState,
    kitChecked: Set<String>,
    locationVm: LocationViewModel,
    onRefresh: () -> Unit,
    onQuakeClick: (Quake) -> Unit,
    onSeeAllQuakes: () -> Unit,
    onOpenGuides: () -> Unit,
    onOpenKit: () -> Unit,
    onOpenEmergency: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") {
            HomeHeader(refreshing = state.refreshing, onRefresh = onRefresh)
        }
        if (state.offline && state.latest != null) {
            item(key = "offline") {
                OfflineBanner(
                    text = "Kamu sedang offline — menampilkan data gempa terakhir yang tersimpan.",
                    onRetry = onRefresh,
                )
            }
        }
        item(key = "latest") {
            val latest = state.latest
            when {
                latest != null -> LatestQuakeCard(quake = latest, onClick = { onQuakeClick(latest) })
                state.loading || state.refreshing -> HeroSkeleton()
                else -> ErrorCard(
                    title = "Data gempa belum bisa dimuat",
                    message = state.error ?: "Periksa koneksi internet lalu coba lagi.",
                    onRetry = onRefresh,
                )
            }
        }
        item(key = "location") {
            val allQuakes = remember(state.latest, state.felt, state.recent) {
                (listOfNotNull(state.latest) + state.felt + state.recent).distinctBy { it.key }
            }
            LocationSection(
                locationVm = locationVm,
                quakes = allQuakes,
                onQuakeClick = onQuakeClick,
            )
        }
        item(key = "quick") {
            QuickActions(
                onOpenGuides = onOpenGuides,
                onOpenKit = onOpenKit,
                onOpenEmergency = onOpenEmergency,
            )
        }
        item(key = "kit") {
            KitProgressCard(
                checked = kitChecked.size.coerceAtMost(KIT_TOTAL),
                total = KIT_TOTAL,
                onClick = onOpenKit,
            )
        }
        item(key = "felt_header") {
            SectionHeader(
                title = "Gempa dirasakan",
                actionText = "Lihat semua",
                onAction = onSeeAllQuakes,
            )
        }
        // The latest quake is already the hero card — don't list it twice.
        val felt = state.felt.filter { it.key != state.latest?.key }
        if (felt.isEmpty()) {
            item(key = "felt_empty") {
                FeltEmpty(loading = state.loading || state.refreshing)
            }
        } else {
            items(felt.take(3), key = { "felt_${it.key}" }) { quake ->
                QuakeRow(quake = quake, onClick = { onQuakeClick(quake) })
            }
        }
        item(key = "tip") { TipCard() }
        item(key = "footer") { SourceFooter(updatedAt = state.updatedAt) }
    }
}

@Composable
private fun HomeHeader(refreshing: Boolean, onRefresh: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val reduceMotion = rememberReduceMotion()
    val spin = if (refreshing && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "refreshSpin")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
            label = "spin",
        )
        value
    } else {
        0f
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(colors.primary, colors.secondary))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Sos,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "SiagaBencana",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onBackground,
            )
            Text(
                text = "Tenang, siap, selamat.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        ClayIconButton(
            icon = Icons.Rounded.Refresh,
            contentDescription = if (refreshing) "Sedang memuat ulang data gempa" else "Muat ulang data gempa",
            onClick = onRefresh,
            enabled = !refreshing,
            iconModifier = Modifier.graphicsLayer { rotationZ = spin },
        )
    }
}

@Composable
private fun LatestQuakeCard(quake: Quake, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val palette = severityPalette(quake.magnitude)
    val fresh = remember(quake.key) { isFresh(quake) }

    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        cornerRadius = 28.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.solid),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "GEMPA TERKINI",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Pill(
                    text = relativeTime(quake),
                    background = extras.infoSoft,
                    foreground = colors.primary,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(124.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PulseRings(
                        color = palette.solid,
                        active = fresh,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "M",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            text = formatMagnitude(quake.magnitude),
                            style = MaterialTheme.typography.displayLarge,
                            color = palette.fg,
                        )
                        Text(
                            text = quakeLabel(quake.magnitude),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.fg,
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = quake.shortRegion,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${shortClock(quake.jam)} · ${quake.tanggal}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurfaceVariant,
                    )
                    if (quake.kedalaman.isNotBlank()) {
                        Text(
                            text = "Kedalaman ${quake.kedalaman}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    if (quake.dirasakan.isNotBlank()) {
                        Text(
                            text = "Dirasakan ${quake.dirasakan}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            TsunamiStrip(quake)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Lihat detail gempa",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.primary,
                )
            }
        }
    }
}

@Composable
private fun TsunamiStrip(quake: Quake) {
    val extras = LocalExtraColors.current
    val colors = MaterialTheme.colorScheme
    val potential = quake.isTsunamiPotential
    val safe = !potential &&
        quake.potensi.contains("tidak", ignoreCase = true) &&
        quake.potensi.contains("tsunami", ignoreCase = true)
    val bg: Color
    val fg: Color
    val icon: ImageVector
    when {
        potential -> {
            bg = extras.dangerSoft
            fg = extras.dangerDeep
            icon = Icons.Rounded.Warning
        }
        safe -> {
            bg = extras.successSoft
            fg = extras.successDeep
            icon = Icons.Rounded.CheckCircle
        }
        else -> {
            bg = colors.surfaceVariant
            fg = colors.onSurfaceVariant
            icon = Icons.Rounded.Info
        }
    }
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = quake.tsunamiStatus,
            style = MaterialTheme.typography.titleSmall,
            color = fg,
        )
    }
}

@Composable
private fun HeroSkeleton() {
    ClayCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SkeletonBlock(Modifier.width(120.dp).height(12.dp))
                Spacer(Modifier.weight(1f))
                SkeletonBlock(Modifier.width(72.dp).height(24.dp), cornerRadius = 12.dp)
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SkeletonBlock(Modifier.size(116.dp), cornerRadius = 28.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    SkeletonBlock(Modifier.fillMaxWidth().height(20.dp))
                    Spacer(Modifier.height(8.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(0.8f).height(20.dp))
                    Spacer(Modifier.height(12.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(0.6f).height(12.dp))
                    Spacer(Modifier.height(6.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(0.5f).height(12.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            SkeletonBlock(Modifier.fillMaxWidth().height(38.dp), cornerRadius = 14.dp)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Memuat data gempa terbaru dari BMKG…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuickActions(
    onOpenGuides: () -> Unit,
    onOpenKit: () -> Unit,
    onOpenEmergency: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        QuickTile(
            icon = Icons.Rounded.MenuBook,
            label = "Panduan",
            tint = colors.primary,
            tintBg = extras.infoSoft,
            onClick = onOpenGuides,
            modifier = Modifier.weight(1f),
        )
        QuickTile(
            icon = Icons.Rounded.Backpack,
            label = "Tas Siaga",
            tint = extras.successDeep,
            tintBg = extras.successSoft,
            onClick = onOpenKit,
            modifier = Modifier.weight(1f),
        )
        QuickTile(
            icon = Icons.Rounded.Call,
            label = "Darurat",
            tint = extras.dangerDeep,
            tintBg = extras.dangerSoft,
            onClick = onOpenEmergency,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    tintBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ClayCard(
        modifier = modifier,
        onClick = onClick,
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tintBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun KitProgressCard(checked: Int, total: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val complete = checked >= total && total > 0
    val title: String
    val subtitle: String
    when {
        checked == 0 -> {
            title = "Kesiapan tas siaga"
            subtitle = "Mulai lengkapi perlengkapan daruratmu."
        }
        complete -> {
            title = "Tas siaga sudah lengkap!"
            subtitle = "Luar biasa. Periksa ulang isinya setiap 6 bulan."
        }
        else -> {
            title = "Kesiapan tas siaga"
            subtitle = "Sedikit lagi — ${total - checked} item lagi agar tas siaga lengkap."
        }
    }
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        cornerRadius = 24.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressRing(
                progress = if (total == 0) 0f else checked / total.toFloat(),
                color = if (complete) extras.success else colors.primary,
                diameter = 60.dp,
                stroke = 7.dp,
            ) {
                Text(
                    text = "$checked/$total",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (complete) extras.successDeep else colors.primary,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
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
private fun FeltEmpty(loading: Boolean) {
    if (loading) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(2) {
                SkeletonBlock(Modifier.fillMaxWidth().height(86.dp), cornerRadius = 22.dp)
            }
        }
    } else {
        ClayCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
            Text(
                text = "Belum ada laporan gempa dirasakan dalam beberapa hari terakhir.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(18.dp),
            )
        }
    }
}

@Composable
private fun TipCard() {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val today = LocalDate.now()
    // Keyed on the date so the tip really changes at midnight even if the app stays open.
    val tip = remember(today) { safetyTips[today.dayOfYear % safetyTips.size] }
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = extras.infoSoft,
        cornerRadius = 24.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(extras.warningSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = extras.warning,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "TIPS SIAGA",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tip,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface,
                )
            }
        }
    }
}

@Composable
private fun SourceFooter(updatedAt: Long) {
    val now by produceState(System.currentTimeMillis(), updatedAt) {
        while (true) {
            value = System.currentTimeMillis()
            delay(1_000L)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Sumber data resmi: BMKG (bmkg.go.id)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (updatedAt > 0) {
            Text(
                text = "Diperbarui ${formatUpdatedAt(updatedAt)} · ${formatFixAge(updatedAt, now)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Cek otomatis tiap ${QuakeViewModel.AUTO_REFRESH_MS / 1000} dtk saat aplikasi terbuka",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

fun formatUpdatedAt(millis: Long): String = runCatching {
    DateTimeFormatter.ofPattern("HH:mm:ss")
        .withZone(ZoneId.of("Asia/Jakarta"))
        .format(Instant.ofEpochMilli(millis)) + " WIB"
}.getOrDefault("-")
