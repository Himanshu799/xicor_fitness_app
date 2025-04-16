package com.example.xicor_fitness_app.viewmodel

import android.util.Log
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.xicor_fitness_app.data.db.entities.Appointment
import com.example.xicor_fitness_app.data.db.entities.Client
import com.example.xicor_fitness_app.repository.AppointmentRepository
import com.example.xicor_fitness_app.repository.ClientRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.time.*
import java.time.format.DateTimeFormatter

data class UIAppointment(
    val id: Int = 0,
    val client: String = "",
    val startTime: LocalTime = LocalTime.now(),
    val endTime: LocalTime = LocalTime.now(),
    val exercises: List<String> = emptyList()
)

data class CalendarUIState(
    val dateSelected: Boolean = false,
    val selectedDate: LocalDate = LocalDate.now(),
    val appointments: Map<LocalDate, List<UIAppointment>> = emptyMap(),
    val showDialog: Boolean = false,
    val selectedClient: Client? = null,
    val availableClients: List<Client> = emptyList(),
    val startTime: String = "09:00",
    val endTime: String = "10:00",
    val exercise: String = "",
    val exerciseList: List<String> = emptyList(),
    val showStartPicker: Boolean = false,
    val showEndPicker: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val appointmentToDelete: UIAppointment? = null,
    val expanded: Boolean = false,
    val exerciseExpanded: Boolean = false,
    val clientQuery: String = "",
    val availableExercises: List<String> = emptyList()
)

