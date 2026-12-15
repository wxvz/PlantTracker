package com.example.planttracker.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Checks that plants and care entries are saved, read, changed and deleted correctly. */
class PlantDatabaseTest {
    private lateinit var database: PlantDatabase
    private lateinit var plantDao: PlantDao
    private lateinit var careEntryDao: CareEntryDao

    private val monstera = Plant(
        id = 1,
        name = "Monstera",
        location = "Living room",
        lightNeed = LightNeed.MEDIUM,
        waterEveryDays = 7,
        dateAdded = 1000
    )

    // Each test gets a new, empty database in memory, so the real data is never touched.
    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, PlantDatabase::class.java).build()
        plantDao = database.plantDao()
        careEntryDao = database.careEntryDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    // Create and read: an added plant comes back with the same details.
    @Test
    fun insertPlant_canBeRead() = runBlocking {
        plantDao.insert(monstera)
        assertEquals(listOf(monstera), plantDao.getAllPlants().first())
    }

    // Update then delete: the new name is saved, and the deleted plant is gone.
    @Test
    fun updateAndDeletePlant_changesTheTable() = runBlocking {
        plantDao.insert(monstera)

        val renamed = monstera.copy(name = "Big monstera")
        plantDao.update(renamed)
        assertEquals("Big monstera", plantDao.getPlant(1).first()?.name)

        plantDao.delete(renamed)
        assertTrue(plantDao.getAllPlants().first().isEmpty())
    }

    // Deleting a plant also deletes its care entries.
    @Test
    fun deletePlant_removesItsCareEntries() = runBlocking {
        plantDao.insert(monstera)
        careEntryDao.insert(CareEntry(plantId = 1, type = CareType.WATER, date = 2000))
        assertEquals(1, careEntryDao.getEntriesForPlant(1).first().size)

        plantDao.delete(monstera)
        assertTrue(careEntryDao.getEntriesForPlant(1).first().isEmpty())
    }
}
