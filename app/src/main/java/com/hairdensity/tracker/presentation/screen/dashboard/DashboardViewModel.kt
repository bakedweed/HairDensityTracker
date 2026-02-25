package com.hairdensity.tracker.presentation.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hairdensity.tracker.domain.model.DensityTrend
import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.model.TrendDirection
import com.hairdensity.tracker.domain.model.UserProfile
import com.hairdensity.tracker.domain.usecase.GetDensityTrendUseCase
import com.hairdensity.tracker.domain.usecase.GetLatestMeasurementUseCase
import com.hairdensity.tracker.domain.usecase.GetUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val profile: UserProfile? = null,
    val latestMeasurement: Measurement? = null,
    val trend: DensityTrend? = null,
    val totalMeasurements: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getLatestMeasurementUseCase: GetLatestMeasurementUseCase,
    private val getDensityTrendUseCase: GetDensityTrendUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val profile = getUserProfileUseCase.once()
            _uiState.update { it.copy(profile = profile) }

            // Observe latest measurement reactively
            launch {
                getLatestMeasurementUseCase().collect { measurement ->
                    _uiState.update { it.copy(latestMeasurement = measurement) }
                }
            }

            // Load trend data
            try {
                val trend = getDensityTrendUseCase(periodDays = 90)
                _uiState.update {
                    it.copy(
                        trend = trend,
                        totalMeasurements = trend.dataPoints.size,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
