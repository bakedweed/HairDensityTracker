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
    val name: String = "",
    val gender: Gender? = null,
    val age: String = "",
    val treatmentStartDate: LocalDate = LocalDate.now(),
    val treatmentType: String = "",
    val hairColor: HairColor = HairColor.BLACK,
    val currentStep: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val isStepValid: Boolean
        get() = when (currentStep) {
            0 -> name.isNotBlank()
            1 -> gender != null
            2 -> age.toIntOrNull() in 10..120
            3 -> true
            4 -> true
            else -> false
        }

    val totalSteps: Int get() = 5
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val saveUserProfileUseCase: SaveUserProfileUseCase,
    private val preferencesManager: UserPreferencesManager,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun setName(name: String) {
        _uiState.update { it.copy(name = name, error = null) }
    }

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
                    name = state.name,
                    gender = state.gender!!,
                    age = state.age.toInt(),
                    treatmentStartDate = state.treatmentStartDate,
                    treatmentType = state.treatmentType.ifBlank { null },
                    hairColor = state.hairColor,
                    isActive = true
                )
                val profileId = saveUserProfileUseCase(profile)
                preferencesManager.setOnboardingComplete(true)
                preferencesManager.setActiveProfileId(profileId)
                reminderScheduler.scheduleReminder(7)
                onComplete()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
}
