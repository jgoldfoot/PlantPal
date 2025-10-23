package com.plantpal.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "plantpal_preferences")

class PreferencesManager(private val context: Context) {

    companion object {
        private val CLAUDE_API_KEY = stringPreferencesKey("claude_api_key")
        private val SENSOR_POLL_INTERVAL_HOURS = intPreferencesKey("sensor_poll_interval_hours")
        private val MOCK_SENSOR_MODE = booleanPreferencesKey("mock_sensor_mode")
        private val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val claudeApiKey: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[CLAUDE_API_KEY]
        }

    val sensorPollIntervalHours: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[SENSOR_POLL_INTERVAL_HOURS] ?: 1
        }

    val isMockSensorMode: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[MOCK_SENSOR_MODE] ?: false
        }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[NOTIFICATIONS_ENABLED] ?: true
        }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[ONBOARDING_COMPLETED] ?: false
        }

    suspend fun setClaudeApiKey(apiKey: String) {
        context.dataStore.edit { preferences ->
            preferences[CLAUDE_API_KEY] = apiKey
        }
    }

    suspend fun setSensorPollInterval(hours: Int) {
        context.dataStore.edit { preferences ->
            preferences[SENSOR_POLL_INTERVAL_HOURS] = hours
        }
    }

    suspend fun setMockSensorMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[MOCK_SENSOR_MODE] = enabled
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun clearApiKey() {
        context.dataStore.edit { preferences ->
            preferences.remove(CLAUDE_API_KEY)
        }
    }
}
