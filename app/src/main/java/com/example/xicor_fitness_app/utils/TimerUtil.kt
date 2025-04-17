package com.example.xicor_fitness_app.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import com.example.xicor_fitness_app.R
import kotlin.random.Random

fun notifyWorkoutFinished(context: Context, exerciseName: String, durationInSeconds: Int) {
    showNotification(context, exerciseName, durationInSeconds)
}

private fun showNotification(context: Context, exerciseName: String, durationInSeconds: Int) {
    val channelId = "exercise_timer_channel"
    val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    // Only create the channel once (API 26+)
    val channel = NotificationChannel(
        channelId,
        "Exercise Timer",
        NotificationManager.IMPORTANCE_HIGH
    )
    notificationManager.createNotificationChannel(channel)

    val formattedTime = formatTime(durationInSeconds)

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle("Exercise Complete: $exerciseName")
        .setContentText("Duration: $formattedTime")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(Random.nextInt(), notification)
}

@RequiresPermission(Manifest.permission.VIBRATE)
fun vibrate(context: Context) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
}

fun formatTime(seconds: Int): String {
    return when {
        seconds < 60 -> "${seconds}s"
        seconds < 3600 -> "${seconds / 60}m ${seconds % 60}s"
        else -> "${seconds / 3600}h ${(seconds % 3600) / 60}m"
    }
}
