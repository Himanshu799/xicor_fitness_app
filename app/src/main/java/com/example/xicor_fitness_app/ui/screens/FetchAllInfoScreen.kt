package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.xicor_fitness_app.viewmodel.ClientViewModel
import com.example.xicor_fitness_app.viewmodel.WorkoutViewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.example.xicor_fitness_app.data.db.converters.cmToFeetInches
import com.example.xicor_fitness_app.data.db.converters.kgToLbs
import com.example.xicor_fitness_app.data.db.prefrences.SettingsDataStore

@Composable
fun FetchAllInfoScreen(
    navController: NavController,
    clientId: Int,
    clientViewModel: ClientViewModel,
    workoutViewModel: WorkoutViewModel
) {
    val clientList by clientViewModel.clients.collectAsState()
    val workoutSessions by workoutViewModel.getSessionsForClient(clientId).collectAsState(initial = emptyList())
    val client = clientList.find { it.id == clientId }

    val context = LocalContext.current
    val settingsDataStore = remember { SettingsDataStore(context) }
    val useMetric by settingsDataStore.metricUnits.collectAsState(initial = true)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "Full Client Data",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        item {
            if (client != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Client Details",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        InfoRow(Icons.Default.Person, "Name", client.name)
                        InfoRow(Icons.Default.CalendarToday, "Age", client.age.toString())
                        InfoRow(Icons.Default.Email, "Email", client.email)
                        InfoRow(Icons.Default.Phone, "Phone", client.phone)
                        InfoRow(Icons.Default.Flag, "Goal", client.goal)

                        // Height and Weight Display
                        if (useMetric) {
                            InfoRow(Icons.Default.FitnessCenter, "Weight", "${client.weight} kg")
                            InfoRow(Icons.Default.Height, "Height", "${client.height} cm")
                        } else {
                            val weightLbs = kgToLbs(client.weight)
                            val (feet, inches) = cmToFeetInches(client.height)
                            InfoRow(Icons.Default.FitnessCenter, "Weight", "${weightLbs} lbs")
                            InfoRow(Icons.Default.Height, "Height", "${feet} ft ${inches} in")
                        }

                        InfoRow(Icons.Default.LocationOn, "Address", client.address)
                        InfoRow(Icons.Default.AccessTime, "Joined", client.dateJoined)
                    }
                }
            } else {
                Text("Client not found.")
            }
        }

        item {
            Divider(modifier = Modifier.padding(vertical = 8.dp))
        }

        item {
            Text(
                text = "Workout History",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
        }

        if (workoutSessions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = "No workouts recorded.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(workoutSessions) { session ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = "Workout",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = session.exerciseName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Exercise Date: ${session.date}  • Exercise Duration: ${session.durationInSeconds} Sec",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(90.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
