package com.example.clientfitnesstracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.clientfitnesstracker.viewmodel.ClientViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState



@Composable
fun ClientDetailScreen(
    clientViewModel: ClientViewModel,
    clientId: Int,
    onBack: () -> Unit,
    onEdit: (com.example.clientfitnesstracker.data.db.entities.Client) -> Unit
) {
    val clientLiveData = clientViewModel.getClientById(clientId)
    val client by clientLiveData.observeAsState()


    client?.let {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text("Client Details", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))

            Text("Name: ${it.name}", style = MaterialTheme.typography.bodyLarge)
            Text("Age: ${it.age}")
            Text("Joined Date: ${it.dateJoined}")
            Text("Address: ${it.address}")
            Text("Email: ${it.email}")
            Text("Height: ${it.height} cm")
            Text("Weight: ${it.weight} kg")
            Text("Phone: ${it.phone}")
            Text("Fitness Level: ${it.fitnessLevel}")
            Text("Goal: ${it.goal}")
            Text("Medical History: ${it.history}")

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                    Text("Back")
                }

                Spacer(modifier = Modifier.width(16.dp))

                Button(onClick = { onEdit(it) }, modifier = Modifier.weight(1f)) {
                    Text("Edit")
                }
            }
        }
    } ?: run {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text("Client not found.")
        }
    }
}
