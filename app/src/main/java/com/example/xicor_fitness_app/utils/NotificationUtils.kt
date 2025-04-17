package com.example.xicor_fitness_app.utils

import android.content.Context
import androidx.work.*
import com.example.xicor_fitness_app.notifications.AppointmentNotificationWorker
import java.util.concurrent.TimeUnit

fun scheduleAppointmentNotifications(context: Context) {
    val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
        .setRequiresBatteryNotLow(true)
        .build()

    val periodicWork = PeriodicWorkRequestBuilder<AppointmentNotificationWorker>(15, TimeUnit.MINUTES)
        .setConstraints(constraints)
        .build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "appointment_notification_worker",
        ExistingPeriodicWorkPolicy.KEEP,
        periodicWork
    )

    val immediateWork = OneTimeWorkRequestBuilder<AppointmentNotificationWorker>()
        .setConstraints(constraints)
        .build()

    WorkManager.getInstance(context).enqueue(immediateWork)
}