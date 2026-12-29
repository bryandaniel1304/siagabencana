package app.siagabencana.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.siagabencana.data.Quake
import app.siagabencana.data.QuakeCache
import app.siagabencana.data.QuakeRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

data class QuakeUiState(
    val latest: Quake? = null,
    val felt: List<Quake> = emptyList(),
    val recent: List<Quake> = emptyList(),
    val updatedAt: Long = 0L,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val offline: Boolean = false,
    val error: String? = null,
)

class QuakeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = QuakeRepository()
    private val cache = QuakeCache(application)

    private val _state = MutableStateFlow(QuakeUiState())
    val state: StateFlow<QuakeUiState> = _state.asStateFlow()
    private var autoRetries = 0
    private var fetchInFlight = false

    init {
        viewModelScope.launch {
            val cached = cache.read()
            if (cached?.latest != null) {
                _state.update {
                    it.copy(
                        latest = cached.latest,
                        felt = cached.felt,
                        recent = cached.recent,
                        updatedAt = cached.updatedAt,
                        loading = false,
                    )
                }
            }
            refresh()
        }
    }

    /** Manual refresh (button): shows the spinner in the header. */
    fun refresh() = startFetch(silent = false)

    /**
     * Background foreground-poll refresh: fetches fresh BMKG data without the
     * spinner, so an open screen updates quietly every [AUTO_REFRESH_MS].
     */
    fun refreshSilently() = startFetch(silent = true)

    private fun startFetch(silent: Boolean) {
        if (fetchInFlight) return
        fetchInFlight = true
        viewModelScope.launch {
            try {
                if (!silent) _state.update { it.copy(refreshing = true, error = null) }
                runCatching { repository.fetch() }
                    .onSuccess { feed ->
                        autoRetries = 0
                        val now = System.currentTimeMillis()
                        cache.write(feed, now)
                        _state.update {
                            it.copy(
                                latest = feed.latest,
                                felt = feed.felt,
                                recent = feed.recent,
                                updatedAt = now,
                                loading = false,
                                refreshing = false,
                                offline = false,
                                error = null,
                            )
                        }
                    }
                    .onFailure { e ->
                        _state.update {
                            if (silent && it.latest != null) {
                                // Keep the last good data visible; only flag offline.
                                it.copy(
                                    loading = false,
                                    refreshing = false,
                                    offline = true,
                                )
                            } else {
                                it.copy(
                                    loading = false,
                                    refreshing = false,
                                    offline = it.latest != null,
                                    error = friendlyMessage(e),
                                )
                            }
                        }
                        // First request after a cold start can fail while the radio wakes up:
                        // retry a couple of times automatically before showing the error.
                        if (_state.value.latest == null && autoRetries < 2) {
                            autoRetries++
                            viewModelScope.launch {
                                delay(2_500L)
                                refresh()
                            }
                        }
                    }
            } finally {
                fetchInFlight = false
            }
        }
    }

    companion object {
        /** How often an open app re-checks BMKG while in the foreground. */
        const val AUTO_REFRESH_MS = 30_000L
    }

    fun findQuake(key: String): Quake? {
        val s = _state.value
        return s.latest?.takeIf { it.key == key }
            ?: s.felt.firstOrNull { it.key == key }
            ?: s.recent.firstOrNull { it.key == key }
    }

    private fun friendlyMessage(e: Throwable): String = when (e) {
        is IOException -> "Tidak dapat terhubung ke BMKG. Periksa koneksi internet kamu, lalu coba lagi."
        else -> e.message ?: "Terjadi kesalahan saat memuat data."
    }
}
