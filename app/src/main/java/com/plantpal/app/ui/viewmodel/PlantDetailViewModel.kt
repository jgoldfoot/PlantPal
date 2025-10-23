package com.plantpal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.plantpal.app.bluetooth.MiFloraService
import com.plantpal.app.calendar.CalendarService
import com.plantpal.app.data.local.entity.CarePlan
import com.plantpal.app.data.local.entity.SensorReading
import com.plantpal.app.data.local.entity.WateringEvent
import com.plantpal.app.data.model.PlantDetail
import com.plantpal.app.data.preferences.PreferencesManager
import com.plantpal.app.data.repository.PlantRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PlantDetailUiState(
    val plantDetail: PlantDetail? = null,
    val isLoading: Boolean = false,
    val isRefreshingSensor: Boolean = false,
    val error: String? = null,
    val lastSensorUpdate: Long? = null
)

class PlantDetailViewModel(
    private val plantId: Long,
    private val plantRepository: PlantRepository,
    private val miFloraService: MiFloraService,
    private val calendarService: CalendarService,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlantDetailUiState())
    val uiState: StateFlow<PlantDetailUiState> = _uiState.asStateFlow()

    init {
        loadPlantDetail()
    }

    private fun loadPlantDetail() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                plantRepository.getPlantDetail(plantId).collect { detail ->
                    _uiState.value = PlantDetailUiState(
                        plantDetail = detail,
                        isLoading = false,
                        lastSensorUpdate = detail?.latestReading?.timestamp
                    )
                }
            } catch (e: Exception) {
                _uiState.value = PlantDetailUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun refreshSensorData() {
        viewModelScope.launch {
            val plant = _uiState.value.plantDetail?.plant ?: return@launch

            if (plant.sensorMacAddress == null) {
                _uiState.value = _uiState.value.copy(
                    error = "No sensor paired with this plant"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(isRefreshingSensor = true, error = null)

            try {
                val isMockMode = preferencesManager.isMockSensorMode.first()

                val reading = if (isMockMode) {
                    miFloraService.generateMockReading()
                } else {
                    val result = miFloraService.readSensorData(plant.sensorMacAddress)
                    result.getOrThrow()
                }

                val sensorReading = SensorReading(
                    plantId = plantId,
                    sensorMacAddress = plant.sensorMacAddress,
                    soilMoisturePercent = reading.soilMoisture,
                    temperatureCelsius = reading.temperature,
                    lightLux = reading.lightLux,
                    soilConductivity = reading.soilConductivity,
                    batteryLevel = reading.batteryLevel
                )

                plantRepository.insertSensorReading(sensorReading)

                _uiState.value = _uiState.value.copy(
                    isRefreshingSensor = false,
                    lastSensorUpdate = System.currentTimeMillis()
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isRefreshingSensor = false,
                    error = "Failed to read sensor: ${e.message}"
                )
            }
        }
    }

    fun recordWatering() {
        viewModelScope.launch {
            try {
                val event = WateringEvent(
                    plantId = plantId,
                    wasAutomatic = false
                )
                plantRepository.insertWateringEvent(event)

                _uiState.value = _uiState.value.copy(
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to record watering: ${e.message}"
                )
            }
        }
    }

    fun updateCarePlan(carePlan: CarePlan) {
        viewModelScope.launch {
            try {
                plantRepository.updateCarePlan(carePlan)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to update care plan: ${e.message}"
                )
            }
        }
    }

    fun toggleDroughtMode(enabled: Boolean, durationDays: Int? = null) {
        viewModelScope.launch {
            try {
                val startDate = if (enabled) System.currentTimeMillis() else null
                plantRepository.updateDroughtMode(
                    plantId = plantId,
                    isDroughtMode = enabled,
                    startDate = startDate,
                    durationDays = durationDays
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to update drought mode: ${e.message}"
                )
            }
        }
    }

    fun createWateringReminder() {
        viewModelScope.launch {
            try {
                val plant = _uiState.value.plantDetail?.plant ?: return@launch
                val carePlan = _uiState.value.plantDetail?.carePlan

                val nextWateringDate = calendarService.calculateNextWateringDate(
                    plant.lastWatered,
                    carePlan?.wateringFrequencyDays,
                    summerAdjustment = carePlan?.summerWateringAdjustment,
                    winterAdjustment = carePlan?.winterWateringAdjustment
                )

                val eventId = calendarService.createWateringEvent(
                    plant,
                    nextWateringDate,
                    reminderMinutesBefore = 60
                )

                if (eventId != null) {
                    val event = WateringEvent(
                        plantId = plantId,
                        calendarEventId = eventId,
                        wasAutomatic = false
                    )
                    plantRepository.insertWateringEvent(event)
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to create reminder: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    class Factory(
        private val plantId: Long,
        private val plantRepository: PlantRepository,
        private val miFloraService: MiFloraService,
        private val calendarService: CalendarService,
        private val preferencesManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PlantDetailViewModel::class.java)) {
                return PlantDetailViewModel(
                    plantId,
                    plantRepository,
                    miFloraService,
                    calendarService,
                    preferencesManager
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
