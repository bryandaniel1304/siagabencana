package app.siagabencana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.siagabencana.data.Quake
import app.siagabencana.data.shortClock
import app.siagabencana.ui.theme.JakartaSans
import java.util.Locale

fun formatMagnitude(magnitude: Double): String = String.format(Locale.US, "%.1f", magnitude)

@Composable
fun MagnitudeBadge(
    magnitude: Double,
    modifier: Modifier = Modifier,
    width: Dp = 60.dp,
    height: Dp = 64.dp,
) {
    val palette = severityPalette(magnitude)
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .size(width = width, height = height)
            .clip(shape)
            .background(palette.bg)
            .border(1.5.dp, palette.solid.copy(alpha = 0.35f), shape),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "M",
            style = MaterialTheme.typography.labelSmall,
            color = palette.fg,
        )
        Text(
            text = formatMagnitude(magnitude),
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = JakartaSans,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = palette.fg,
        )
    }
}

@Composable
fun QuakeRow(
    quake: Quake,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val extras = app.siagabencana.ui.theme.LocalExtraColors.current
    ClayCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        cornerRadius = 22.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MagnitudeBadge(quake.magnitude)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = quake.shortRegion,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${shortClock(quake.jam)} · ${quake.tanggal}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (quake.dirasakan.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Dirasakan ${quake.dirasakan}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (quake.isTsunamiPotential) {
                    Spacer(Modifier.height(6.dp))
                    Pill(
                        text = "Berpotensi tsunami",
                        background = extras.dangerSoft,
                        foreground = extras.dangerDeep,
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                )
            }
        }
    }
}
