package com.example.booklibrary.viewmodel

import androidx.lifecycle.ViewModel
import com.example.booklibrary.data.repository.AuthRepository
import com.example.booklibrary.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AuthUiState(
    val username: String = "",
    val password: String = "",
    val errorMessage: String? = null,
    val currentUser: User? = null,
)

class AuthViewModel (
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String){
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }
    fun onPasswordChange(value: String){
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }
    fun login(onSuccess: (User) -> Unit){
        val state = _uiState.value
        if (state.username.isBlank() || state.password.isBlank()){
            _uiState.update { it.copy(errorMessage = "Username dan password wajib diisi") }
            return
        }
        val user = repository.login(state.username, state.password)
        if (user == null) {
            _uiState.update { it.copy(errorMessage = "Username atau password salah") }
        } else {
            _uiState.update { it.copy(errorMessage = null, currentUser = user) }
            onSuccess(user)
        }
    }
    fun logout(){
        _uiState.value = AuthUiState()
    }
}
