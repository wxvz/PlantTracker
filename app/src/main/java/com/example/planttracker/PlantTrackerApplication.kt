package com.example.planttracker

import android.app.Application
import com.example.planttracker.data.PlantDatabase
import com.example.planttracker.data.PlantRepository
import com.example.planttracker.data.UserSettings
import com.example.planttracker.work.schedulePhotoCleanup

/** Runs for as long as the app does, and holds the repository and settings that are shared. */
class PlantTrackerApplication : Application() {
    // lazy means the database is only opened the first time it is needed.
    val repository: PlantRepository by lazy {
        val database = PlantDatabase.getDatabase(this)
        PlantRepository(database.plantDao(), database.careEntryDao())
    }

    val settings: UserSettings by lazy { UserSettings(this) }

    override fun onCreate() {
        super.onCreate()
        // Safe to call every time the app starts, because work that is already planned is kept.
        schedulePhotoCleanup(this)
    }
}
