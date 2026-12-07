package com.example.booklibrary.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booklibrary.data.AppContainer
import com.example.booklibrary.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val fullName: String = "",
    val nim: String = "",
    val email: String = "",
    val studyProgram: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val registeredNim: String = ""
)

class RegisterViewModel(
    private val repository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFullNameChange(value: String) =
        _uiState.update { it.copy(fullName = value, errorMessage = null) }

    fun onNimChange(value: String) =
        _uiState.update { it.copy(nim = value, errorMessage = null) }

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, errorMessage = null) }

    fun onStudyProgramChange(value: String) =
        _uiState.update { it.copy(studyProgram = value, errorMessage = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, errorMessage = null) }

    fun onConfirmPasswordChange(value: String) =
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }

    fun register() {
        val state = _uiState.value
        if (state.isLoading) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = repository.register(
                fullName = state.fullName,
                nim = state.nim,
                email = state.email,
                studyProgram = state.studyProgram,
                password = state.password,
                confirmPassword = state.confirmPassword
            )
            if (result.success) {
                _uiState.value = RegisterUiState(
                    isSuccess = true,
                    registeredNim = state.nim.trim()
                )
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }
}