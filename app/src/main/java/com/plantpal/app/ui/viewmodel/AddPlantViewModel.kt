package com.plantpal.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.plantpal.app.data.local.entity.Plant
import com.plantpal.app.data.preferences.PreferencesManager
import com.plantpal.app.data.repository.ClaudeRepository
import com.plantpal.app.data.repository.PlantRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class AddPlantState {
    object Idle : AddPlantState()
    object Loading : AddPlantState()
    data class Success(val plantId: Long) : AddPlantState()
    data class Error(val message: String) : AddPlantState()
}

data class AddPlantUiState(
    val name: String = "",
    val species: String = "",
    val photoUri: Uri? = null,
    val notes: String = "",
    val isIdentifying: Boolean = false,
    val isResearching: Boolean = false,
    val state: AddPlantState = AddPlantState.Idle
)

class AddPlantViewModel(
    private val plantRepository: PlantRepository,
    private val claudeRepository: ClaudeRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddPlantUiState())
    val uiState: StateFlow<AddPlantUiState> = _uiState.asStateFlow()

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun updateSpecies(species: String) {
        _uiState.value = _uiState.value.copy(species = species)
    }

    fun updatePhotoUri(uri: Uri?) {
        _uiState.value = _uiState.value.copy(photoUri = uri)
    }

    fun updateNotes(notes: String) {
        _uiState.value = _uiState.value.copy(notes = notes)
    }

    fun identifyPlantFromPhoto(imageData: ByteArray, mimeType: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isIdentifying = true)
            try {
                val result = claudeRepository.identifyPlant(imageData, mimeType)
                result.onSuccess { species ->
                    _uiState.value = _uiState.value.copy(
                        species = species,
                        isIdentifying = false
                    )
                }.onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isIdentifying = false,
                        state = AddPlantState.Error("Failed to identify plant: ${error.message}")
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isIdentifying = false,
                    state = AddPlantState.Error(e.message ?: "Unknown error")
                )
            }
        }
    }

    fun savePlant() {
        viewModelScope.launch {
            val currentState = _uiState.value

            if (currentState.name.isBlank()) {
                _uiState.value = currentState.copy(
                    state = AddPlantState.Error("Plant name is required")
                )
                return@launch
            }

            _uiState.value = currentState.copy(state = AddPlantState.Loading)

            try {
                val plant = Plant(
                    name = currentState.name,
                    species = currentState.species.ifBlank { null },
                    photoUri = currentState.photoUri?.toString(),
                    notes = currentState.notes.ifBlank { null }
                )

                val plantId = plantRepository.insertPlant(plant)

                // If species is provided, research care requirements
                if (currentState.species.isNotBlank()) {
                    researchPlantCare(plantId, currentState.species)
                } else {
                    _uiState.value = currentState.copy(
                        state = AddPlantState.Success(plantId)
                    )
                }

            } catch (e: Exception) {
                _uiState.value = currentState.copy(
                    state = AddPlantState.Error(e.message ?: "Failed to save plant")
                )
            }
        }
    }

    private suspend fun researchPlantCare(plantId: Long, species: String) {
        _uiState.value = _uiState.value.copy(isResearching = true)

        try {
            val apiKey = preferencesManager.claudeApiKey.first()

            if (apiKey.isNullOrBlank()) {
                _uiState.value = _uiState.value.copy(
                    isResearching = false,
                    state = AddPlantState.Success(plantId)
                )
                return
            }

            val result = claudeRepository.researchPlantCare(apiKey, species)

            result.onSuccess { research ->
                val carePlan = claudeRepository.convertToCarePlan(plantId, research)
                plantRepository.insertCarePlan(carePlan)

                _uiState.value = _uiState.value.copy(
                    isResearching = false,
                    state = AddPlantState.Success(plantId)
                )
            }.onFailure { error ->
                // Still mark as success since plant was saved, just couldn't get care plan
                _uiState.value = _uiState.value.copy(
                    isResearching = false,
                    state = AddPlantState.Success(plantId)
                )
            }

        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                isResearching = false,
                state = AddPlantState.Success(plantId)
            )
        }
    }

    fun resetState() {
        _uiState.value = AddPlantUiState()
    }

    class Factory(
        private val plantRepository: PlantRepository,
        private val claudeRepository: ClaudeRepository,
        private val preferencesManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AddPlantViewModel::class.java)) {
                return AddPlantViewModel(plantRepository, claudeRepository, preferencesManager) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
