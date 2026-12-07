package com.example.booklibrary.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booklibrary.data.AppContainer
import com.example.booklibrary.data.repository.AuthRepository
import com.example.booklibrary.model.LoginResult
import com.example.booklibrary.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val username: String = "",
    val password: String = "",
    val errorMessage: String? = null,
    val currentUser: User? = null,
    val isLoading: Boolean = false
)

class AuthViewModel(
    private val repository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun login(onSuccess: (User) -> Unit) {
        val state = _uiState.value
        if (state.isLoading) return

        if (state.username.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "NIM atau email dan password wajib diisi") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            when (val result = repository.login(state.username, state.password)) {
                is LoginResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = null, currentUser = result.user)
                    }
                    onSuccess(result.user)
                }
                LoginResult.InvalidCredentials ->
                    showError("NIM atau email, atau password salah")
                LoginResult.Pending ->
                    showError(
                        "Akun Anda masih menunggu verifikasi petugas perpustakaan. " +
                                "Coba lagi setelah akun disetujui."
                    )
                LoginResult.Rejected ->
                    showError("Pendaftaran akun Anda ditolak. Hubungi petugas perpustakaan.")
                LoginResult.Inactive ->
                    showError(
                        "Akun Anda dinonaktifkan oleh petugas perpustakaan. " +
                                "Hubungi petugas untuk mengaktifkannya kembali."
                    )
            }
        }
    }

    fun logout() {
        _uiState.value = AuthUiState()
    }

    private fun showError(message: String) {
        _uiState.update { it.copy(isLoading = false, errorMessage = message) }
    }
}