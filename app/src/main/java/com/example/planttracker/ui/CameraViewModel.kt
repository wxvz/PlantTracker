package com.example.planttracker.ui

import android.graphics.Bitmap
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
import com.example.planttracker.data.photosFolder
import com.example.planttracker.data.savePhoto
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the camera screen shows. */
data class CameraUiState(
    // True from the moment Capture is tapped until the photo is saved.
    val isSaving: Boolean = false,
    val hasFailed: Boolean = false,
    // Becomes true once the photo is saved, so the screen knows it can close.
    val isSaved: Boolean = false
)

/** Saves a photo of one plant, and adds it to the plant's care log. */
class CameraViewModel(
    private val repository: PlantRepository,
    private val folder: File,
    private val plantId: Int
) : ViewModel() {
    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun onCaptureStarted() {
        _uiState.update { it.copy(isSaving = true, hasFailed = false) }
    }

    fun onCaptureFailed() {
        _uiState.update { it.copy(isSaving = false, hasFailed = true) }
    }

    fun onPhotoTaken(photo: Bitmap, rotation: Int) {
        viewModelScope.launch {
            try {
                // Saving a file is slow, so it happens away from the main thread.
                val path = withContext(Dispatchers.IO) { savePhoto(photo, rotation, folder) }
                repository.insertEntry(
                    CareEntry(
                        plantId = plantId,
                        type = CareType.PHOTO,
                        date = System.currentTimeMillis(),
                        photoPath = path
                    )
                )
                _uiState.update { it.copy(isSaved = true) }
            } catch (e: IOException) {
                // For example, when the phone is full.
                onCaptureFailed()
            }
        }
    }

    companion object {
        /** Tells Android how to create this ViewModel for one plant. */
        fun factory(plantId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as PlantTrackerApplication
                CameraViewModel(
                    application.repository,
                    photosFolder(application.filesDir),
                    plantId
                )
            }
        }
    }
}
