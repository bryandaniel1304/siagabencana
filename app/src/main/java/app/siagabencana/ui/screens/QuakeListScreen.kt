package app.siagabencana.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.siagabencana.data.Quake
import app.siagabencana.ui.components.ClayCard
import app.siagabencana.ui.components.OfflineBanner
import app.siagabencana.ui.components.QuakeRow
import app.siagabencana.ui.components.RefreshButton
import app.siagabencana.ui.components.SegmentedTabs
import app.siagabencana.ui.components.SkeletonBlock
import app.siagabencana.ui.components.TopBar
import app.siagabencana.viewmodel.QuakeUiState

@Composable
fun QuakeListScreen(
    state: QuakeUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onQuakeClick: (Quake) -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val list = if (tab == 0) state.felt else state.recent
    val initialLoading = state.latest == null && (state.loading || state.refreshing)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "topbar") {
            TopBar(
                title = "Info Gempa",
                onBack = onBack,
                actions = {
                    RefreshButton(refreshing = state.refreshing, onClick = onRefresh)
                },
            )
        }
        if (state.offline && state.latest != null) {
            item(key = "offline") {
                OfflineBanner(
                    text = "Menampilkan data terakhir yang tersimpan.",
                    onRetry = onRefresh,
                )
            }
        }
        item(key = "tabs") {
            SegmentedTabs(
                options = listOf("Dirasakan", "Terkini M5+"),
                selectedIndex = tab,
                onSelect = { tab = it },
            )
        }
        when {
            initialLoading -> {
                items(4) { index ->
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(88.dp),
                        cornerRadius = 22.dp,
                    )
                }
            }
            list.isEmpty() -> {
                item(key = "empty") {
                    ClayCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                        Text(
                            text = if (tab == 0) {
                                "Belum ada laporan gempa dirasakan dalam beberapa hari terakhir."
                            } else {
                                "Belum ada data gempa berkekuatan M5+ baru-baru ini."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                        )
                    }
                }
            }
            else -> {
                items(list, key = { "${tab}_${it.key}" }) { quake ->
                    QuakeRow(quake = quake, onClick = { onQuakeClick(quake) })
                }
            }
        }
        if (state.updatedAt > 0) {
            item(key = "updated") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Sumber data resmi: BMKG · Diperbarui ${formatUpdatedAt(state.updatedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    )
                }
            }
        }
    }
}
