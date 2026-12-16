package com.example.planttracker

import com.example.planttracker.data.CareEntry
import com.example.planttracker.data.CareEntryDao
import com.example.planttracker.data.CareType
import com.example.planttracker.data.Plant
import com.example.planttracker.data.PlantDao
import com.example.planttracker.data.PlantRepository
import com.example.planttracker.ui.NEW_PLANT_ID
import com.example.planttracker.ui.PlantFormViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks that the form finds mistakes before anything is saved. */
class PlantFormViewModelTest {
    private val repository = PlantRepository(EmptyPlantDao(), EmptyCareEntryDao())
    private val viewModel = PlantFormViewModel(repository, NEW_PLANT_ID)

    // Saving an untouched form should mark the name and location as missing.
    @Test
    fun save_withEmptyFields_showsErrors() {
        viewModel.save()

        val state = viewModel.uiState.value
        assertTrue(state.isNameWrong)
        assertTrue(state.isLocationWrong)
        assertFalse(state.isSaved)
    }
}

/** Stands in for the plants table. These tests never save, so it does nothing. */
private class EmptyPlantDao : PlantDao {
    override suspend fun insert(plant: Plant) {}
    override suspend fun update(plant: Plant) {}
    override suspend fun delete(plant: Plant) {}
    override fun getAllPlants(): Flow<List<Plant>> = flowOf(emptyList())
    override fun getPlant(id: Int): Flow<Plant?> = flowOf(null)
}

/** Stands in for the care entries table. */
private class EmptyCareEntryDao : CareEntryDao {
    override suspend fun insert(entry: CareEntry) {}
    override suspend fun update(entry: CareEntry) {}
    override suspend fun delete(entry: CareEntry) {}
    override fun getEntriesForPlant(plantId: Int): Flow<List<CareEntry>> = flowOf(emptyList())
    override fun getEntriesOfType(type: CareType): Flow<List<CareEntry>> = flowOf(emptyList())
}