class CalendarViewModel(
    private val repository: AppointmentRepository,
    private val clientRepository: ClientRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUIState())
    val uiState: StateFlow<CalendarUIState> = _uiState.asStateFlow()

    private var editingAppointment: UIAppointment? = null
    private var searchJob: Job? = null

    init {
        observeClients()
    }

    private fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(dateSelected = true, selectedDate = date) }
        fetchAppointmentsForDate(date)
    }

    fun fetchAppointmentsForToday(): List<UIAppointment> {
        onDateSelected(LocalDate.now())
        return _uiState.value.appointments[LocalDate.now()] ?: emptyList()
    }

    private fun fetchAppointmentsForDate(date: LocalDate) {
        viewModelScope.launch {
            repository.getAppointmentsFromDateStream(date)
                .map { list ->
                    list.map { dbAppointment ->
                        UIAppointment(
                            id = dbAppointment.id,
                            client = dbAppointment.client,
                            startTime = dbAppointment.startTime,
                            endTime = dbAppointment.endTime,
                            exercises = dbAppointment.exercises.split(", ").filter { it.isNotBlank() }
                        )
                    }
                }
                .collect { uiAppointments ->
                    _uiState.update {
                        val updatedMap = it.appointments.toMutableMap()
                        updatedMap[date] = uiAppointments
                        it.copy(appointments = updatedMap)
                    }
                }
        }
    }

    private fun observeClients() {
        viewModelScope.launch {
            clientRepository.getClients()
                .collect { clients ->
                    _uiState.update { it.copy(availableClients = clients) }
                }
        }
    }

    private fun fetchExercises(query: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val client = OkHttpClient()

                val request = Request.Builder()
                    .url("https://exercisedb-api.vercel.app/api/v1/exercises/autocomplete?search=${URLEncoder.encode(query, "UTF-8")}")
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val responseBodyStr = response.body()?.string() ?: return@use
                        val json = JSONObject(responseBodyStr)

                        if (json.optBoolean("success", false)) {
                            val dataArray = json.getJSONArray("data")
                            val exerciseNames = List(dataArray.length()) {
                                "${dataArray.getJSONObject(it).getString("name")} : ${dataArray.getJSONObject(it).getString("exerciseId")}"
                            }

                            _uiState.update {
                                it.copy(availableExercises = exerciseNames)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }



    fun toggleExerciseExpanded(expanded: Boolean = !uiState.value.exerciseExpanded) {
        _uiState.update { it.copy(exerciseExpanded = expanded) }
    }

    fun selectExercise(exercise: String) {
        _uiState.update {
            it.copy(
                exercise = exercise,
                exerciseExpanded = false,
                availableExercises = emptyList()
            )
        }
    }

    fun exerciseChange(input: String) {
        _uiState.update {
            it.copy(
                exercise = input,
                exerciseExpanded = input.isNotBlank() // keep dropdown open while typing
            )
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500) // debounce
            if (input.length >= 2) fetchExercises(input)
            else _uiState.update { it.copy(availableExercises = emptyList()) }
        }
    }


    fun onClientQueryChange(query: String) {
        _uiState.update { it.copy(clientQuery = query, expanded = true) }
    }

    fun selectClient(client: Client) {
        _uiState.update {
            it.copy(
                selectedClient = client,
                clientQuery = client.name,
                expanded = false
            )
        }
    }

    fun beforeToday(): Boolean = _uiState.value.selectedDate.isBefore(LocalDate.now())

    fun dialogOn() = _uiState.update { it.copy(showDialog = true) }

    fun dialogOff() = _uiState.update { it.copy(showDialog = false) }

    fun addExercise() {
        val newList = _uiState.value.exerciseList + _uiState.value.exercise
        _uiState.update { it.copy(exerciseList = newList, exercise = "") }
    }

    fun removeExercise(index: Int) {
        val newList = _uiState.value.exerciseList.filterIndexed { i, _ -> i != index }
        _uiState.update { it.copy(exerciseList = newList) }
    }

    fun toggleStartPicker(show: Boolean) = _uiState.update { it.copy(showStartPicker = show) }

    fun toggleEndPicker(show: Boolean) = _uiState.update { it.copy(showEndPicker = show) }

    fun toggleExpanded(expand: Boolean = true) {
        _uiState.update { it.copy(expanded = expand) }
    }

    fun updateStartTime(hour: Int, minute: Int) {
        _uiState.update { it.copy(startTime = "%02d:%02d".format(hour, minute)) }
    }

    fun updateEndTime(hour: Int, minute: Int) {
        _uiState.update { it.copy(endTime = "%02d:%02d".format(hour, minute)) }
    }

    fun addAppointment() {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        val start = LocalTime.parse(_uiState.value.startTime, formatter)
        val end = LocalTime.parse(_uiState.value.endTime, formatter)
        val date = _uiState.value.selectedDate
        val now = LocalDateTime.now()
        val appointmentDateTime = LocalDateTime.of(date, start)

        if (appointmentDateTime.isBefore(now)) return

        val selectedClient = _uiState.value.selectedClient ?: return

        viewModelScope.launch {
            val edited = editingAppointment
            if (edited != null) {
                val updated = Appointment(
                    id = edited.id,
                    date = date,
                    client = selectedClient.name,
                    startTime = start,
                    endTime = end,
                    exercises = _uiState.value.exerciseList.joinToString(", ")
                )
                repository.updateAppointment(updated)
                editingAppointment = null
            } else {
                val newAppointment = Appointment(
                    date = date,
                    client = selectedClient.name,
                    startTime = start,
                    endTime = end,
                    exercises = _uiState.value.exerciseList.joinToString(", ")
                )
                repository.insertAppointment(newAppointment)
            }

            fetchAppointmentsForDate(date)
        }

        _uiState.update {
            it.copy(
                selectedClient = null,
                startTime = "09:00",
                endTime = "10:00",
                exercise = "",
                exerciseList = emptyList()
            )
        }
    }

    private fun removeAppointment(appointment: UIAppointment) {
        val date = _uiState.value.selectedDate
        viewModelScope.launch {
            val dbAppointments = repository.getAppointmentsFromDateStream(date).first()
            dbAppointments.find { it.id == appointment.id }?.let {
                repository.deleteAppointment(it)
                fetchAppointmentsForDate(date)
            }
        }
    }

    fun getAppointments(): List<UIAppointment> {
        return _uiState.value.appointments[_uiState.value.selectedDate] ?: emptyList()
    }

    fun onAppointmentClick(appointment: UIAppointment) {
        val now = LocalDateTime.now()
        val appointmentDateTime = LocalDateTime.of(_uiState.value.selectedDate, appointment.startTime)

        if (appointmentDateTime.isAfter(now)) {
            editingAppointment = appointment
            val selectedClient = _uiState.value.availableClients.find { it.name == appointment.client }
            _uiState.update {
                it.copy(
                    selectedClient = selectedClient,
                    startTime = appointment.startTime.toString(),
                    endTime = appointment.endTime.toString(),
                    exerciseList = appointment.exercises,
                    showDialog = true
                )
            }
        }
    }

    fun confirmDelete(appointment: UIAppointment) {
        _uiState.update {
            it.copy(
                showDialog = false,
                appointmentToDelete = appointment,
                showDeleteDialog = true
            )
        }
    }

    fun dismissDeleteDialog() {
        _uiState.update {
            it.copy(
                appointmentToDelete = null,
                showDeleteDialog = false
            )
        }
    }

    fun deleteConfirmed() {
        _uiState.value.appointmentToDelete?.let {
            removeAppointment(it)
        }
        dismissDeleteDialog()
    }

    fun isFutureAppointment(appointment: UIAppointment): Boolean {
        val appointmentDateTime = LocalDateTime.of(
            _uiState.value.selectedDate,
            appointment.startTime
        )
        return appointmentDateTime.isAfter(LocalDateTime.now())
    }

    fun onDateMillisSelected(millis: Long) {
        val selected = Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        onDateSelected(selected)
    }

    @ExperimentalMaterial3Api
    @Composable
    fun provideDatePickerState(date: LocalDate): DatePickerState {
        val millis = date.atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        return rememberDatePickerState(initialSelectedDateMillis = millis)
    }

    fun getHour(time: String) = time.take(2).toInt()
    fun getMinutes(time: String) = time.takeLast(2).toInt()
}
