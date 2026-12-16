package com.example.planttracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.planttracker.PlantTrackerApplication
import com.example.planttracker.data.LightNeed
import com.example.planttracker.data.Plant
import com.example.planttracker.data.PlantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The longest gap between waterings that the form accepts. */
const val MAX_WATER_DAYS = 365

/** What the form shows. The number of days is text because that is what the user types. */
data class PlantFormUiState(
    val name: String = "",
    val location: String = "",
    val lightNeed: LightNeed = LightNeed.MEDIUM,
    val waterEveryDays: String = "7",
    val isNameWrong: Boolean = false,
    val isLocationWrong: Boolean = false,
    val isWaterEveryDaysWrong: Boolean = false,
    // Becomes true once the plant is in the database, so the screen knows it can close.
    val isSaved: Boolean = false
)

/** Holds what the user types in the form, checks it, and saves the plant. */
class PlantFormViewModel(
    private val repository: PlantRepository,
    private val plantId: Int
) : ViewModel() {
    private val _uiState = MutableStateFlow(PlantFormUiState())
    val uiState: StateFlow<PlantFormUiState> = _uiState.asStateFlow()

    // The plant being edited. Stays null when the plant is new.
    private var existingPlant: Plant? = null

    // Stops a quick double tap on Save from adding the plant twice.
    private var isSaving = false

    init {
        if (plantId != NEW_PLANT_ID) {
            loadPlant()
        }
    }

    /** Fills in the form with the plant that is being edited. */
    private fun loadPlant() {
        viewModelScope.launch {
            val plant = repository.getPlant(plantId).first() ?: return@launch
            existingPlant = plant
            _uiState.update {
                it.copy(
                    name = plant.name,
                    location = plant.location,
                    lightNeed = plant.lightNeed,
                    waterEveryDays = plant.waterEveryDays.toString()
                )
            }
        }
    }

    // Typing in a field also clears its error message.
    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name, isNameWrong = false) }
    }

    fun onLocationChanged(location: String) {
        _uiState.update { it.copy(location = location, isLocationWrong = false) }
    }

    fun onLightNeedChanged(lightNeed: LightNeed) {
        _uiState.update { it.copy(lightNeed = lightNeed) }
    }

    fun onWaterEveryDaysChanged(days: String) {
        _uiState.update { it.copy(waterEveryDays = days, isWaterEveryDaysWrong = false) }
    }

    /** Saves the plant if every field is filled in correctly. Otherwise shows what is wrong. */
    fun save() {
        val state = _uiState.value
        // toIntOrNull gives null when the text is not a whole number.
        val days = state.waterEveryDays.trim().toIntOrNull()
        val isNameWrong = state.name.isBlank()
        val isLocationWrong = state.location.isBlank()
        val isWaterEveryDaysWrong = days == null || days !in 1..MAX_WATER_DAYS

        _uiState.update {
            it.copy(
                isNameWrong = isNameWrong,
                isLocationWrong = isLocationWrong,
                isWaterEveryDaysWrong = isWaterEveryDaysWrong
            )
        }
        if (isNameWrong || isLocationWrong || days == null || isWaterEveryDaysWrong) return
        if (isSaving) return
        isSaving = true

        viewModelScope.launch {
            val plant = Plant(
                id = plantId,
                name = state.name.trim(),
                location = state.location.trim(),
                lightNeed = state.lightNeed,
                waterEveryDays = days,
                // Editing a plant must not change the day it was added.
                dateAdded = existingPlant?.dateAdded ?: System.currentTimeMillis()
            )
            if (plantId == NEW_PLANT_ID) {
                repository.insertPlant(plant)
            } else {
                repository.updatePlant(plant)
            }
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    companion object {
        /** Tells Android how to create this ViewModel for one plant. */
        fun factory(plantId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as PlantTrackerApplication
                PlantFormViewModel(application.repository, plantId)
            }
        }
    }
}
