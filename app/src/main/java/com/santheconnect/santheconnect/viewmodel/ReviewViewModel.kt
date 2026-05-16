package com.santheconnect.santheconnect.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santheconnect.santheconnect.data.model.Location
import com.santheconnect.santheconnect.data.model.Review
import com.santheconnect.santheconnect.data.repository.CloudinaryRepository
import com.santheconnect.santheconnect.data.repository.LocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReviewUiState(
    val location: Location? = null,
    val reviews: List<Review> = emptyList(),
    val isLoading: Boolean = true,
    val userName: String = "",
    val rating: Float = 0f,
    val comment: String = "",
    val imageUri: Uri? = null,
    val isUploading: Boolean = false,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val showAddReview: Boolean = false
)

class ReviewViewModel : ViewModel() {

    private val repository = LocationRepository()
    private val cloudinaryRepository = CloudinaryRepository()

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    fun loadReviews(locationId: String) {
        viewModelScope.launch {
            repository.getReviews(locationId).collect { reviews ->
                _uiState.value = _uiState.value.copy(
                    reviews = reviews,
                    isLoading = false
                )
            }
        }
    }

    fun loadLocation(locationId: String) {
        viewModelScope.launch {
            repository.getLocations().collect { locations ->
                val location = locations.find { it.id == locationId }
                _uiState.value = _uiState.value.copy(location = location)
            }
        }
    }

    fun setUserName(name: String) {
        _uiState.value = _uiState.value.copy(userName = name)
    }

    fun setRating(rating: Float) {
        _uiState.value = _uiState.value.copy(rating = rating)
    }

    fun setComment(comment: String) {
        _uiState.value = _uiState.value.copy(comment = comment)
    }

    fun setImageUri(uri: Uri?) {
        _uiState.value = _uiState.value.copy(imageUri = uri)
    }

    fun toggleAddReview() {
        _uiState.value = _uiState.value.copy(
            showAddReview = !_uiState.value.showAddReview
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun submitReview(context: Context, locationId: String) {
        val state = _uiState.value

        if (state.userName.isBlank()) {
            _uiState.value = state.copy(error = "Please enter your name")
            return
        }
        if (state.rating == 0f) {
            _uiState.value = state.copy(error = "Please select a rating")
            return
        }
        if (state.comment.isBlank()) {
            _uiState.value = state.copy(error = "Please write a review")
            return
        }

        viewModelScope.launch {
            try {
                var imageUrls = emptyList<String>()

                // Upload image if selected
                if (state.imageUri != null) {
                    _uiState.value = _uiState.value.copy(isUploading = true)
                    val result = cloudinaryRepository.uploadImage(
                        context, state.imageUri
                    )
                    result.fold(
                        onSuccess = { url -> imageUrls = listOf(url) },
                        onFailure = { e ->
                            _uiState.value = _uiState.value.copy(
                                isUploading = false,
                                error = "Image upload failed: ${e.message}"
                            )
                            return@launch
                        }
                    )
                }

                _uiState.value = _uiState.value.copy(
                    isUploading = false,
                    isSaving = true
                )

                val review = Review(
                    locationId = locationId,
                    userName = state.userName,
                    rating = state.rating,
                    comment = state.comment,
                    imageUrls = imageUrls
                )

                val result = repository.addReview(review)
                result.fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            isSuccess = true,
                            userName = "",
                            rating = 0f,
                            comment = "",
                            imageUri = null,
                            showAddReview = false
                        )
                    },
                    onFailure = { e ->
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            error = "Failed to submit: ${e.message}"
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

    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }
}