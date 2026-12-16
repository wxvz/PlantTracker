package com.example.planttracker.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteException
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.planttracker.MainActivity
import com.example.planttracker.PlantTrackerApplication
import com.example.planttracker.R
import com.example.planttracker.data.CareType
import com.example.planttracker.data.Plant
import com.example.planttracker.data.plantsToWater
import kotlinx.coroutines.flow.first

private const val TAG = "WateringReminder"
private const val CHANNEL_ID = "watering_reminders"

// Using the same id each day replaces yesterday's reminder instead of adding another one.
private const val NOTIFICATION_ID = 1

/** Looks for plants that need water and shows one notification with their names. */
class WateringReminderWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        return try {
            val repository = (applicationContext as PlantTrackerApplication).repository
            val plants = plantsToWater(
                plants = repository.getAllPlants().first(),
                waterings = repository.getEntriesOfType(CareType.WATER).first(),
                now = System.currentTimeMillis()
            )
            Log.d(TAG, "Plants that need water: ${plants.size}")
            if (plants.isNotEmpty()) showReminder(plants)
            Result.success()
        } catch (e: SQLiteException) {
            // The database may be busy, so WorkManager should try again a little later.
            Log.e(TAG, "Could not read the plants", e)
            Result.retry()
        }
    }

    private fun showReminder(plants: List<Plant>) {
        // From Android 13 the user has to allow notifications. They can also take that back.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.d(TAG, "Notifications are not allowed")
            return
        }
        createChannel()

        // Tapping the notification opens the app.
        val openApp = PendingIntent.getActivity(
            applicationContext,
            0,
            Intent(applicationContext, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val names = plants.joinToString { it.name }
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(applicationContext.getString(R.string.reminder_title))
            .setContentText(names)
            // Lets a long list of names be opened up and read in full.
            .setStyle(NotificationCompat.BigTextStyle().bigText(names))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
    }

    /** From Android 8 every notification needs a channel. Creating it again changes nothing. */
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                applicationContext.getString(R.string.care_reminders),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            applicationContext.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }
}
