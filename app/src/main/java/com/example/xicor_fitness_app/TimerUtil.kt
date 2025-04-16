package com.example.xicor_fitness_app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import kotlin.random.Random

//@RequiresPermission(Manifest.permission.VIBRATE)
fun startTimerNotification(
    context: Context,
    durationInSeconds: Int,
    title: String,
    message: String
) {
    val handler = Handler(Looper.getMainLooper())
    handler.postDelayed({
        vibrate(context)
        showNotification(context, title, message)
    }, durationInSeconds * 1000L)
}

private fun showNotification(context: Context, title: String, message: String) {
    val channelId = "exercise_timer_channel"
    val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    // Create channel if needed (API 26+)
    val channel = NotificationChannel(
        channelId,
        "Exercise Timer",
        NotificationManager.IMPORTANCE_HIGH
    )
    notificationManager.createNotificationChannel(channel)

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(title)
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(Random.nextInt(), notification)
}

//@RequiresPermission(Manifest.permission.VIBRATE)
private fun vibrate(context: Context) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    vibrator.vibrate(
        VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE)
    )
}