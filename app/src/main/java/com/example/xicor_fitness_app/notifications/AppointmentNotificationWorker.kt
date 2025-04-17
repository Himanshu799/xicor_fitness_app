package com.example.xicor_fitness_app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.xicor_fitness_app.data.db.entities.Appointment
import com.example.xicor_fitness_app.repository.ClientRepository
import com.example.xicor_fitness_app.data.db.AppDatabase
import java.time.LocalDate
import java.time.LocalDateTime
import com.example.xicor_fitness_app.data.db.prefrences.SettingsDataStore
import kotlinx.coroutines.flow.first
import android.util.Log
import androidx.annotation.RequiresPermission
import com.example.xicor_fitness_app.R

class AppointmentNotificationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val repository: ClientRepository by lazy {
        val database = AppDatabase.getDatabase(appContext)
        ClientRepository(database.clientDao())
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override suspend fun doWork(): Result {
        val now = LocalDateTime.now()
        val oneHourLater = now.plusMinutes(60)
        val today = LocalDate.now()

        val settings = SettingsDataStore(applicationContext)
        val notificationsEnabled = settings.notifications.first()

        if (!notificationsEnabled) {
            Log.d("Worker", "Notifications are OFF, skipping notification...")
            return Result.success()
        }

        val appointments = repository.getTodaysAppointments()

        val upcoming = appointments.firstOrNull { appointment ->
            val start = LocalDateTime.of(today, appointment.startTime)
            start.isAfter(now) && start.isBefore(oneHourLater)
        }

        if (upcoming != null) {
            sendNotification(upcoming)
        }

        return Result.success()
    }

    private fun sendNotification(appointment: Appointment) {
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "appointment_channel"

        val channel = NotificationChannel(
            channelId,
            "Appointments",
            NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle("Upcoming Appointment")
            .setContentText("Client: ${appointment.client} at ${appointment.startTime}")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(1, notification)
    }
}
