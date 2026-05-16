package com.santheconnect.santheconnect.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santheconnect.santheconnect.data.model.Location
import com.santheconnect.santheconnect.data.model.LocationCategory
import com.santheconnect.santheconnect.data.repository.CloudinaryRepository
import com.santheconnect.santheconnect.data.repository.LocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddLocationUiState(
    val name: String = "",
    val description: String = "",
    val address: String = "",
    val category: LocationCategory = LocationCategory.FOOD,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageUri: Uri? = null,
    val imageUrl: String = "",
    val isUploading: Boolean = false,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val locationCaptured: Boolean = false
)

class AddLocationViewModel : ViewModel() {

    private val repository = LocationRepository()
    private val cloudinaryRepository = CloudinaryRepository()

    private val _uiState = MutableStateFlow(AddLocationUiState())
    val uiState: StateFlow<AddLocationUiState> = _uiState.asStateFlow()

    fun setName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun setDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }

    fun setAddress(address: String) {
        _uiState.value = _uiState.value.copy(address = address)
    }

    fun setCategory(category: LocationCategory) {
        _uiState.value = _uiState.value.copy(category = category)
    }

    fun setLocation(latitude: Double, longitude: Double) {
        _uiState.value = _uiState.value.copy(
            latitude = latitude,
            longitude = longitude,
            locationCaptured = true
        )
    }

    fun setImageUri(uri: Uri?) {
        _uiState.value = _uiState.value.copy(imageUri = uri)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun uploadImageAndSave(context: Context) {
        val state = _uiState.value

        // Validate inputs
        if (state.name.isBlank()) {
            _uiState.value = state.copy(error = "Please enter a name")
            return
        }
        if (state.description.isBlank()) {
            _uiState.value = state.copy(error = "Please enter a description")
            return
        }
        if (state.address.isBlank()) {
            _uiState.value = state.copy(error = "Please enter an address")
            return
        }
        if (!state.locationCaptured) {
            _uiState.value = state.copy(error = "Please capture GPS location")
            return
        }

        viewModelScope.launch {
            try {
                var imageUrl = ""

                // Upload image if selected
                if (state.imageUri != null) {
                    _uiState.value = _uiState.value.copy(isUploading = true)
                    val uploadResult = cloudinaryRepository.uploadImage(
                        context, state.imageUri
                    )
                    uploadResult.fold(
                        onSuccess = { url -> imageUrl = url },
                        onFailure = { e ->
                            _uiState.value = _uiState.value.copy(
                                isUploading = false,
                                error = "Image upload failed: ${e.message}"
                            )
                            return@launch
                        }
                    )
                }

                // Save location to Firestore
                _uiState.value = _uiState.value.copy(
                    isUploading = false,
                    isSaving = true
                )

                val location = Location(
                    name = state.name,
                    category = state.category,
                    description = state.description,
                    latitude = state.latitude,
                    longitude = state.longitude,
                    imageUrl = imageUrl,
                    address = state.address
                )

                val result = repository.addLocation(location)
                result.fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            isSuccess = true
                        )
                    },
                    onFailure = { e ->
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            error = "Failed to save: ${e.message}"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isUploading = false,
                    isSaving = false,
                    error = e.message ?: "Something went wrong"
                )
            }
        }
    }

    fun resetForm() {
        _uiState.value = AddLocationUiState()
    }
}