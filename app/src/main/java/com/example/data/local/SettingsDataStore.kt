package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "smart_waste_prefs")

data class AppSettingsPrefs(
    val darkTheme: Boolean = false,
    val languageCode: String = "en",
    val selectedLocality: String = "Vashi",
    val activeUserId: String? = null,
    val quizBestScore: Int = 0,
    val completedChallengesCsv: String = "",
    val scanCount: Int = 0,
    val seeded: Boolean = false,
    val lastUpdatedMillis: Long = System.currentTimeMillis(),
    val cachedWeatherJson: String? = null
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("language_code")
        val LOCALITY = stringPreferencesKey("selected_locality")
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val QUIZ_BEST = intPreferencesKey("quiz_best")
        val CHALLENGES_DONE = stringPreferencesKey("challenges_done")
        val SCAN_COUNT = intPreferencesKey("scan_count")
        val SEEDED = booleanPreferencesKey("seeded")
        val LAST_UPDATED = longPreferencesKey("last_updated_millis")
        val CACHED_WEATHER_JSON = stringPreferencesKey("cached_weather_json")
    }

    val prefsFlow: Flow<AppSettingsPrefs> = context.dataStore.data.map { prefs ->
        AppSettingsPrefs(
            darkTheme = prefs[Keys.DARK_THEME] ?: false,
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            selectedLocality = prefs[Keys.LOCALITY] ?: "Vashi",
            activeUserId = prefs[Keys.ACTIVE_USER_ID],
            quizBestScore = prefs[Keys.QUIZ_BEST] ?: 0,
            completedChallengesCsv = prefs[Keys.CHALLENGES_DONE] ?: "",
            scanCount = prefs[Keys.SCAN_COUNT] ?: 0,
            seeded = prefs[Keys.SEEDED] ?: false,
            lastUpdatedMillis = prefs[Keys.LAST_UPDATED] ?: System.currentTimeMillis(),
            cachedWeatherJson = prefs[Keys.CACHED_WEATHER_JSON]
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setSelectedLocality(locality: String) {
        context.dataStore.edit { it[Keys.LOCALITY] = locality }
    }

    suspend fun setActiveUserId(userId: String?) {
        context.dataStore.edit {
            if (userId == null) it.remove(Keys.ACTIVE_USER_ID)
            else it[Keys.ACTIVE_USER_ID] = userId
        }
    }

    suspend fun setSeeded(seeded: Boolean) {
        context.dataStore.edit {
            it[Keys.SEEDED] = seeded
            it[Keys.LAST_UPDATED] = System.currentTimeMillis()
        }
    }

    suspend fun touchLastUpdated() {
        context.dataStore.edit { it[Keys.LAST_UPDATED] = System.currentTimeMillis() }
    }

    suspend fun updateQuizBest(score: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.QUIZ_BEST] ?: 0
            if (score > current) prefs[Keys.QUIZ_BEST] = score
        }
    }

    suspend fun toggleChallengeDone(challengeId: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.CHALLENGES_DONE] ?: "").split(",").filter { it.isNotBlank() }.toMutableSet()
            if (current.contains(challengeId)) current.remove(challengeId) else current.add(challengeId)
            prefs[Keys.CHALLENGES_DONE] = current.joinToString(",")
        }
    }

    suspend fun incrementScanCount() {
        context.dataStore.edit { prefs ->
            prefs[Keys.SCAN_COUNT] = (prefs[Keys.SCAN_COUNT] ?: 0) + 1
        }
    }

    suspend fun saveCachedWeather(json: String) {
        context.dataStore.edit { it[Keys.CACHED_WEATHER_JSON] = json }
    }

    suspend fun resetAllPrefs() {
        context.dataStore.edit { it.clear() }
    }
}
