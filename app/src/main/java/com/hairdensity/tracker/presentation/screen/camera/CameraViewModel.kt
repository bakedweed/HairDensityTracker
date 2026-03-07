package com.hairdensity.tracker.presentation.screen.camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.RectF
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hairdensity.tracker.data.local.storage.PhotoStorageManager
import com.hairdensity.tracker.domain.model.AnalysisResult
import com.hairdensity.tracker.domain.model.HairColor
import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.model.PhotoAngle
import com.hairdensity.tracker.domain.usecase.AnalyzeImageUseCase
import com.hairdensity.tracker.domain.usecase.CreateSessionUseCase
import com.hairdensity.tracker.domain.usecase.GetUserProfileUseCase
import com.hairdensity.tracker.domain.usecase.SaveMeasurementUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

data class CapturedAngleResult(
    val photoPath: String,
    val analysisResult: AnalysisResult
)

enum class CameraStage {
    SELECTING_ANGLES,
    CAPTURING,
    SAVING
}

data class CameraUiState(
    val stage: CameraStage = CameraStage.SELECTING_ANGLES,
    val selectedAngles: Set<PhotoAngle> = setOf(PhotoAngle.CROWN),
    val currentAngleIndex: Int = 0,
    val capturedResults: Map<PhotoAngle, CapturedAngleResult> = emptyMap(),
    val isCapturing: Boolean = false,
    val isAnalyzing: Boolean = false,
    val flashEnabled: Boolean = false,
    val error: String? = null
) {
    val currentAngle: PhotoAngle?
        get() = anglesOrdered.getOrNull(currentAngleIndex)

    val anglesOrdered: List<PhotoAngle>
        get() = selectedAngles.toList().sortedBy { it.ordinal }

    val captureProgress: String
        get() = "${currentAngleIndex + 1} of ${selectedAngles.size}"

    val isLastAngle: Boolean
        get() = currentAngleIndex >= selectedAngles.size - 1

    val allCaptured: Boolean
        get() = capturedResults.size == selectedAngles.size
}

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val photoStorageManager: PhotoStorageManager,
    private val analyzeImageUseCase: AnalyzeImageUseCase,
    private val createSessionUseCase: CreateSessionUseCase,
    private val saveMeasurementUseCase: SaveMeasurementUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun toggleAngle(angle: PhotoAngle) {
        if (angle == PhotoAngle.CROWN) return
        _uiState.update {
            val newAngles = if (it.selectedAngles.contains(angle)) {
                it.selectedAngles - angle
            } else {
                it.selectedAngles + angle
            }
            it.copy(selectedAngles = newAngles)
        }
    }

    fun startCapture() {
        _uiState.update {
            it.copy(
                stage = CameraStage.CAPTURING,
                currentAngleIndex = 0,
                capturedResults = emptyMap()
            )
        }
    }

    fun toggleFlash() {
        _uiState.update { it.copy(flashEnabled = !it.flashEnabled) }
    }

    fun onPhotoCaptured(bitmap: Bitmap) {
        val currentAngle = _uiState.value.currentAngle ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isCapturing = true, isAnalyzing = true, error = null) }

            try {
                val path = photoStorageManager.savePhoto(bitmap)

                val profile = getUserProfileUseCase.once()
                val hairColor = profile?.hairColor ?: HairColor.BLACK

                val analysisBitmap = BitmapFactory.decodeFile(path)
                    ?: throw Exception("Failed to load saved photo")

                val ovalRect = RectF(
                    analysisBitmap.width * 0.15f,
                    analysisBitmap.height * 0.275f,
                    analysisBitmap.width * 0.85f,
                    analysisBitmap.height * 0.725f
                )

                val result = analyzeImageUseCase(analysisBitmap, ovalRect, hairColor)
                analysisBitmap.recycle()

                val capturedResult = CapturedAngleResult(path, result)

                _uiState.update {
                    val newResults = it.capturedResults + (currentAngle to capturedResult)
                    it.copy(
                        isCapturing = false,
                        isAnalyzing = false,
                        capturedResults = newResults
                    )
                }

                // Auto-advance to next angle
                if (!_uiState.value.isLastAngle) {
                    _uiState.update { it.copy(currentAngleIndex = it.currentAngleIndex + 1) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isCapturing = false, isAnalyzing = false, error = e.message)
                }
            }
        }
    }

    fun skipCurrentAngle() {
        if (!_uiState.value.isLastAngle) {
            _uiState.update { it.copy(currentAngleIndex = it.currentAngleIndex + 1) }
        }
    }

    fun saveSession(onComplete: (Long) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(stage = CameraStage.SAVING) }

            try {
                val profile = getUserProfileUseCase.once()
                    ?: throw Exception("No active profile")

                val sessionId = createSessionUseCase(profile.id)
                val now = Instant.now()

                for ((angle, capturedResult) in _uiState.value.capturedResults) {
                    val measurement = Measurement(
                        profileId = profile.id,
                        sessionId = sessionId,
                        photoAngle = angle,
                        photoPath = capturedResult.photoPath,
                        densityPercentage = capturedResult.analysisResult.densityPercentage,
                        hairPixels = capturedResult.analysisResult.hairPixelCount,
                        totalPixels = capturedResult.analysisResult.totalPixelCount,
                        confidence = capturedResult.analysisResult.confidence,
                        timestamp = now
                    )
                    saveMeasurementUseCase(measurement)
                }

                onComplete(sessionId)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(stage = CameraStage.CAPTURING, error = e.message)
                }
            }
        }
    }

    fun backToAngleSelection() {
        _uiState.update {
            it.copy(
                stage = CameraStage.SELECTING_ANGLES,
                currentAngleIndex = 0,
                capturedResults = emptyMap()
            )
        }
    }
}
