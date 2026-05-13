package com.vangelnum.wishes.core.auth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private val accessKey = stringPreferencesKey(KEY_ACCESS_TOKEN)
    private val refreshKey = stringPreferencesKey(KEY_REFRESH_TOKEN)

    private val accessTokenRef = AtomicReference<String?>(null)
    private val refreshTokenRef = AtomicReference<String?>(null)

    @Volatile
    private var loaded: Boolean = false

    private suspend fun loadFromDiskIfNeeded() {
        if (loaded) return
        val prefs = dataStore.data.first()
        accessTokenRef.set(prefs[accessKey])
        refreshTokenRef.set(prefs[refreshKey])
        loaded = true
    }

    /** Synchronous read — safe to call from OkHttp threads (background only). */
    val accessToken: String?
        get() {
            if (!loaded) {
                runBlocking { loadFromDiskIfNeeded() }
            }
            return accessTokenRef.get()
        }

    val refreshToken: String?
        get() {
            if (!loaded) {
                runBlocking { loadFromDiskIfNeeded() }
            }
            return refreshTokenRef.get()
        }

    suspend fun hasRefreshToken(): Boolean {
        loadFromDiskIfNeeded()
        return refreshTokenRef.get() != null
    }

    suspend fun saveTokens(access: String, refresh: String) {
        accessTokenRef.set(access)
        refreshTokenRef.set(refresh)
        dataStore.edit { prefs ->
            prefs[accessKey] = access
            prefs[refreshKey] = refresh
        }
        loaded = true
    }

    fun saveTokensBlocking(access: String, refresh: String) {
        runBlocking { saveTokens(access, refresh) }
    }

    suspend fun clear() {
        accessTokenRef.set(null)
        refreshTokenRef.set(null)
        dataStore.edit { prefs ->
            prefs.remove(accessKey)
            prefs.remove(refreshKey)
        }
        loaded = true
    }

    fun clearBlocking() {
        runBlocking { clear() }
    }

    companion object {
        private const val KEY_ACCESS_TOKEN = "auth_access_token"
        private const val KEY_REFRESH_TOKEN = "auth_refresh_token"
    }
}
