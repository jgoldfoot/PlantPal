package com.plantpal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.plantpal.app.data.preferences.PreferencesManager
import com.plantpal.app.worker.SensorPollingWorker
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SettingsUiState(
    val apiKey: String = "",
    val pollIntervalHours: Int = 1,
    val mockSensorMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val isSaving: Boolean = false,
    val message: String? = null
)

class SettingsViewModel(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            combine(
                preferencesManager.claudeApiKey,
                preferencesManager.sensorPollIntervalHours,
                preferencesManager.isMockSensorMode,
                preferencesManager.notificationsEnabled
            ) { apiKey, pollInterval, mockMode, notifications ->
                SettingsUiState(
                    apiKey = apiKey ?: "",
                    pollIntervalHours = pollInterval,
                    mockSensorMode = mockMode,
                    notificationsEnabled = notifications
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun updateApiKey(apiKey: String) {
        _uiState.value = _uiState.value.copy(apiKey = apiKey)
    }

    fun updatePollInterval(hours: Int) {
        _uiState.value = _uiState.value.copy(pollIntervalHours = hours)
    }

    fun updateMockSensorMode(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(mockSensorMode = enabled)
    }

    fun updateNotifications(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(notificationsEnabled = enabled)
    }

    fun saveSettings(context: android.content.Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)

            try {
                val currentState = _uiState.value

                if (currentState.apiKey.isNotBlank()) {
                    preferencesManager.setClaudeApiKey(currentState.apiKey)
                }

                preferencesManager.setSensorPollInterval(currentState.pollIntervalHours)
                preferencesManager.setMockSensorMode(currentState.mockSensorMode)
                preferencesManager.setNotificationsEnabled(currentState.notificationsEnabled)

                // Update WorkManager schedule
                SensorPollingWorker.schedulePeriodicPolling(
                    context,
                    currentState.pollIntervalHours.toLong()
                )

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    message = "Settings saved successfully"
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    message = "Failed to save settings: ${e.message}"
                )
            }
        }
    }

    fun clearApiKey() {
        viewModelScope.launch {
            try {
                preferencesManager.clearApiKey()
                _uiState.value = _uiState.value.copy(
                    apiKey = "",
                    message = "API key cleared"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    message = "Failed to clear API key: ${e.message}"
                )
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    class Factory(
        private val preferencesManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                return SettingsViewModel(preferencesManager) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
