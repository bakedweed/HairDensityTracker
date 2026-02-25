package com.hairdensity.tracker.presentation.screen.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hairdensity.tracker.data.local.preferences.UserPreferencesManager
import com.hairdensity.tracker.domain.model.Gender
import com.hairdensity.tracker.domain.model.HairColor
import com.hairdensity.tracker.domain.model.UserProfile
import com.hairdensity.tracker.domain.usecase.SaveUserProfileUseCase
import com.hairdensity.tracker.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class OnboardingUiState(
    val gender: Gender? = null,
    val age: String = "",
    val treatmentStartDate: LocalDate = LocalDate.now(),
    val treatmentType: String = "",
    val hairColor: HairColor = HairColor.DARK,
    val currentStep: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val isStepValid: Boolean
        get() = when (currentStep) {
            0 -> gender != null
            1 -> age.toIntOrNull() in 10..120
            2 -> true // date is always valid
            3 -> true // hair color always has a default
            else -> false
        }

    val totalSteps: Int get() = 4
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val saveUserProfileUseCase: SaveUserProfileUseCase,
    private val preferencesManager: UserPreferencesManager,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun setGender(gender: Gender) {
        _uiState.update { it.copy(gender = gender, error = null) }
    }

    fun setAge(age: String) {
        _uiState.update { it.copy(age = age, error = null) }
    }

    fun setTreatmentStartDate(date: LocalDate) {
        _uiState.update { it.copy(treatmentStartDate = date, error = null) }
    }

    fun setTreatmentType(type: String) {
        _uiState.update { it.copy(treatmentType = type, error = null) }
    }

    fun setHairColor(color: HairColor) {
        _uiState.update { it.copy(hairColor = color, error = null) }
    }

    fun nextStep() {
        val current = _uiState.value
        if (current.currentStep < current.totalSteps - 1) {
            _uiState.update { it.copy(currentStep = it.currentStep + 1, error = null) }
        }
    }

    fun previousStep() {
        if (_uiState.value.currentStep > 0) {
            _uiState.update { it.copy(currentStep = it.currentStep - 1, error = null) }
        }
    }

    fun saveProfile(onComplete: () -> Unit) {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val profile = UserProfile(
                    gender = state.gender!!,
                    age = state.age.toInt(),
                    treatmentStartDate = state.treatmentStartDate,
                    treatmentType = state.treatmentType.ifBlank { null },
                    hairColor = state.hairColor
                )
                saveUserProfileUseCase(profile)
                preferencesManager.setOnboardingComplete(true)
                reminderScheduler.scheduleReminder(3)
                onComplete()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
}
