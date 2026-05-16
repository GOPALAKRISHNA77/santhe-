package com.santheconnect.santheconnect.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santheconnect.santheconnect.data.model.Location
import com.santheconnect.santheconnect.data.model.LocationCategory
import com.santheconnect.santheconnect.data.repository.LocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val locations: List<Location> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val selectedCategory: LocationCategory? = null,
    val searchQuery: String = ""
)

class HomeViewModel : ViewModel() {

    private val repository = LocationRepository()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        seedData()
        loadLocations()
    }

    private fun loadLocations() {
        viewModelScope.launch {
            repository.getLocations().collect { locations ->
                _uiState.value = _uiState.value.copy(
                    locations = locations,
                    isLoading = false
                )
            }
        }
    }

    private fun seedData() {
        viewModelScope.launch {
            repository.seedInitialData()
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun setCategory(category: LocationCategory?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun getFilteredLocations(): List<Location> {
        val state = _uiState.value
        return state.locations.filter { location ->
            val matchesSearch = state.searchQuery.isEmpty() ||
                    location.name.contains(state.searchQuery, ignoreCase = true) ||
                    location.description.contains(state.searchQuery, ignoreCase = true)
            val matchesCategory = state.selectedCategory == null ||
                    location.category == state.selectedCategory
            matchesSearch && matchesCategory
        }
    }
}