package com.krishikanakku.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "krishi_settings")

data class UserSettings(
    val defaultRubberRate: Double = 0.0,
    val defaultPepperRate: Double = 0.0,
    val defaultCoffeeRate: Double = 0.0,
    val language: String = "ml",
    val darkMode: Boolean = false,
    val syncFolderUri: String? = null,
    val lastSyncTime: Long = 0L
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val RUBBER_RATE = doublePreferencesKey("default_rubber_rate")
        val PEPPER_RATE = doublePreferencesKey("default_pepper_rate")
        val COFFEE_RATE = doublePreferencesKey("default_coffee_rate")
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SYNC_FOLDER_URI = stringPreferencesKey("sync_folder_uri")
        val LAST_SYNC_TIME = longPreferencesKey("last_sync_time")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            defaultRubberRate = prefs[Keys.RUBBER_RATE] ?: 0.0,
            defaultPepperRate = prefs[Keys.PEPPER_RATE] ?: 0.0,
            defaultCoffeeRate = prefs[Keys.COFFEE_RATE] ?: 0.0,
            language = prefs[Keys.LANGUAGE] ?: "ml",
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            syncFolderUri = prefs[Keys.SYNC_FOLDER_URI],
            lastSyncTime = prefs[Keys.LAST_SYNC_TIME] ?: 0L
        )
    }

    suspend fun saveDefaultRates(rubberRate: Double, pepperRate: Double, coffeeRate: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.RUBBER_RATE] = rubberRate.coerceAtLeast(0.0)
            prefs[Keys.PEPPER_RATE] = pepperRate.coerceAtLeast(0.0)
            prefs[Keys.COFFEE_RATE] = coffeeRate.coerceAtLeast(0.0)
        }
    }

    suspend fun setLanguage(languageCode: String) {
        context.dataStore.edit { prefs -> prefs[Keys.LANGUAGE] = languageCode }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.DARK_MODE] = enabled }
    }

    suspend fun setSyncFolderUri(uri: String?) {
        context.dataStore.edit { prefs ->
            if (uri == null) prefs.remove(Keys.SYNC_FOLDER_URI)
            else prefs[Keys.SYNC_FOLDER_URI] = uri
        }
    }

    suspend fun setLastSyncTime(timeMillis: Long) {
        context.dataStore.edit { prefs -> prefs[Keys.LAST_SYNC_TIME] = timeMillis }
    }
}
