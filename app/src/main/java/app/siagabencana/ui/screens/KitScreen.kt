package app.siagabencana.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.siagabencana.data.KIT_TOTAL
import app.siagabencana.data.KitCategory
import app.siagabencana.data.KitItem
import app.siagabencana.data.kitCategories
import app.siagabencana.ui.components.ClayCard
import app.siagabencana.ui.components.ProgressRing
import app.siagabencana.ui.components.rememberReduceMotion
import app.siagabencana.ui.theme.LocalExtraColors

@Composable
fun KitScreen(
    kitChecked: Set<String>,
    onToggle: (String) -> Unit,
    onReset: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val checkedCount = kitChecked.count { id -> kitCategories.any { cat -> cat.items.any { it.id == id } } }
    val complete = checkedCount >= KIT_TOTAL && KIT_TOTAL > 0
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            Column {
                Text(
                    text = "Tas Siaga",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.onBackground,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Perlengkapan dasar untuk 3 hari pertama setelah bencana.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        item(key = "progress") {
            ClayCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressRing(
                            progress = if (KIT_TOTAL == 0) 0f else checkedCount / KIT_TOTAL.toFloat(),
                            color = if (complete) extras.success else colors.primary,
                            diameter = 82.dp,
                            stroke = 9.dp,
                        ) {
                            Text(
                                text = "$checkedCount/$KIT_TOTAL",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (complete) extras.successDeep else colors.primary,
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    complete -> "Tas siagamu sudah lengkap!"
                                    checkedCount == 0 -> "Ayo mulai siapkan"
                                    else -> "Terus lengkapi tasmu"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = when {
                                    complete -> "Mantap! Periksa ulang isinya setiap 6 bulan."
                                    checkedCount == 0 -> "Centang item yang sudah kamu siapkan di tas siaga."
                                    else -> "Kamu sudah menyiapkan $checkedCount dari $KIT_TOTAL item."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                    if (checkedCount > 0) {
                        Spacer(Modifier.height(6.dp))
                        TextButton(
                            onClick = { showResetDialog = true },
                            modifier = Modifier
                                .align(Alignment.End)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = "Atur ulang centang",
                                style = MaterialTheme.typography.labelLarge,
                                color = extras.dangerDeep,
                            )
                        }
                    }
                }
            }
        }
        kitCategories.forEach { category ->
            item(key = "cat_${category.id}") {
                CategoryHeader(category)
            }
            items(category.items, key = { "item_${it.id}" }) { item ->
                KitCheckRow(
                    item = item,
                    checked = item.id in kitChecked,
                    onToggle = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggle(item.id)
                    },
                )
            }
        }
        item(key = "footer") {
            Text(
                text = "Sesuaikan isi tas dengan kebutuhan keluarga — obat rutin, susu anak, atau kebutuhan khusus lainnya.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.onSurface,
            textContentColor = colors.onSurfaceVariant,
            title = {
                Text(
                    text = "Atur ulang tas siaga?",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = "Semua centang ($checkedCount item) akan dihapus. Kamu bisa mencentangnya lagi kapan saja.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onReset()
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = "Atur ulang",
                        style = MaterialTheme.typography.labelLarge,
                        color = extras.dangerDeep,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = "Batal",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primary,
                    )
                }
            },
        )
    }
}

@Composable
private fun CategoryHeader(category: KitCategory) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = category.icon,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = category.title,
            style = MaterialTheme.typography.titleLarge,
            color = colors.onBackground,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun KitCheckRow(
    item: KitItem,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val reduceMotion = rememberReduceMotion()
    val container by animateColorAsState(
        targetValue = if (checked) extras.successSoft else colors.surface,
        label = "kitContainer",
    )
    val border by animateColorAsState(
        targetValue = if (checked) extras.success.copy(alpha = 0.55f) else colors.outline,
        label = "kitBorder",
    )
    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
        label = "checkScale",
    )

    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                stateDescription = if (checked) "Sudah disiapkan" else "Belum disiapkan"
            },
        onClick = onToggle,
        cornerRadius = 20.dp,
        containerColor = container,
        borderColor = border,
        role = Role.Checkbox,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val boxShape = RoundedCornerShape(9.dp)
            val boxColor by animateColorAsState(
                targetValue = if (checked) extras.success else colors.surface,
                label = "boxColor",
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(boxShape)
                    .background(boxColor)
                    .border(
                        width = 2.dp,
                        color = if (checked) extras.success else colors.onSurfaceVariant.copy(alpha = 0.55f),
                        shape = boxShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colors.surface,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer {
                            scaleX = if (reduceMotion) (if (checked) 1f else 0f) else checkScale
                            scaleY = if (reduceMotion) (if (checked) 1f else 0f) else checkScale
                            alpha = if (reduceMotion) (if (checked) 1f else 0f) else checkScale
                        },
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (checked) extras.successDeep else colors.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}
