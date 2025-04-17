package com.example.xicor_fitness_app.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.xicor_fitness_app.data.db.entities.Appointment
import com.example.xicor_fitness_app.data.db.entities.Client
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.xicor_fitness_app.repository.ClientRepository
import kotlinx.coroutines.withContext
import java.time.LocalDateTime


data class CalendarUIState(
    val dateSelected: Boolean = false,
    val selectedDate: LocalDate = LocalDate.now(),
    val appointments: Map<LocalDate, List<Appointment>> = emptyMap(),
    val showDialog: Boolean = false,
    val selectedClient: Client? = null,
    val clientList: List<Client> = emptyList(),
    val startTime: String = "09:00",
    val endTime: String = "10:00",
    val exerciseList: List<String> = emptyList(),
    val availableExercises: List<String> = emptyList(),
    val showStartPicker: Boolean = false,
    val showEndPicker: Boolean = false
)

class CalendarViewModel(clientRepository: ClientRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUIState())
    val uiState: StateFlow<CalendarUIState> = _uiState.asStateFlow()

    private val _clients = MutableStateFlow<List<Client>>(emptyList())
    val clients: StateFlow<List<Client>> = _clients

    private val repository = clientRepository

    init {
        fetchExercises()
        fetchClientsAndUpdateUI()
        viewModelScope.launch {
            clientRepository.getClients().collect { list ->
                _clients.value = list
            }
        }
    }

    fun fetchExercises() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val bodyParts = listOf("chest", "back", "shoulders", "upper arms", "lower legs") //

                val client = OkHttpClient()
                val exerciseNames = mutableSetOf<String>()

                for (part in bodyParts) {
                    val request = Request.Builder()
                        .url("https://exercisedb.p.rapidapi.com/exercises/bodyPart/$part?limit=5")
                        .get()
                        .addHeader("x-rapidapi-key", "7086f3dd30msh219160b6495f253p1ae983jsnd6ae27767502")
                        .addHeader("x-rapidapi-host", "exercisedb.p.rapidapi.com")
                        .build()

                    val response = client.newCall(request).execute()
                    val responseBody = response.body?.string() ?: continue

                    val jsonArray = JSONArray(responseBody)
                    for (i in 0 until jsonArray.length()) {
                        val name = jsonArray.getJSONObject(i).getString("name")
                        exerciseNames.add(name)
                    }
                }

                _uiState.update { it.copy(availableExercises = exerciseNames.shuffled().take(5)) }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    private fun fetchClientsAndUpdateUI() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val clients = clients.first()
                withContext(Dispatchers.Main) {
                    updateClientList(clients)
                    onDateSelected(LocalDate.now())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun selectClient(client: Client) {
        _uiState.update { it.copy(selectedClient = client) }
    }

    fun toggleStartPicker(show: Boolean) {
        _uiState.update { it.copy(showStartPicker = show) }
    }

    fun toggleEndPicker(show: Boolean) {
        _uiState.update { it.copy(showEndPicker = show) }
    }

    fun updateStartTime(hour: Int, minute: Int) {
        _uiState.update { it.copy(startTime = "%02d:%02d".format(hour, minute)) }
    }

    fun updateEndTime(hour: Int, minute: Int) {
        _uiState.update { it.copy(endTime = "%02d:%02d".format(hour, minute)) }
    }

    fun addExercise(name: String) {
        if (!uiState.value.exerciseList.contains(name)) {
            _uiState.update { it.copy(exerciseList = it.exerciseList + name) }
        }
    }

    fun removeExercise(index: Int) {
        val newList = _uiState.value.exerciseList.filterIndexed { i, _ -> i != index }
        _uiState.update { it.copy(exerciseList = newList) }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(dateSelected = true, selectedDate = date) }
        loadAppointmentsForDate(date)
    }

    fun updateClientList(clients: List<Client>) {
        _uiState.update { it.copy(clientList = clients) }
        loadAppointmentsForDate(_uiState.value.selectedDate)
    }

    fun loadAppointmentsForDate(date: LocalDate) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val clients: List<Client> = clients.first()

                // 💡 Specify the type for both lambdas explicitly
                val allAppointments: List<Appointment> = clients.flatMap { client: Client ->
                    client.appointments
                }

                val appointments: List<Appointment> = allAppointments.filter { appointment: Appointment ->
                    appointment.date == date
                }
                val appointmentsForDate = allAppointments.filter { it.date == date }

                withContext(Dispatchers.Main) {
                    _uiState.update { currentState ->
                        currentState.copy(
                            appointments = currentState.appointments.toMutableMap().apply {
                                put(date, appointmentsForDate)
                            }
                        )
                    }
                }


            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun beforeToday(): Boolean = _uiState.value.selectedDate.isBefore(LocalDate.now())
    fun beforeNow(): Boolean {
        return try {
            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            val selectedTime = LocalTime.parse(_uiState.value.startTime, formatter)
            val selectedDateTime = _uiState.value.selectedDate.atTime(selectedTime)
            selectedDateTime.isBefore(LocalDateTime.now())
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }


    fun dialogOn() = _uiState.update { it.copy(showDialog = true) }
    fun dialogOff() = _uiState.update { it.copy(showDialog = false) }

    fun getHour(time: String) = time.take(2).toInt()
    fun getMinutes(time: String) = time.takeLast(2).toInt()

    fun addAppointment() {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        val startTime = LocalTime.parse(_uiState.value.startTime, formatter)
        val endTime = LocalTime.parse(_uiState.value.endTime, formatter)
        val client = _uiState.value.selectedClient ?: return
        val selectedDate = _uiState.value.selectedDate


        val newAppointment = Appointment(
            client = client.name,
            date = selectedDate,
            startTime = startTime,
            endTime = endTime,
            exercises = _uiState.value.exerciseList
        )

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val updatedClient = client.copy(appointments = client.appointments + newAppointment)
                viewModelScope.launch {
                    repository.updateClient(updatedClient)
                }

                Log.d("CalendarVM", "New appointment saved for client: ${client.name}")
                Log.d("CalendarVM", "Appointment details: $newAppointment")

                val allClients = clients.first()
                for (c in allClients) {
                    Log.d("CalendarVM", "Client: ${c.name}, ID: ${c.id}")
                    c.appointments.forEachIndexed { index, appt ->
                        Log.d("CalendarVM", "  Appointment #$index: $appt")
                    }
                }

                loadAppointmentsForDate(selectedDate)

                _uiState.update {
                    it.copy(
                        selectedClient = null,
                        startTime = "09:00",
                        endTime = "10:00",
                        exerciseList = emptyList()
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getAppointments(): List<Appointment> {
        return _uiState.value.appointments[_uiState.value.selectedDate] ?: emptyList()
    }

    fun removeAppointment(appointment: Appointment) {
        val currentDate = _uiState.value.selectedDate
        val client = _uiState.value.clientList.find { it.name == appointment.client }

        if (client != null) {
            val updatedAppointments = client.appointments.filter { it != appointment }
            val updatedClient = client.copy(appointments = updatedAppointments)

            viewModelScope.launch(Dispatchers.IO) {
                try {
                    repository.updateClient(updatedClient)
                    loadAppointmentsForDate(currentDate)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

}
