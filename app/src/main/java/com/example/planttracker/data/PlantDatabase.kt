package com.example.planttracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** The app's database. Room writes the code for it when the project is built. */
@Database(entities = [Plant::class, CareEntry::class], version = 1, exportSchema = false)
abstract class PlantDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao
    abstract fun careEntryDao(): CareEntryDao

    companion object {
        // Volatile makes sure every thread sees the latest value.
        @Volatile
        private var instance: PlantDatabase? = null

        /** Returns the one shared database, creating it the first time it is needed. */
        fun getDatabase(context: Context): PlantDatabase {
            // synchronized stops two threads from creating the database at once.
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlantDatabase::class.java,
                    "plant_database"
                ).build().also { instance = it }
            }
        }
    }
}
