package com.hairdensity.tracker.presentation.screen.skin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hairdensity.tracker.domain.model.SkinMeasurement
import com.hairdensity.tracker.domain.usecase.GetSkinHistoryUseCase
import com.hairdensity.tracker.domain.usecase.GetUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SkinHistoryUiState(
    val measurements: List<SkinMeasurement> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class SkinHistoryViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getSkinHistoryUseCase: GetSkinHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SkinHistoryUiState())
    val uiState: StateFlow<SkinHistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val profile = getUserProfileUseCase.once()
            if (profile != null) {
                getSkinHistoryUseCase(profile.id).collect { measurements ->
                    _uiState.update { it.copy(measurements = measurements, isLoading = false) }
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
