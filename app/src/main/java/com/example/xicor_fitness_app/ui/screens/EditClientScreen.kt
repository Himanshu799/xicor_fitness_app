package com.example.clientfitnesstracker.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.livedata.observeAsState
import com.example.clientfitnesstracker.viewmodel.ClientViewModel
import com.example.clientfitnesstracker.data.db.entities.Client

import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusDirection


@Composable
fun EditClientScreen(
    clientId: Int,
    clientViewModel: ClientViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clientLiveData = clientViewModel.getClientById(clientId)
    val client by clientLiveData.observeAsState()
    val focusManager = LocalFocusManager.current


    client?.let { existingClient ->
        var name by remember { mutableStateOf(existingClient.name) }
        var age by remember { mutableStateOf(existingClient.age.toString()) }
        var dateJoined by remember { mutableStateOf(existingClient.dateJoined) }
        var address by remember { mutableStateOf(existingClient.address) }
        var phone by remember { mutableStateOf(existingClient.phone) }
        var email by remember { mutableStateOf(existingClient.email) }
        var height by remember { mutableStateOf(existingClient.height.toString()) }
        var weight by remember { mutableStateOf(existingClient.weight.toString()) }
        var fitnessLevel by remember { mutableStateOf(existingClient.fitnessLevel) }
        var goal by remember { mutableStateOf(existingClient.goal) }
        var history by remember { mutableStateOf(existingClient.history) }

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


        Scaffold(
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Button(
                        onClick = {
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
                                return@Button
                            }

                            val updatedClient = existingClient.copy(
                                name = name,
                                age = age.toInt(),
                                dateJoined = dateJoined,
                                address = address,
                                phone = phone,
                                email = email,
                                height = height.toFloat(),
                                weight = weight.toFloat(),
                                fitnessLevel = fitnessLevel,
                                goal = goal,
                                history = history
                            )
                            clientViewModel.updateClient(updatedClient)
                            Toast.makeText(context, "Client updated", Toast.LENGTH_SHORT).show()
                            onBack()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save")
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                contentPadding = innerPadding,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                item {
                    Text("Edit Client", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item { ErrorField("name", name, errors, { name = it }, ImeAction.Next) { focusManager.moveFocus(FocusDirection.Down) } }
                item { ErrorField("age", age, errors, { age = it }, ImeAction.Next) { focusManager.moveFocus(FocusDirection.Down) } }
                item { StandardField("Date Joined", dateJoined, { dateJoined = it }, ImeAction.Next) { focusManager.moveFocus(FocusDirection.Down) } }
                item { StandardField("Address", address, { address = it }, ImeAction.Next) { focusManager.moveFocus(FocusDirection.Down) } }
                item { ErrorField("email", email, errors, { email = it }, ImeAction.Next) { focusManager.moveFocus(FocusDirection.Down) } }
                item { ErrorField("height", height, errors, { height = it }, ImeAction.Next) { focusManager.moveFocus(FocusDirection.Down) } }
                item { ErrorField("weight", weight, errors, { weight = it }, ImeAction.Next) { focusManager.moveFocus(FocusDirection.Down) } }
                item { StandardField("Medical History", history, { history = it }, ImeAction.Next) { focusManager.moveFocus(FocusDirection.Down) } }
                item { ErrorField("phone", phone, errors, { phone = it }, ImeAction.Next) { focusManager.moveFocus(FocusDirection.Down) } }
                item { StandardField("Fitness Level", fitnessLevel, { fitnessLevel = it }, ImeAction.Next) { focusManager.moveFocus(FocusDirection.Down) } }
                item { StandardField("Goal", goal, { goal = it }, ImeAction.Done) {
                    // Trigger save action
                    Toast.makeText(context, "Saving client...", Toast.LENGTH_SHORT).show()
                    // Repeat the validation + updateClient block here or call a shared function
                } }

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
@Composable
fun ErrorField(
    label: String,
    value: String,
    errors: MutableMap<String, String?>,
    onValueChange: (String) -> Unit,
    imeAction: ImeAction,
    onImeAction: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = value,
        onValueChange = {
            onValueChange(it)
            errors[label] = null
        },
        label = { Text(label.replaceFirstChar { it.uppercaseChar() }) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        isError = errors[label] != null,
        supportingText = {
            errors[label]?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        },
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction() },
            onDone = { onImeAction() }
        )
    )
}

@Composable
fun StandardField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    imeAction: ImeAction,
    onImeAction: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction() },
            onDone = { onImeAction() }
        )
    )
}
