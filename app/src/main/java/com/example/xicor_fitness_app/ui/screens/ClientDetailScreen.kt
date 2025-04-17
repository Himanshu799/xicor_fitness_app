package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.xicor_fitness_app.viewmodel.ClientViewModel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.lazy.items
import com.example.xicor_fitness_app.data.db.converters.cmToFeetInches
import com.example.xicor_fitness_app.data.db.converters.kgToLbs
import com.example.xicor_fitness_app.data.db.prefrences.SettingsDataStore
import androidx.compose.ui.platform.LocalContext

@Composable
fun ClientDetailScreen(
    clientViewModel: ClientViewModel,
    clientId: Int,
    onBack: () -> Unit,
    onEdit: (com.example.xicor_fitness_app.data.db.entities.Client) -> Unit
) {
    val clientLiveData = clientViewModel.getClientById(clientId)
    val client by clientLiveData.observeAsState()

    val context = LocalContext.current
    val settingsDataStore = remember { SettingsDataStore(context) }
    val useMetric by settingsDataStore.metricUnits.collectAsState(initial = true)

    client?.let {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "Client Details",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        InfoRow(Icons.Default.Person, "Name", it.name)
                        InfoRow(Icons.Default.CalendarToday, "Age", it.age.toString())
                        InfoRow(Icons.Default.AccessTime, "Joined", it.dateJoined)
                        InfoRow(Icons.Default.LocationOn, "Address", it.address)
                        InfoRow(Icons.Default.Email, "Email", it.email)

                        // Dynamic Height and Weight
                        if (useMetric) {
                            InfoRow(Icons.Default.Height, "Height", "${it.height} cm")
                            InfoRow(Icons.Default.FitnessCenter, "Weight", "${it.weight} kg")
                        } else {
                            val (feet, inches) = cmToFeetInches(it.height)
                            val weightLbs = kgToLbs(it.weight)
                            InfoRow(Icons.Default.Height, "Height", "${feet} ft ${inches} in")
                            InfoRow(Icons.Default.FitnessCenter, "Weight", "${weightLbs} lbs")
                        }

                        InfoRow(Icons.Default.Phone, "Phone", it.phone)
                        InfoRow(Icons.Default.Flag, "Goal", it.goal)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                        Text("Back")
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Button(onClick = { onEdit(it) }, modifier = Modifier.weight(1f)) {
                        Text("Edit")
                    }
                }
            }
        }
    } ?: run {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Client not found.")
        }
    }
}
