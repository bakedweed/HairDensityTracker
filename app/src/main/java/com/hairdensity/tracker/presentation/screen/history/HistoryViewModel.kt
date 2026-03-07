package com.hairdensity.tracker.presentation.screen.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.usecase.CompareMeasurementsUseCase
import com.hairdensity.tracker.domain.usecase.ComparisonResult
import com.hairdensity.tracker.domain.usecase.GetMeasurementHistoryUseCase
import com.hairdensity.tracker.domain.usecase.GetUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val measurements: List<Measurement> = emptyList(),
    val isLoading: Boolean = true,
    val isCompareMode: Boolean = false,
    val selectedIds: Set<Long> = emptySet(),
    val comparisonResult: ComparisonResult? = null,
    val showComparisonDialog: Boolean = false
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getMeasurementHistoryUseCase: GetMeasurementHistoryUseCase,
    private val compareMeasurementsUseCase: CompareMeasurementsUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val profile = getUserProfileUseCase.once()
            if (profile != null) {
                getMeasurementHistoryUseCase(profile.id).collect { measurements ->
                    _uiState.update { it.copy(measurements = measurements, isLoading = false) }
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun toggleCompareMode() {
        _uiState.update {
            it.copy(
                isCompareMode = !it.isCompareMode,
                selectedIds = emptySet(),
                comparisonResult = null,
                showComparisonDialog = false
            )
        }
    }

    fun toggleSelection(id: Long) {
        _uiState.update { state ->
            val newSelection = if (state.selectedIds.contains(id)) {
                state.selectedIds - id
            } else if (state.selectedIds.size < 2) {
                state.selectedIds + id
            } else {
                state.selectedIds.drop(1).toSet() + id
            }
            state.copy(selectedIds = newSelection)
        }

        val selected = _uiState.value.selectedIds
        if (selected.size == 2) {
            compare(selected.first(), selected.last())
        }
    }

    private fun compare(id1: Long, id2: Long) {
        viewModelScope.launch {
            val result = compareMeasurementsUseCase(id1, id2)
            _uiState.update {
                it.copy(comparisonResult = result, showComparisonDialog = result != null)
            }
        }
    }

    fun dismissComparison() {
        _uiState.update { it.copy(showComparisonDialog = false) }
    }
}
