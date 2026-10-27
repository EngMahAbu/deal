package com.korashigroup.deal.core.data.session

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import com.korashigroup.deal.core.network.TokenStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.GeneralSecurityException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Keeps the session in DataStore, encrypted with a Tink AES-256-GCM key that is itself wrapped by the Android
 * Keystore. The decrypted session is cached in memory because OkHttp reads the token synchronously on every call.
 */
@Singleton
class SessionStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) : TokenStore {
    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create {
        context.preferencesDataStoreFile(FILE_NAME)
    }
    private val aead: Aead by lazy {
        AeadConfig.register()
        AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, KEYSET_PREFS)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }
    private val mutex = Mutex()
    private val cached = MutableStateFlow<StoredSession?>(null)

    @Volatile
    private var loaded = false

    /** The stored session, read from disk on first collection; null when signed out. */
    val session: Flow<StoredSession?> = flow {
        ensureLoaded()
        emitAll(cached)
    }

    override fun accessToken(): String? = current()?.accessToken

    /** Blocks once on the first call if nothing has loaded the session yet; OkHttp threads may get here first. */
    fun current(): StoredSession? {
        if (!loaded) runBlocking { ensureLoaded() }
        return cached.value
    }

    suspend fun save(session: StoredSession) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val plain = json.encodeToString(StoredSession.serializer(), session).encodeToByteArray()
            val encrypted = Base64.encodeToString(
                aead.encrypt(plain, ASSOCIATED_DATA),
                Base64.NO_WRAP
            )
            dataStore.edit { it[SESSION_KEY] = encrypted }
            cached.value = session
            loaded = true
        }
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        mutex.withLock {
            dataStore.edit { it.remove(SESSION_KEY) }
            cached.value = null
            loaded = true
        }
    }

    private suspend fun ensureLoaded() {
        if (loaded) return
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (loaded) return@withLock
                val stored = dataStore.data.first()[SESSION_KEY]
                val session = stored?.let(::decrypt)
                // Unreadable data (e.g. a backup restored onto a device whose Keystore never held the key) means
                // signed out; drop it so it is not decrypted again on every launch.
                if (stored != null && session == null) dataStore.edit { it.remove(SESSION_KEY) }
                cached.value = session
                loaded = true
            }
        }
    }

    private fun decrypt(stored: String): StoredSession? = try {
        val plain = aead.decrypt(Base64.decode(stored, Base64.NO_WRAP), ASSOCIATED_DATA)
        json.decodeFromString(StoredSession.serializer(), plain.decodeToString())
    } catch (_: GeneralSecurityException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: SerializationException) {
        null
    }

    private companion object {
        // Both files are excluded from backup in res/xml.
        const val FILE_NAME = "session"
        const val KEYSET_PREFS = "deal_session_keyset"
        const val KEYSET_NAME = "session_keyset"
        const val MASTER_KEY_URI = "android-keystore://deal_session_master_key"
        val ASSOCIATED_DATA = "deal-session".encodeToByteArray()
        val SESSION_KEY = stringPreferencesKey("session")
    }
}
