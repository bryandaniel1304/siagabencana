package app.siagabencana.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.siagabencana.data.Guide
import app.siagabencana.data.GuideAccent
import app.siagabencana.data.GuideStep
import app.siagabencana.ui.components.ClayCard
import app.siagabencana.ui.components.Palette
import app.siagabencana.ui.components.SegmentedTabs
import app.siagabencana.ui.components.TopBar
import app.siagabencana.ui.components.accentPalette
import app.siagabencana.ui.theme.LocalExtraColors

@Composable
fun GuideDetailScreen(
    guide: Guide?,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopBar(title = guide?.title ?: "Panduan", onBack = onBack)
        if (guide == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Panduan tidak ditemukan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Column
        }
        GuideContent(guide)
    }
}

@Composable
private fun GuideContent(guide: Guide) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val palette = accentPalette(guide.accent)
    var tab by rememberSaveable { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "hero") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.bg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = guide.icon,
                        contentDescription = null,
                        tint = palette.fg,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = guide.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onBackground,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = guide.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
        item(key = "intro") {
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                containerColor = extras.infoSoft,
                borderColor = colors.outline,
            ) {
                Text(
                    text = guide.intro,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
        item(key = "tabs") {
            SegmentedTabs(
                options = listOf("Saat Terjadi", "Sebelum", "Sesudah"),
                selectedIndex = tab,
                onSelect = { tab = it },
                modifier = Modifier.padding(vertical = 2.dp),
            )
        }
        when (tab) {
            0 -> {
                itemsIndexed(guide.during, key = { index, step -> "step_${guide.id}_$index" }) { index, step ->
                    StepCard(number = index + 1, step = step, palette = palette)
                }
                item(key = "donts") { DontsCard(guide.donts) }
                val hotline = guide.hotline
                if (hotline != null) {
                    item(key = "hotline") { HotlineCard(hotline) }
                }
            }
            1 -> {
                itemsIndexed(guide.before, key = { index, _ -> "before_${guide.id}_$index" }) { _, tip ->
                    TipRow(tip = tip, palette = accentPalette(GuideAccent.BLUE))
                }
            }
            else -> {
                itemsIndexed(guide.after, key = { index, _ -> "after_${guide.id}_$index" }) { _, tip ->
                    TipRow(tip = tip, palette = accentPalette(GuideAccent.TEAL))
                }
            }
        }
        item(key = "note") {
            Text(
                text = "Informasi keselamatan umum. Ikuti selalu arahan petugas di lapangan.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun StepCard(number: Int, step: GuideStep, palette: Palette) {
    val colors = MaterialTheme.colorScheme
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(palette.bg)
                    .border(1.5.dp, palette.solid.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.fg,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = step.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun DontsCard(donts: List<String>) {
    val extras = LocalExtraColors.current
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        containerColor = extras.dangerSoft,
        borderColor = extras.danger.copy(alpha = 0.3f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = extras.dangerDeep,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Jangan dilakukan",
                    style = MaterialTheme.typography.titleMedium,
                    color = extras.dangerDeep,
                )
            }
            Spacer(Modifier.height(8.dp))
            donts.forEach { dont ->
                Row(
                    modifier = Modifier.padding(vertical = 5.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(extras.dangerDeep.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = extras.dangerDeep,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = dont,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extras.dangerDeep,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HotlineCard(hotline: String) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(extras.infoSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Butuh bantuan? Hubungi",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = hotline,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
            }
        }
    }
}

@Composable
private fun TipRow(tip: String, palette: Palette) {
    val colors = MaterialTheme.colorScheme
    val isBefore = palette == accentPalette(GuideAccent.BLUE)
    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(palette.bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isBefore) Icons.Rounded.Shield else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = palette.fg,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = tip,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 4.dp),
            )
        }
    }
}
