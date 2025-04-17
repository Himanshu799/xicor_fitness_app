package com.example.xicor_fitness_app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.xicor_fitness_app.data.db.prefrences.SettingsDataStore
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.xicor_fitness_app.utils.scheduleAppointmentNotifications
import androidx.work.WorkManager
import android.util.Log



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val settingsDataStore = remember { SettingsDataStore(context) }

    val darkMode by settingsDataStore.darkMode.collectAsState(initial = false)
    val notifications by settingsDataStore.notifications.collectAsState(initial = true)
    val vibrationEnabled by settingsDataStore.vibrationEnabled.collectAsState(initial = true)
    val metricUnits by settingsDataStore.metricUnits.collectAsState(initial = true)

    val scope = rememberCoroutineScope()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            scope.launch {
                settingsDataStore.setNotifications(isGranted)
            }
        }
    )

    val vibrationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            scope.launch {
                settingsDataStore.setVibrationEnabled(isGranted)
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Settings", style = MaterialTheme.typography.headlineSmall)
                }
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                SettingToggle(
                    title = "Dark Mode",
                    checked = darkMode,
                    onCheckedChange = {
                        scope.launch { settingsDataStore.setDarkMode(it) }
                    }
                )
            }

            item {
                SettingToggle(
                    title = "Enable Notifications",
                    checked = notifications,
                    onCheckedChange = { enabled ->
                        scope.launch {
                            settingsDataStore.setNotifications(enabled)
                        }
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        // Start or cancel the notification worker
                        if (enabled) {
                            scheduleAppointmentNotifications(context) // ← Add this
                        } else {
                            WorkManager.getInstance(context).cancelUniqueWork("appointment_notification_worker") // ← Add this
                        }
                    }
                )
            }

            item {
                SettingToggle(
                    title = "Enable Vibration",
                    checked = vibrationEnabled,
                    onCheckedChange = { enabled ->
                        scope.launch {
                            settingsDataStore.setVibrationEnabled(enabled)
                        }
                        if (enabled) {
                            vibrationPermissionLauncher.launch(Manifest.permission.VIBRATE)
                        }
                    }
                )
            }

            item {
                SettingToggle(
                    title = "Use Metric Units",
                    checked = metricUnits,
                    onCheckedChange = {
                        scope.launch { settingsDataStore.setMetricUnits(it) }
                    }
                )
            }

            item { Divider() }

            item {
                Text("About", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            item {
                Text("Client Fitness Tracker v1.0\nDeveloped for Sarah Thompson’s personal training business.")
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                Text("Support", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            item {
                Text("For help, contact: support@fittrackapp.com")
            }
        }
    }
}

@Composable
fun SettingToggle(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
