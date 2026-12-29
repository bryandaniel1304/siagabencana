package app.siagabencana.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

private val Context.siagaDataStore by preferencesDataStore(name = "siaga_store")

@Serializable
data class Contact(
    val id: String,
    val name: String,
    val phone: String,
)

data class CachedQuakes(
    val latest: Quake?,
    val felt: List<Quake>,
    val recent: List<Quake>,
    val updatedAt: Long,
)

private val storeJson = Json { ignoreUnknownKeys = true }

/** Emergency kit checklist + family contacts, persisted locally. */
class SafetyRepository(private val context: Context) {

    private object Keys {
        val KIT_CHECKED = stringSetPreferencesKey("kit_checked")
        val CONTACTS = stringPreferencesKey("contacts")
    }

    val kitChecked: Flow<Set<String>> =
        context.siagaDataStore.data.map { it[Keys.KIT_CHECKED] ?: emptySet() }

    val contacts: Flow<List<Contact>> =
        context.siagaDataStore.data.map { prefs ->
            prefs[Keys.CONTACTS]?.let { raw ->
                runCatching { storeJson.decodeFromString<List<Contact>>(raw) }.getOrDefault(emptyList())
            } ?: emptyList()
        }

    suspend fun toggleKit(id: String) {
        context.siagaDataStore.edit { prefs ->
            val current = prefs[Keys.KIT_CHECKED] ?: emptySet()
            prefs[Keys.KIT_CHECKED] = if (id in current) current - id else current + id
        }
    }

    suspend fun resetKit() {
        context.siagaDataStore.edit { it[Keys.KIT_CHECKED] = emptySet() }
    }

    suspend fun addContact(name: String, phone: String) {
        val contact = Contact(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            phone = phone.trim(),
        )
        context.siagaDataStore.edit { prefs ->
            val current = prefs[Keys.CONTACTS]?.let { raw ->
                runCatching { storeJson.decodeFromString<List<Contact>>(raw) }.getOrDefault(emptyList())
            } ?: emptyList()
            prefs[Keys.CONTACTS] = storeJson.encodeToString(current + contact)
        }
    }

    suspend fun deleteContact(id: String) {
        context.siagaDataStore.edit { prefs ->
            val current = prefs[Keys.CONTACTS]?.let { raw ->
                runCatching { storeJson.decodeFromString<List<Contact>>(raw) }.getOrDefault(emptyList())
            } ?: emptyList()
            prefs[Keys.CONTACTS] = storeJson.encodeToString(current.filterNot { it.id == id })
        }
    }
}

/** Last-known BMKG data so the app still shows something useful without internet. */
class QuakeCache(private val context: Context) {

    private object Keys {
        val LATEST = stringPreferencesKey("cache_latest")
        val FELT = stringPreferencesKey("cache_felt")
        val RECENT = stringPreferencesKey("cache_recent")
        val UPDATED_AT = longPreferencesKey("cache_updated_at")
    }

    suspend fun read(): CachedQuakes? {
        val prefs = context.siagaDataStore.data.first()
        val latestRaw = prefs[Keys.LATEST] ?: return null
        return CachedQuakes(
            latest = runCatching { storeJson.decodeFromString<Quake>(latestRaw) }.getOrNull(),
            felt = prefs[Keys.FELT]?.let { runCatching { storeJson.decodeFromString<List<Quake>>(it) }.getOrDefault(emptyList()) }.orEmpty(),
            recent = prefs[Keys.RECENT]?.let { runCatching { storeJson.decodeFromString<List<Quake>>(it) }.getOrDefault(emptyList()) }.orEmpty(),
            updatedAt = prefs[Keys.UPDATED_AT] ?: 0L,
        )
    }

    suspend fun write(feed: QuakeFeed, updatedAt: Long) {
        context.siagaDataStore.edit { prefs ->
            prefs[Keys.LATEST] = storeJson.encodeToString(feed.latest)
            prefs[Keys.FELT] = storeJson.encodeToString(feed.felt)
            prefs[Keys.RECENT] = storeJson.encodeToString(feed.recent)
            prefs[Keys.UPDATED_AT] = updatedAt
        }
    }
}
