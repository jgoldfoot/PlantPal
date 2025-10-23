package com.plantpal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.plantpal.app.data.local.entity.Plant
import com.plantpal.app.data.model.PlantWithCare
import com.plantpal.app.data.repository.PlantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlantLibraryUiState(
    val plants: List<PlantWithCare> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class PlantLibraryViewModel(
    private val plantRepository: PlantRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlantLibraryUiState())
    val uiState: StateFlow<PlantLibraryUiState> = _uiState.asStateFlow()

    init {
        loadPlants()
    }

    private fun loadPlants() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                plantRepository.getAllPlantsWithCare().collect { plants ->
                    _uiState.value = PlantLibraryUiState(
                        plants = plants,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = PlantLibraryUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun deletePlant(plant: Plant) {
        viewModelScope.launch {
            try {
                plantRepository.deletePlant(plant)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    class Factory(private val plantRepository: PlantRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PlantLibraryViewModel::class.java)) {
                return PlantLibraryViewModel(plantRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
