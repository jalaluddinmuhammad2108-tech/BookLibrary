package com.example.booklibrary.model

data class User(
    val username: String,
    val password: String,
    val fullName: String,
    val role: UserRole
)
