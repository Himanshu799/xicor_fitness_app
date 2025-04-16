package com.example.xicor_fitness_app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.xicor_fitness_app.data.db.entities.Client

@Composable
fun ClientCard(client: Client, onDelete: () -> Unit, onClick: () -> Unit, onAllInfoClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text("Name: ${client.name}", style = MaterialTheme.typography.titleMedium)
            Text("Age: ${client.age}")
            Text("Joined: ${client.dateJoined}")

            Spacer(Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onAllInfoClick) {
                    Text("All Data Of Client")
                }

                TextButton(onClick = onDelete) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}


