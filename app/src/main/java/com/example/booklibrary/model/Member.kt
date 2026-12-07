package com.example.booklibrary.model

data class Member(
    val id: Int,
    val fullName: String,
    val nim: String,
    val email: String,
    val studyProgram: String,
    val status: MembershipStatus,
    val registeredAt: Long
)