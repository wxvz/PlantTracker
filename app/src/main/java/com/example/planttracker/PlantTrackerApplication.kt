package com.example.planttracker

import android.app.Application
import com.example.planttracker.data.PlantDatabase
import com.example.planttracker.data.PlantRepository

/** Runs for as long as the app does, and holds the one repository that the ViewModels share. */
class PlantTrackerApplication : Application() {
    // lazy means the database is only opened the first time it is needed.
    val repository: PlantRepository by lazy {
        val database = PlantDatabase.getDatabase(this)
        PlantRepository(database.plantDao(), database.careEntryDao())
    }
}
