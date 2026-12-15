package com.example.planttracker.data

import kotlinx.coroutines.flow.Flow

/** The one place the rest of the app goes to for data, so screens never use the DAOs directly. */
class PlantRepository(
    private val plantDao: PlantDao,
    private val careEntryDao: CareEntryDao
) {
    // Plants
    fun getAllPlants(): Flow<List<Plant>> = plantDao.getAllPlants()
    fun getPlant(id: Int): Flow<Plant?> = plantDao.getPlant(id)
    suspend fun insertPlant(plant: Plant) = plantDao.insert(plant)
    suspend fun updatePlant(plant: Plant) = plantDao.update(plant)
    suspend fun deletePlant(plant: Plant) = plantDao.delete(plant)

    // Care entries
    fun getEntriesForPlant(plantId: Int): Flow<List<CareEntry>> =
        careEntryDao.getEntriesForPlant(plantId)

    fun getEntriesOfType(type: CareType): Flow<List<CareEntry>> =
        careEntryDao.getEntriesOfType(type)

    suspend fun insertEntry(entry: CareEntry) = careEntryDao.insert(entry)
    suspend fun updateEntry(entry: CareEntry) = careEntryDao.update(entry)
    suspend fun deleteEntry(entry: CareEntry) = careEntryDao.delete(entry)
}
