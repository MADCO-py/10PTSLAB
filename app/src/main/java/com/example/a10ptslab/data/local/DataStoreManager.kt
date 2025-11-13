package com.example.a10ptslab.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.a10ptslab.data.local.entity.AssetEntity
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "crypto_prefs")

class DataStoreManager(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    companion object {
        private val ASSETS_KEY = stringPreferencesKey("assets")
        private val LAST_UPDATE_KEY = stringPreferencesKey("last_update")
    }

    suspend fun saveAssets(assets: List<AssetEntity>, timestamp: String) {
        context.dataStore.edit { preferences ->
            preferences[ASSETS_KEY] = json.encodeToString(assets)
            preferences[LAST_UPDATE_KEY] = timestamp
        }
    }

    suspend fun getAssets(): List<AssetEntity>? {
        val preferences = context.dataStore.data.first()
        val assetsJson = preferences[ASSETS_KEY]
        return assetsJson?.let {
            try {
                json.decodeFromString<List<AssetEntity>>(it)
            } catch (_: Exception) {
                null
            }
        }
    }

    suspend fun getLastUpdateTime(): String? {
        val preferences = context.dataStore.data.first()
        return preferences[LAST_UPDATE_KEY]
    }
}
