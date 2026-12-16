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
import com.example.planttracker.data.PlantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the care log shows. entries is null until the database has answered. */
data class CareLogUiState(
    val entries: List<CareEntry>? = null,
    // The entry open in the add or edit dialog. Null means the dialog is closed.
    val openEntry: CareEntry? = null,
    // The entry the user asked to delete. Null means nothing is being deleted.
    val entryToDelete: CareEntry? = null
)

/** Holds one plant's care log, and adds, changes and deletes its entries. */
class CareLogViewModel(
    private val repository: PlantRepository,
    private val plantId: Int
) : ViewModel() {
    private val _uiState = MutableStateFlow(CareLogUiState())
    val uiState: StateFlow<CareLogUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getEntriesForPlant(plantId).collect { entries ->
                _uiState.update { it.copy(entries = entries) }
            }
        }
    }

    /** Opens the dialog with a new entry. Its id stays 0 until Room saves it. */
    fun addEntry() {
        val newEntry = CareEntry(
            plantId = plantId,
            type = CareType.WATER,
            date = System.currentTimeMillis()
        )
        _uiState.update { it.copy(openEntry = newEntry) }
    }

    fun editEntry(entry: CareEntry) {
        _uiState.update { it.copy(openEntry = entry) }
    }

    fun onTypeChanged(type: CareType) {
        _uiState.update { it.copy(openEntry = it.openEntry?.copy(type = type)) }
    }

    fun onNoteChanged(note: String) {
        _uiState.update { it.copy(openEntry = it.openEntry?.copy(note = note)) }
    }

    fun closeEntry() {
        _uiState.update { it.copy(openEntry = null) }
    }

    /** Saves the entry in the dialog and closes it. */
    fun saveEntry() {
        val openEntry = _uiState.value.openEntry ?: return
        val entry = openEntry.copy(note = openEntry.note.trim())
        closeEntry()
        viewModelScope.launch {
            if (entry.id == 0) {
                repository.insertEntry(entry)
            } else {
                repository.updateEntry(entry)
            }
        }
    }

    fun askToDelete(entry: CareEntry) {
        _uiState.update { it.copy(entryToDelete = entry) }
    }

    fun cancelDelete() {
        _uiState.update { it.copy(entryToDelete = null) }
    }

    fun confirmDelete() {
        val entry = _uiState.value.entryToDelete ?: return
        cancelDelete()
        viewModelScope.launch { repository.deleteEntry(entry) }
    }

    companion object {
        /** Tells Android how to create this ViewModel for one plant. */
        fun factory(plantId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as PlantTrackerApplication
                CareLogViewModel(application.repository, plantId)
            }
        }
    }
}
