package com.example.xicor_fitness_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.xicor_fitness_app.data.db.AppDatabase
import com.example.xicor_fitness_app.data.db.entities.Appointment


data class Appointment(
    val client: String = "",
    val date: LocalDate = LocalDate.now(),
    val startTime: LocalTime = LocalTime.now(),
    val endTime: LocalTime = LocalTime.now(),
    val exercises: List<String> = emptyList()
)

data class CalendarUIState(
    val dateSelected: Boolean = false,
    val selectedDate: LocalDate = LocalDate.ofEpochDay(0),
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

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(CalendarUIState())
    val uiState: StateFlow<CalendarUIState> = _uiState.asStateFlow()

    private val context = application.applicationContext
    private val db = AppDatabase.getDatabase(context)

    init {
        fetchExercises()
    }

    fun fetchExercises() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val client = OkHttpClient()
                val request = Request.Builder()
                    .url("https://exercisedb.p.rapidapi.com/exercises?limit=5")
                    .get()
                    .addHeader("x-rapidapi-key", "18adb9af7bmsh83f0bbced42febep1cb226jsnb36856c6d4ef")
                    .addHeader("x-rapidapi-host", "exercisedb.p.rapidapi.com")
                    .build()

                client.newCall(request).execute().use { response ->
                    val responseBodyStr = response.peekBody(Long.MAX_VALUE).string()
                    val jsonArray = JSONArray(responseBodyStr)
                    val exerciseNames = List(jsonArray.length()) {
                        jsonArray.getJSONObject(it).getString("name")
                    }

                    _uiState.update { it.copy(availableExercises = exerciseNames) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }



    fun selectClient(client: Client) {
        _uiState.value = _uiState.value.copy(selectedClient = client)
    }

    fun toggleStartPicker(show: Boolean) {
        _uiState.value = _uiState.value.copy(showStartPicker = show)
    }

    fun toggleEndPicker(show: Boolean) {
        _uiState.value = _uiState.value.copy(showEndPicker = show)
    }

    fun updateStartTime(hour: Int, minute: Int) {
        _uiState.value = _uiState.value.copy(startTime = "%02d:%02d".format(hour, minute))
    }

    fun updateEndTime(hour: Int, minute: Int) {
        _uiState.value = _uiState.value.copy(endTime = "%02d:%02d".format(hour, minute))
    }

    fun addExercise(name: String) {
        if (!_uiState.value.exerciseList.contains(name)) {
            val updated = _uiState.value.exerciseList + name
            _uiState.value = _uiState.value.copy(exerciseList = updated)
        }
    }

    fun removeExercise(index: Int) {
        val newList = _uiState.value.exerciseList.filterIndexed { i, _ -> i != index }
        _uiState.value = _uiState.value.copy(exerciseList = newList)
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.value = _uiState.value.copy(dateSelected = true, selectedDate = date)
    }

    fun updateClientList(clients: List<Client>) {
        _uiState.value = _uiState.value.copy(clientList = clients)
    }

    fun beforeToday(): Boolean = _uiState.value.selectedDate.isBefore(LocalDate.now())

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
            date = selectedDate, // include date
            startTime = startTime,
            endTime = endTime,
            exercises = _uiState.value.exerciseList
        )
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val updatedClient = client.copy(
                    appointments = client.appointments + newAppointment
                )
                val db = AppDatabase.getDatabase(context)

                db.clientDao().updateClient(updatedClient)

                _uiState.update {
                    it.copy(
                        appointments = it.appointments + (selectedDate to getAppointments() + newAppointment),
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
        val updatedAppointments = getAppointments().filter { it != appointment }
        _uiState.update {
            it.copy(appointments = it.appointments + (currentDate to updatedAppointments))
        }
    }
}
