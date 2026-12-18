package com.example.planttracker.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

private const val REMINDER_WORK = "watering_reminder"
private const val CLEANUP_WORK = "photo_cleanup"

// The daily reminder comes at about 9 in the morning.
private const val REMINDER_HOUR = 9

/** Starts the daily check, and also checks once now so the user sees that it works. */
fun startReminders(context: Context) {
    val workManager = WorkManager.getInstance(context)

    val delay = millisUntilHour(REMINDER_HOUR, System.currentTimeMillis())
    val dailyCheck = PeriodicWorkRequestBuilder<WateringReminderWorker>(1, TimeUnit.DAYS)
        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
        .build()
    // KEEP means that turning it on twice does not give two reminders a day.
    workManager.enqueueUniquePeriodicWork(
        REMINDER_WORK,
        ExistingPeriodicWorkPolicy.KEEP,
        dailyCheck
    )

    workManager.enqueue(OneTimeWorkRequestBuilder<WateringReminderWorker>().build())
}

/** Cancels the daily check when the user turns reminders off. */
fun stopReminders(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork(REMINDER_WORK)
}

/** Deletes unused photos once a week. Nobody is waiting for it, so it can wait for a charger. */
fun schedulePhotoCleanup(context: Context) {
    val constraints = Constraints.Builder()
        .setRequiresCharging(true)
        .build()
    val weeklyCleanup = PeriodicWorkRequestBuilder<PhotoCleanupWorker>(7, TimeUnit.DAYS)
        .setConstraints(constraints)
        .build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        CLEANUP_WORK,
        ExistingPeriodicWorkPolicy.KEEP,
        weeklyCleanup
    )
}

/** How long it is until the clock next shows this hour, today or tomorrow. */
fun millisUntilHour(hour: Int, now: Long): Long {
    val next = Calendar.getInstance().apply {
        timeInMillis = now
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    if (next.timeInMillis <= now) next.add(Calendar.DAY_OF_MONTH, 1)
    return next.timeInMillis - now
}
