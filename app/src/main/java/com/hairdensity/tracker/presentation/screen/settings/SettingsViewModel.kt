package com.hairdensity.tracker.presentation.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hairdensity.tracker.data.local.preferences.UserPreferencesManager
import com.hairdensity.tracker.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val notificationIntervalDays: Int = 7,
    val cloudAnalysisEnabled: Boolean = false,
    val apiKey: String = "",
    val isLoading: Boolean = true
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: UserPreferencesManager,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val interval = preferencesManager.notificationIntervalDays.first()
            val cloudEnabled = preferencesManager.cloudAnalysisEnabled.first()
            val apiKey = preferencesManager.claudeApiKey.first()

            _uiState.update {
                it.copy(
                    notificationIntervalDays = interval,
                    cloudAnalysisEnabled = cloudEnabled,
                    apiKey = apiKey,
                    isLoading = false
                )
            }
        }
    }

    fun setNotificationInterval(days: Int) {
        viewModelScope.launch {
            preferencesManager.setNotificationIntervalDays(days)
            reminderScheduler.scheduleReminder(days)
            _uiState.update { it.copy(notificationIntervalDays = days) }
        }
    }

    fun setCloudAnalysisEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setCloudAnalysisEnabled(enabled)
            _uiState.update { it.copy(cloudAnalysisEnabled = enabled) }
        }
    }

    fun setApiKey(key: String) {
        viewModelScope.launch {
            preferencesManager.setClaudeApiKey(key)
            _uiState.update { it.copy(apiKey = key) }
        }
    }
}
