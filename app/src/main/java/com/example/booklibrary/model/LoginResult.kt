package com.example.booklibrary.model

sealed interface LoginResult {
    data class Success(val user: User) : LoginResult
    data object InvalidCredentials : LoginResult
    data object Pending : LoginResult
    data object Rejected : LoginResult
    data object Inactive : LoginResult
}