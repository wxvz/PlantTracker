package com.example.planttracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.planttracker.PlantTrackerApplication
import com.example.planttracker.data.CareType
import com.example.planttracker.data.Plant
import com.example.planttracker.data.PlantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the plant list shows. Both values are null until the database has answered. */
data class PlantListUiState(
    val plants: List<Plant>? = null,
    // The last time each plant was watered. The key is the plant's id.
    val lastWatered: Map<Int, Long>? = null
)

/** Keeps the plant list up to date with the database. */
class PlantListViewModel(private val repository: PlantRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PlantListUiState())
    val uiState: StateFlow<PlantListUiState> = _uiState.asStateFlow()

    init {
        // Runs again every time a plant is added, changed or deleted.
        viewModelScope.launch {
            repository.getAllPlants().collect { plants ->
                _uiState.update { it.copy(plants = plants) }
            }
        }
        // Runs again every time a watering is logged, changed or deleted.
        viewModelScope.launch {
            repository.getEntriesOfType(CareType.WATER).collect { waterings ->
                // The entries are newest first, so the first one for each plant is the latest.
                val lastWatered = waterings
                    .groupBy { it.plantId }
                    .mapValues { (_, entries) -> entries.first().date }
                _uiState.update { it.copy(lastWatered = lastWatered) }
            }
        }
    }

    companion object {
        /** Tells Android how to create this ViewModel, because it needs the repository. */
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as PlantTrackerApplication
                PlantListViewModel(application.repository)
            }
        }
    }
}
