package com.hairdensity.tracker.presentation.screen.skin

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hairdensity.tracker.data.local.storage.PhotoStorageManager
import com.hairdensity.tracker.domain.usecase.AnalyzeSkinUseCase
import com.hairdensity.tracker.domain.usecase.GetUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SkinCameraUiState(
    val isCapturing: Boolean = false,
    val isAnalyzing: Boolean = false,
    val isSaved: Boolean = false,
    val flashEnabled: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SkinCameraViewModel @Inject constructor(
    private val photoStorageManager: PhotoStorageManager,
    private val analyzeSkinUseCase: AnalyzeSkinUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SkinCameraUiState())
    val uiState: StateFlow<SkinCameraUiState> = _uiState.asStateFlow()

    fun toggleFlash() {
        _uiState.update { it.copy(flashEnabled = !it.flashEnabled) }
    }

    fun onPhotoCaptured(bitmap: Bitmap, onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCapturing = true, isAnalyzing = true, error = null) }

            try {
                val path = photoStorageManager.savePhoto(bitmap)

                val profile = getUserProfileUseCase.once()
                    ?: throw Exception("No active profile")

                analyzeSkinUseCase(profile.id, path)

                _uiState.update { it.copy(isCapturing = false, isAnalyzing = false, isSaved = true) }
                onComplete()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isCapturing = false, isAnalyzing = false, error = e.message)
                }
            }
        }
    }
}
