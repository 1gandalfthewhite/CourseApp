package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Participant
import com.example.myapplication.data.ParticipantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class VerificationUiState(
    val searchUserId: String = "",
    val participant: Participant? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val backgroundColorType: BackgroundColorType = BackgroundColorType.NONE
)

enum class BackgroundColorType {
    NONE,
    RED, // User not found
    GREEN, // Type 1 - Full
    BLUE, // Type 2 - Student
    ORANGE // Type 3 - None
}

class VerificationViewModel(private val repository: ParticipantRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(VerificationUiState())
    val uiState: StateFlow<VerificationUiState> = _uiState.asStateFlow()

    fun updateSearchUserId(userId: String) {
        _uiState.value = _uiState.value.copy(
            searchUserId = userId,
            participant = null,
            errorMessage = null,
            backgroundColorType = BackgroundColorType.NONE
        )
    }

    fun verifyParticipant() {
        val userId = _uiState.value.searchUserId.trim()
        if (userId.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please enter a User ID",
                backgroundColorType = BackgroundColorType.RED
            )
            return
        }

        val userIdInt = userId.toIntOrNull()
        if (userIdInt == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "User ID must be a valid number",
                backgroundColorType = BackgroundColorType.RED
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val participant = repository.getParticipantById(userIdInt)
                if (participant == null) {
                    _uiState.value = _uiState.value.copy(
                        participant = null,
                        errorMessage = "User not found",
                        backgroundColorType = BackgroundColorType.RED,
                        isLoading = false
                    )
                } else {
                    val bgColor = when (participant.registrationType) {
                        1 -> BackgroundColorType.GREEN // Full
                        2 -> BackgroundColorType.BLUE // Student
                        3 -> BackgroundColorType.ORANGE // None
                        else -> BackgroundColorType.NONE
                    }
                    _uiState.value = _uiState.value.copy(
                        participant = participant,
                        errorMessage = null,
                        backgroundColorType = bgColor,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    participant = null,
                    errorMessage = "Error: ${e.message}",
                    backgroundColorType = BackgroundColorType.RED,
                    isLoading = false
                )
            }
        }
    }

    fun clearSearch() {
        _uiState.value = VerificationUiState()
    }
}
