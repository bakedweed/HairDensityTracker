package com.hairdensity.tracker.presentation.screen.camera

import android.graphics.Bitmap
import android.graphics.RectF
import androidx.lifecycle.ViewModel
import com.hairdensity.tracker.data.local.storage.PhotoStorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class CameraUiState(
    val isCapturing: Boolean = false,
    val flashEnabled: Boolean = false,
    val ovalBounds: RectF = RectF(),
    val capturedPhotoPath: String? = null,
    val error: String? = null
)

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val photoStorageManager: PhotoStorageManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun toggleFlash() {
        _uiState.update { it.copy(flashEnabled = !it.flashEnabled) }
    }

    fun updateOvalBounds(bounds: RectF) {
        _uiState.update { it.copy(ovalBounds = bounds) }
    }

    fun onPhotoCaptured(bitmap: Bitmap): String? {
        return try {
            _uiState.update { it.copy(isCapturing = true) }
            val path = photoStorageManager.savePhoto(bitmap)
            _uiState.update { it.copy(isCapturing = false, capturedPhotoPath = path) }
            path
        } catch (e: Exception) {
            _uiState.update { it.copy(isCapturing = false, error = e.message) }
            null
        }
    }
}
