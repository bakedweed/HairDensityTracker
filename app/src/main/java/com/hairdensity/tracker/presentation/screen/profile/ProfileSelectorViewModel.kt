package com.hairdensity.tracker.presentation.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hairdensity.tracker.domain.model.UserProfile
import com.hairdensity.tracker.domain.usecase.DeleteProfileUseCase
import com.hairdensity.tracker.domain.usecase.GetAllProfilesUseCase
import com.hairdensity.tracker.domain.usecase.SwitchProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileSelectorUiState(
    val profiles: List<UserProfile> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ProfileSelectorViewModel @Inject constructor(
    private val getAllProfilesUseCase: GetAllProfilesUseCase,
    private val switchProfileUseCase: SwitchProfileUseCase,
    private val deleteProfileUseCase: DeleteProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileSelectorUiState())
    val uiState: StateFlow<ProfileSelectorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getAllProfilesUseCase().collect { profiles ->
                _uiState.update { it.copy(profiles = profiles, isLoading = false) }
            }
        }
    }

    fun switchProfile(profileId: Long) {
        viewModelScope.launch {
            switchProfileUseCase(profileId)
        }
    }

    fun deleteProfile(profileId: Long) {
        viewModelScope.launch {
            try {
                deleteProfileUseCase(profileId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}
