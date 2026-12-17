package com.example.planttracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.planttracker.PlantTrackerApplication
import com.example.planttracker.data.CareEntry
import com.example.planttracker.data.CareType
import com.example.planttracker.data.Plant
import com.example.planttracker.data.PlantRepository
import com.example.planttracker.data.isSameDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the plant page shows. plant and entries are null until the database has answered. */
data class PlantDetailUiState(
    val plant: Plant? = null,
    val entries: List<CareEntry>? = null,
    // Becomes true once the plant is gone, so the screen knows it can close.
    val isDeleted: Boolean = false
) {
    /** When the plant was last watered, or null if it never was. */
    val lastWatered: Long?
        // The entries are newest first, so the first watering is the latest.
        get() = entries?.firstOrNull { it.type == CareType.WATER }?.date

    val isWateredToday: Boolean
        get() = lastWatered?.let { isSameDay(it, System.currentTimeMillis()) } ?: false

    /** The entries that have a photo, newest first. */
    val photos: List<CareEntry>
        get() = entries.orEmpty().filter { it.photoPath != null }
}

/** Keeps one plant's page up to date, and handles watering and deleting it. */
class PlantDetailViewModel(
    private val repository: PlantRepository,
    private val plantId: Int
) : ViewModel() {
    private val _uiState = MutableStateFlow(PlantDetailUiState())
    val uiState: StateFlow<PlantDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getPlant(plantId).collect { plant ->
                _uiState.update { it.copy(plant = plant) }
            }
        }
        viewModelScope.launch {
            repository.getEntriesForPlant(plantId).collect { entries ->
                _uiState.update { it.copy(entries = entries) }
            }
        }
    }

    /** Logs a watering for now. Does nothing if the plant was already watered today. */
    fun markWatered() {
        val state = _uiState.value
        if (state.entries == null || state.isWateredToday) return
        viewModelScope.launch {
            repository.insertEntry(
                CareEntry(
                    plantId = plantId,
                    type = CareType.WATER,
                    date = System.currentTimeMillis()
                )
            )
        }
    }

    /** Deletes the plant. Room deletes its care entries with it. */
    fun deletePlant() {
        val plant = _uiState.value.plant ?: return
        viewModelScope.launch {
            repository.deletePlant(plant)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }

    companion object {
        /** Tells Android how to create this ViewModel for one plant. */
        fun factory(plantId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as PlantTrackerApplication
                PlantDetailViewModel(application.repository, plantId)
            }
        }
    }
}
