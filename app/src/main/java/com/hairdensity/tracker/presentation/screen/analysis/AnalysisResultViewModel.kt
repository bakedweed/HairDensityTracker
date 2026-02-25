package com.hairdensity.tracker.presentation.screen.analysis

import android.graphics.BitmapFactory
import android.graphics.RectF
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hairdensity.tracker.domain.model.AnalysisResult
import com.hairdensity.tracker.domain.model.Confidence
import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.usecase.AnalyzeImageUseCase
import com.hairdensity.tracker.domain.usecase.GetLatestMeasurementUseCase
import com.hairdensity.tracker.domain.usecase.SaveMeasurementUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

data class AnalysisUiState(
    val photoPath: String = "",
    val isAnalyzing: Boolean = true,
    val analysisResult: AnalysisResult? = null,
    val previousDensity: Double? = null,
    val densityChange: Double? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AnalysisResultViewModel @Inject constructor(
    private val analyzeImageUseCase: AnalyzeImageUseCase,
    private val saveMeasurementUseCase: SaveMeasurementUseCase,
    private val getLatestMeasurementUseCase: GetLatestMeasurementUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalysisUiState())
    val uiState: StateFlow<AnalysisUiState> = _uiState.asStateFlow()

    fun analyzePhoto(photoPath: String) {
        _uiState.update { it.copy(photoPath = photoPath, isAnalyzing = true) }

        viewModelScope.launch {
            try {
                // Load bitmap
                val bitmap = BitmapFactory.decodeFile(photoPath)
                    ?: throw Exception("Failed to load photo")

                // Create oval rect covering center 70% x 45% of image
                val ovalRect = RectF(
                    bitmap.width * 0.15f,
                    bitmap.height * 0.275f,
                    bitmap.width * 0.85f,
                    bitmap.height * 0.725f
                )

                // Run analysis
                val result = analyzeImageUseCase(bitmap, ovalRect)
                bitmap.recycle()

                // Get previous measurement for comparison
                val previous = getLatestMeasurementUseCase.once()
                val prevDensity = previous?.densityPercentage
                val change = if (prevDensity != null) {
                    Math.round((result.densityPercentage - prevDensity) * 10.0) / 10.0
                } else null

                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analysisResult = result,
                        previousDensity = prevDensity,
                        densityChange = change
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isAnalyzing = false, error = e.message ?: "Analysis failed")
                }
            }
        }
    }

    fun saveMeasurement(onSaved: () -> Unit) {
        val state = _uiState.value
        val result = state.analysisResult ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                val measurement = Measurement(
                    photoPath = state.photoPath,
                    densityPercentage = result.densityPercentage,
                    hairPixels = result.hairPixelCount,
                    totalPixels = result.totalPixelCount,
                    confidence = result.confidence,
                    timestamp = Instant.now()
                )
                saveMeasurementUseCase(measurement)
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
                onSaved()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, error = e.message) }
            }
        }
    }
}
