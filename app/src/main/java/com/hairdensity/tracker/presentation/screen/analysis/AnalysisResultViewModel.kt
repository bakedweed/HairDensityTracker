package com.hairdensity.tracker.presentation.screen.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.model.Session
import com.hairdensity.tracker.domain.usecase.GetSessionHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AnalysisUiState(
    val session: Session? = null,
    val measurements: List<Measurement> = emptyList(),
    val averageDensity: Double = 0.0,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class AnalysisResultViewModel @Inject constructor(
    private val getSessionHistoryUseCase: GetSessionHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalysisUiState())
    val uiState: StateFlow<AnalysisUiState> = _uiState.asStateFlow()

    fun loadSession(sessionId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val session = getSessionHistoryUseCase.getById(sessionId)
                if (session != null) {
                    val avg = if (session.measurements.isNotEmpty()) {
                        session.measurements.map { it.densityPercentage }.average()
                    } else 0.0

                    _uiState.update {
                        it.copy(
                            session = session,
                            measurements = session.measurements,
                            averageDensity = Math.round(avg * 10.0) / 10.0,
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, error = "Session not found")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Failed to load session")
                }
            }
        }
    }
}
