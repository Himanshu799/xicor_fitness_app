
package com.example.xicor_fitness_app.data.db.prefrences
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.Flow

private val Context.dataStore by preferencesDataStore(name = "user_settings")

object SettingsKeys {
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val NOTIFICATIONS = booleanPreferencesKey("notifications")
    val METRIC_UNITS = booleanPreferencesKey("metric_units")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
}

class SettingsDataStore(private val context: Context) {
    val darkMode: Flow<Boolean> = context.dataStore.data
        .map { it[SettingsKeys.DARK_MODE] ?: false }

    val notifications: Flow<Boolean> = context.dataStore.data
        .map { it[SettingsKeys.NOTIFICATIONS] ?: true }

    val metricUnits: Flow<Boolean> = context.dataStore.data
        .map { it[SettingsKeys.METRIC_UNITS] ?: true }

    val vibrationEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[SettingsKeys.VIBRATION_ENABLED] ?: true }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[SettingsKeys.DARK_MODE] = enabled }
    }

    suspend fun setNotifications(enabled: Boolean) {
        context.dataStore.edit { it[SettingsKeys.NOTIFICATIONS] = enabled }
    }

    suspend fun setMetricUnits(enabled: Boolean) {
        context.dataStore.edit { it[SettingsKeys.METRIC_UNITS] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SettingsKeys.VIBRATION_ENABLED] = enabled
        }
    }
}
