package com.example.planttracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Reads and writes the "care_entries" table. */
@Dao
interface CareEntryDao {
    // Room writes the SQL for these three. They are suspend functions so they run off the main thread.
    @Insert
    suspend fun insert(entry: CareEntry)

    @Update
    suspend fun update(entry: CareEntry)

    @Delete
    suspend fun delete(entry: CareEntry)

    /** The care history of one plant, newest first. */
    @Query("SELECT * FROM care_entries WHERE plantId = :plantId ORDER BY date DESC")
    fun getEntriesForPlant(plantId: Int): Flow<List<CareEntry>>

    /** Every entry of one type, newest first. The plant list uses this to find the last watering. */
    @Query("SELECT * FROM care_entries WHERE type = :type ORDER BY date DESC")
    fun getEntriesOfType(type: CareType): Flow<List<CareEntry>>
}
