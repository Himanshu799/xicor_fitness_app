package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.xicor_fitness_app.data.db.prefrences.SettingsDataStore

import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val settingsDataStore = remember { SettingsDataStore(context) }

    val darkMode by settingsDataStore.darkMode.collectAsState(initial = false)
    val notifications by settingsDataStore.notifications.collectAsState(initial = true)
    val metricUnits by settingsDataStore.metricUnits.collectAsState(initial = true)

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Settings", style = MaterialTheme.typography.headlineSmall)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SettingToggle(
                title = "Dark Mode",
                checked = darkMode,
                onCheckedChange = {
                    scope.launch { settingsDataStore.setDarkMode(it) }
                }
            )

            SettingToggle(
                title = "Enable Notifications",
                checked = notifications,
                onCheckedChange = {
                    scope.launch { settingsDataStore.setNotifications(it) }
                }
            )

            SettingToggle(
                title = "Use Metric Units",
                checked = metricUnits,
                onCheckedChange = {
                    scope.launch { settingsDataStore.setMetricUnits(it) }
                }
            )

            Divider()

            Text("About", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Client Fitness Tracker v1.0\nDeveloped for Sarah Thompson’s personal training business.")

            Spacer(modifier = Modifier.height(8.dp))

            Text("Support", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("For help, contact: support@fittrackapp.com")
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
