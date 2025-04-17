package com.example.xicor_fitness_app.ui.screens

import android.app.DatePickerDialog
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

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items


import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.example.xicor_fitness_app.data.db.converters.kgToLbs
import com.example.xicor_fitness_app.data.db.converters.lbsToKg
import com.example.xicor_fitness_app.data.db.converters.cmToFeetInches
import com.example.xicor_fitness_app.data.db.converters.feetInchesToCm
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import androidx.compose.foundation.lazy.grid.GridItemSpan

@Composable
fun ClientListScreen(viewModel: ClientViewModel, navController: NavHostController) {
    val clientList by viewModel.clients.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {

        // Header spans both columns
        item(span = { GridItemSpan(2) }) {
            Text(
                text = "Client List",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Add button spans both columns
        item(span = { GridItemSpan(2) }) {
            Button(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Client +")
            }
        }

        if (clientList.isEmpty()) {
            item(span = { GridItemSpan(2) }) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No clients found.")
                }
            }
        } else {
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

    // Show dialog outside scrollable layout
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


@Composable
fun AddClientDialog(onDismiss: () -> Unit, onSave: (Client) -> Unit) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val focusRequesters = List(10) { remember { FocusRequester() } }

    val settingsDataStore = remember { com.example.xicor_fitness_app.data.db.prefrences.SettingsDataStore(context) }
    val useMetric by settingsDataStore.metricUnits.collectAsState(initial = true)

    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var dateJoined by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }

    var goal by remember { mutableStateOf("Weight Loss") }


    var heightCm by remember { mutableStateOf("") }
    var heightFeet by remember { mutableStateOf("") }
    var heightInches by remember { mutableStateOf("") }

    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val calendar = Calendar.getInstance()
    var dateJoinedLocal by remember { mutableStateOf<LocalDate?>(null) }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            dateJoinedLocal = LocalDate.of(year, month + 1, dayOfMonth)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    fun isValid(): Boolean {
        return name.isNotBlank() && goal.isNotBlank()
    }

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
                goal = goal,
                email = email,
                height = height.toFloat(),
                weight = weight.toFloat(),
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Client") },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp), // Set scrollable height
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }) }
                item { OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") }) }
                item { OutlinedTextField(value = goal, onValueChange = { goal = it }, label = { Text("Goal") }) }

                if (useMetric) {
                    item {
                        OutlinedTextField(
                            value = heightCm,
                            onValueChange = { heightCm = it },
                            label = { Text("Height (cm)") }
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            label = { Text("Weight (kg)") }
                        )
                    }
                } else {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = heightFeet,
                                onValueChange = { heightFeet = it },
                                label = { Text("Height (ft)") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = heightInches,
                                onValueChange = { heightInches = it },
                                label = { Text("Height (in)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            label = { Text("Weight (lbs)") }
                        )
                    }
                }

                item { OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }) }
                item { OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }) }
                item { OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }) }

                item {
                    OutlinedTextField(
                        value = dateJoinedLocal?.format(dateFormatter) ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Date Joined") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { datePickerDialog.show() },
                        enabled = false,
                        trailingIcon = {
                            IconButton(onClick = { datePickerDialog.show() }) {
                                Icon(Icons.Default.DateRange, contentDescription = "Pick date")
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (isValid()) {
                    val finalWeight = if (useMetric) {
                        weight.toFloatOrNull() ?: 0f
                    } else {
                        lbsToKg(weight.toFloatOrNull() ?: 0f)
                    }

                    val finalHeight = if (useMetric) {
                        heightCm.toFloatOrNull() ?: 0f
                    } else {
                        feetInchesToCm(
                            heightFeet.toIntOrNull() ?: 0,
                            heightInches.toIntOrNull() ?: 0
                        )
                    }

                    onSave(
                        Client(
                            name = name,
                            age = age.toIntOrNull() ?: 0,
                            goal = goal,
                            height = finalHeight,
                            weight = finalWeight,
                            phone = phone,
                            email = email,
                            address = address,
                            dateJoined = dateJoinedLocal?.format(dateFormatter) ?: ""
                        )
                    )
                } else {
                    Toast.makeText(context, "Please fill in required fields", Toast.LENGTH_SHORT).show()
                }
            }) {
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



