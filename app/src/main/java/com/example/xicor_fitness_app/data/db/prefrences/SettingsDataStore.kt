package com.example.xicor_fitness_app.data.db.prefrences

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.Flow

private val Context.dataStore by preferencesDataStore(name = "user_settings")

object SettingsKeys {
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val NOTIFICATIONS = booleanPreferencesKey("notifications")
    val METRIC_UNITS = booleanPreferencesKey("metric_units")
}

class SettingsDataStore(private val context: Context) {

    val darkMode: Flow<Boolean> = context.dataStore.data
        .map { it[SettingsKeys.DARK_MODE] ?: false }

    val notifications: Flow<Boolean> = context.dataStore.data
        .map { it[SettingsKeys.NOTIFICATIONS] ?: true }

    val metricUnits: Flow<Boolean> = context.dataStore.data
        .map { it[SettingsKeys.METRIC_UNITS] ?: true }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[SettingsKeys.DARK_MODE] = enabled }
    }

    suspend fun setNotifications(enabled: Boolean) {
        context.dataStore.edit { it[SettingsKeys.NOTIFICATIONS] = enabled }
    }

    suspend fun setMetricUnits(enabled: Boolean) {
        context.dataStore.edit { it[SettingsKeys.METRIC_UNITS] = enabled }
    }

    /**
     * Call this in onResume or after permission request to reflect current permissions.
     */
    suspend fun syncPermissionsWithSystem() {
        val notificationsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Assume granted on older Android versions
        }

        context.dataStore.edit {
            it[SettingsKeys.NOTIFICATIONS] = notificationsGranted
        }
    }
}
