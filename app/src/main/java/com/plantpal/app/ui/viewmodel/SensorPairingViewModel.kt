package com.plantpal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.plantpal.app.bluetooth.MiFloraDevice
import com.plantpal.app.bluetooth.MiFloraService
import com.plantpal.app.data.repository.PlantRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SensorPairingUiState(
    val devices: List<MiFloraDevice> = emptyList(),
    val isScanning: Boolean = false,
    val isPairing: Boolean = false,
    val selectedDevice: MiFloraDevice? = null,
    val error: String? = null
)

class SensorPairingViewModel(
    private val plantId: Long,
    private val plantRepository: PlantRepository,
    private val miFloraService: MiFloraService
) : ViewModel() {

    private val _uiState = MutableStateFlow(SensorPairingUiState())
    val uiState: StateFlow<SensorPairingUiState> = _uiState.asStateFlow()

    init {
        observeScanningState()
        observeDiscoveredDevices()
    }

    private fun observeScanningState() {
        viewModelScope.launch {
            miFloraService.isScanning.collect { isScanning ->
                _uiState.value = _uiState.value.copy(isScanning = isScanning)
            }
        }
    }

    private fun observeDiscoveredDevices() {
        viewModelScope.launch {
            miFloraService.discoveredDevices.collect { devices ->
                _uiState.value = _uiState.value.copy(devices = devices)
            }
        }
    }

    fun startScanning() {
        miFloraService.startScanning()
    }

    fun stopScanning() {
        miFloraService.stopScanning()
    }

    fun selectDevice(device: MiFloraDevice) {
        _uiState.value = _uiState.value.copy(selectedDevice = device)
    }

    fun pairSelectedDevice() {
        viewModelScope.launch {
            val device = _uiState.value.selectedDevice ?: return@launch

            _uiState.value = _uiState.value.copy(isPairing = true, error = null)

            try {
                plantRepository.updateSensorMacAddress(plantId, device.macAddress)
                _uiState.value = _uiState.value.copy(
                    isPairing = false,
                    error = null
                )
                // Success - caller should navigate back
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isPairing = false,
                    error = "Failed to pair sensor: ${e.message}"
                )
            }
        }
    }

    fun unpairSensor() {
        viewModelScope.launch {
            try {
                plantRepository.updateSensorMacAddress(plantId, null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to unpair sensor: ${e.message}"
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        miFloraService.stopScanning()
        miFloraService.disconnect()
    }

    class Factory(
        private val plantId: Long,
        private val plantRepository: PlantRepository,
        private val miFloraService: MiFloraService
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SensorPairingViewModel::class.java)) {
                return SensorPairingViewModel(plantId, plantRepository, miFloraService) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
