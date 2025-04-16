package com.example.xicor_fitness_app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.xicor_fitness_app.data.AppDataContainer
import com.example.xicor_fitness_app.data.db.entities.Appointment
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime

class AppointmentNotificationWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    private val repository = AppDataContainer(context).appointmentRepository

    override suspend fun doWork(): Result {
        val now = LocalDateTime.now()
        val oneHourLater = now.plusMinutes(60)
        val today = LocalDate.now()

        val appointments = repository.getAppointmentsFromDateStream(today).first()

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
