package com.example.xicor_fitness_app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.xicor_fitness_app.data.db.entities.Client
import com.example.xicor_fitness_app.ui.components.ClientCard
import com.example.xicor_fitness_app.viewmodel.ClientViewModel
import androidx.compose.runtime.*
import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.navigation.NavHostController
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester

@Composable
fun ClientListScreen(viewModel: ClientViewModel , navController: NavHostController) {
    val clientList by viewModel.clients.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Client List",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Button(
            onClick = { showDialog = true },
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Text("Add Client +")
        }

        if (clientList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No clients found.")
            }
        } else {
            LazyColumn {
                items(clientList) { client ->
                    ClientCard(
                        client = client,
                        onDelete = { viewModel.deleteClient(client) },
                        onClick = {
                            navController.navigate("clientDetails/${client.id}")
                        },
                        onAllInfoClick = {
                            navController.navigate("fetchAllInfo/${client.id}")
                        }
                    )
                }
            }

        }

        if (showDialog) {
            AddClientDialog(
                onDismiss = { showDialog = false },
                onSave = { client ->
                    viewModel.addClient(client)
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun AddClientDialog(onDismiss: () -> Unit, onSave: (Client) -> Unit) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val focusRequesters = List(10) { remember { FocusRequester() } }

    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var dateJoined by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var history by remember { mutableStateOf("") }

    var fitnessLevel by remember { mutableStateOf("Beginner") }
    var goal by remember { mutableStateOf("Weight Loss") }

    val fitnessOptions = listOf("Beginner", "Intermediate", "Expert")
    val goalOptions = listOf("Weight Loss", "Muscle Gain", "Endurance", "Flexibility", "General Fitness")

    var errors by remember {
        mutableStateOf<MutableMap<String, String?>>(
            mutableMapOf(
                "name" to null,
                "age" to null,
                "email" to null,
                "phone" to null,
                "height" to null,
                "weight" to null
            )
        )
    }


    fun validateAndSave() {
        val newErrors = mutableMapOf<String, String?>()
        val isValidEmail = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val isValidPhone = phone.length == 10 && phone.all { it.isDigit() }
        val isValidHeight = height.toFloatOrNull()?.let { it in 50f..250f } ?: false
        val isValidWeight = weight.toFloatOrNull()?.let { it in 20f..300f } ?: false
        val isValidAge = age.toIntOrNull()?.let { it in 1..120 } ?: false

        if (name.isBlank()) newErrors["name"] = "Name cannot be empty"
        if (!isValidAge) newErrors["age"] = "Age must be 1–120"
        if (!isValidPhone) newErrors["phone"] = "Phone must be 10 digits"
        if (!isValidEmail) newErrors["email"] = "Invalid email format"
        if (!isValidHeight) newErrors["height"] = "Height must be 50–250 cm"
        if (!isValidWeight) newErrors["weight"] = "Weight must be 20–300 kg"

        if (newErrors.values.any { it != null }) {
            errors = newErrors
            Toast.makeText(context, "Fix the errors above", Toast.LENGTH_SHORT).show()
            return
        }

        onSave(
            Client(
                name = name,
                age = age.toInt(),
                dateJoined = dateJoined,
                address = address,
                phone = phone,
                fitnessLevel = fitnessLevel,
                goal = goal,
                email = email,
                height = height.toFloat(),
                weight = weight.toFloat(),
                history = history
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Client") },
        text = {
            Box(modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp, max = 500.dp)) {
                LazyColumn(modifier = Modifier.padding(horizontal = 8.dp)) {
                    item {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; errors["name"] = null },
                            label = { Text("Name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequesters[0]),
                            isError = errors["name"] != null,
                            supportingText = { errors["name"]?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusRequesters[1].requestFocus() })
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = age,
                            onValueChange = { age = it; errors["age"] = null },
                            label = { Text("Age") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequesters[1]),
                            isError = errors["age"] != null,
                            supportingText = { errors["age"]?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusRequesters[2].requestFocus() })
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = dateJoined,
                            onValueChange = { dateJoined = it },
                            label = { Text("Date Joined") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequesters[2]),
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusRequesters[3].requestFocus() })
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Address") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequesters[3]),
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusRequesters[4].requestFocus() })
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; errors["email"] = null },
                            label = { Text("Email") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequesters[4]),
                            isError = errors["email"] != null,
                            supportingText = { errors["email"]?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusRequesters[5].requestFocus() })
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = height,
                            onValueChange = { height = it; errors["height"] = null },
                            label = { Text("Height (cm)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequesters[5]),
                            isError = errors["height"] != null,
                            supportingText = { errors["height"]?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusRequesters[6].requestFocus() })
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it; errors["weight"] = null },
                            label = { Text("Weight (kg)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequesters[6]),
                            isError = errors["weight"] != null,
                            supportingText = { errors["weight"]?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusRequesters[7].requestFocus() })
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = history,
                            onValueChange = { history = it },
                            label = { Text("Medical History") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequesters[7]),
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusRequesters[8].requestFocus() })
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it; errors["phone"] = null },
                            label = { Text("Phone") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequesters[8]),
                            isError = errors["phone"] != null,
                            supportingText = { errors["phone"]?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusRequesters[9].requestFocus() })
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = fitnessLevel,
                            onValueChange = { fitnessLevel = it },
                            label = { Text("Fitness Level") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequesters[9]),
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { }) // Optional
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = goal,
                            onValueChange = { goal = it },
                            label = { Text("Goal") },
                            modifier = Modifier
                                .fillMaxWidth(),
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                validateAndSave()
                            })
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { validateAndSave() }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DropdownSelector(label: String, options: List<String>, selected: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(text = label)
        Box {
            OutlinedTextField(
                value = selected,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) }
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}



