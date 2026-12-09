package com.example.booklibrary.model

data class User(
    val id: Int,
    val username: String,
    val fullName: String,
    val role: UserRole,
    val status: MembershipStatus,
    val nim: String? = null,
    val email: String? = null,
    val studyProgram: String? = null
)