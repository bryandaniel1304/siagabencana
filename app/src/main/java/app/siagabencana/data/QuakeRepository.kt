package app.siagabencana.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Official public BMKG endpoints (data.bmkg.go.id). */
class QuakeRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun fetch(): QuakeFeed = coroutineScope {
        val latestDeferred = async(Dispatchers.IO) { get(URL_LATEST) }
        val feltDeferred = async(Dispatchers.IO) {
            runCatching { BmkgParser.parseList(get(URL_FELT)) }.getOrDefault(emptyList())
        }
        val recentDeferred = async(Dispatchers.IO) {
            runCatching { BmkgParser.parseList(get(URL_RECENT)) }.getOrDefault(emptyList())
        }

        val latest = BmkgParser.parseLatest(latestDeferred.await())
            ?: throw IOException("Format data gempa BMKG tidak dikenali")
        QuakeFeed(
            latest = latest,
            felt = feltDeferred.await(),
            recent = recentDeferred.await(),
        )
    }

    private fun get(url: String): String {
        val request = Request.Builder()
            .url(url)
            // Always hit BMKG for fresh JSON: never serve a cached copy from the
            // device or an intermediate proxy.
            .header("Accept", "application/json")
            .header("Cache-Control", "no-cache, no-store, max-age=0")
            .header("Pragma", "no-cache")
            .header("User-Agent", "SiagaBencana-Android/0.1")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            return response.body?.string()?.takeIf { it.isNotBlank() }
                ?: throw IOException("Respons BMKG kosong")
        }
    }

    companion object {
        const val URL_LATEST = "https://data.bmkg.go.id/DataMKG/TEWS/autogempa.json"
        const val URL_FELT = "https://data.bmkg.go.id/DataMKG/TEWS/gempadirasakan.json"
        const val URL_RECENT = "https://data.bmkg.go.id/DataMKG/TEWS/gempaterkini.json"
    }
}
