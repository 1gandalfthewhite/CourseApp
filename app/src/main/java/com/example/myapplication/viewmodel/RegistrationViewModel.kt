package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Participant
import com.example.myapplication.data.ParticipantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegistrationUiState(
    val userId: String = "",
    val fullName: String = "",
    val selectedTitle: String = "Prof.",
    val registrationType: Int = 1, // 1-Full, 2-Student, 3-None
    val photoPath: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val duplicateIdWarning: String? = null
)

class RegistrationViewModel(private val repository: ParticipantRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    fun updateUserId(userId: String) {
        _uiState.value = _uiState.value.copy(
            userId = userId,
            duplicateIdWarning = null,
            errorMessage = null
        )
        // Check for duplicate when user finishes entering ID
        if (userId.isNotBlank()) {
            checkDuplicateId(userId)
        }
    }

    private fun checkDuplicateId(userId: String) {
        viewModelScope.launch {
            try {
                val id = userId.toIntOrNull()
                if (id != null) {
                    val exists = repository.participantExists(id)
                    if (exists) {
                        _uiState.value = _uiState.value.copy(
                            duplicateIdWarning = "This User ID is already registered. Please use a different ID."
                        )
                    }
                }
            } catch (e: Exception) {
                // Ignore errors in duplicate check
            }
        }
    }

    fun updateFullName(fullName: String) {
        _uiState.value = _uiState.value.copy(fullName = fullName, errorMessage = null)
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(selectedTitle = title, errorMessage = null)
    }

    fun updateRegistrationType(type: Int) {
        _uiState.value = _uiState.value.copy(registrationType = type, errorMessage = null)
    }

    fun updatePhotoPath(path: String?) {
        _uiState.value = _uiState.value.copy(photoPath = path, errorMessage = null)
    }

    fun registerParticipant() {
        val currentState = _uiState.value
        val userId = currentState.userId.trim()
        val fullName = currentState.fullName.trim()

        // Validation
        if (userId.isBlank()) {
            _uiState.value = currentState.copy(errorMessage = "User ID cannot be empty")
            return
        }

        val userIdInt = userId.toIntOrNull()
        if (userIdInt == null) {
            _uiState.value = currentState.copy(errorMessage = "User ID must be a valid number")
            return
        }

        if (fullName.isBlank()) {
            _uiState.value = currentState.copy(errorMessage = "Full Name cannot be empty")
            return
        }

        // Check for duplicate
        viewModelScope.launch {
            try {
                val exists = repository.participantExists(userIdInt)
                if (exists) {
                    _uiState.value = currentState.copy(
                        errorMessage = "This User ID is already registered. Please use a different ID."
                    )
                    return@launch
                }

                // Insert participant
                val participant = Participant(
                    userId = userIdInt,
                    fullName = fullName,
                    title = currentState.selectedTitle,
                    registrationType = currentState.registrationType,
                    photoPath = currentState.photoPath
                )

                repository.insertParticipant(participant)

                // Reset form on success
                _uiState.value = RegistrationUiState(
                    successMessage = "Participant registered successfully!"
                )
            } catch (e: Exception) {
                _uiState.value = currentState.copy(
                    errorMessage = "Error registering participant: ${e.message}"
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null,
            duplicateIdWarning = null
        )
    }
}
