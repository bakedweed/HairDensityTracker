package com.hairdensity.tracker.presentation.screen.skin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hairdensity.tracker.domain.model.SkinMeasurement
import com.hairdensity.tracker.domain.model.UserProfile
import com.hairdensity.tracker.domain.usecase.GetSkinHistoryUseCase
import com.hairdensity.tracker.domain.usecase.GetUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SkinDashboardUiState(
    val profile: UserProfile? = null,
    val latestMeasurement: SkinMeasurement? = null,
    val measurements: List<SkinMeasurement> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class SkinDashboardViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getSkinHistoryUseCase: GetSkinHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SkinDashboardUiState())
    val uiState: StateFlow<SkinDashboardUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            val profile = getUserProfileUseCase.once()
            _uiState.update { it.copy(profile = profile) }

            if (profile != null) {
                launch {
                    getSkinHistoryUseCase(profile.id).collect { measurements ->
                        _uiState.update {
                            it.copy(
                                measurements = measurements,
                                latestMeasurement = measurements.firstOrNull(),
                                isLoading = false
                            )
                        }
                    }
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
