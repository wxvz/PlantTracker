package com.example.planttracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Reads and writes the "plants" table. */
@Dao
interface PlantDao {
    // Room writes the SQL for these three. They are suspend functions so they run off the main thread.
    @Insert
    suspend fun insert(plant: Plant)

    @Update
    suspend fun update(plant: Plant)

    @Delete
    suspend fun delete(plant: Plant)

    /** All plants in name order. The Flow sends a new list whenever the table changes. */
    @Query("SELECT * FROM plants ORDER BY name ASC")
    fun getAllPlants(): Flow<List<Plant>>

    /** One plant, or null if it has been deleted. */
    @Query("SELECT * FROM plants WHERE id = :id")
    fun getPlant(id: Int): Flow<Plant?>
}
