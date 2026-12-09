package com.example.booklibrary.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.booklibrary.model.Member
import com.example.booklibrary.model.MembershipStatus
import com.example.booklibrary.model.User
import com.example.booklibrary.model.UserRole
@Entity(
    tableName = "users",
    indices = [
        Index(value = ["username"], unique = true),
        Index(value = ["nim"], unique = true),
        Index(value = ["email"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val fullName: String,
    val role: UserRole,
    val status: MembershipStatus,
    val nim: String? = null,
    val email: String? = null,
    val studyProgram: String? = null,
    val passwordHash: String,
    val createdAt: Long
) {
    fun toModel() = User(
        id = id,
        username = username,
        fullName = fullName,
        role = role,
        status = status,
        nim = nim,
        email = email,
        studyProgram = studyProgram
    )

    fun toMember() = Member(
        id = id,
        fullName = fullName,
        nim = nim ?: "-",
        email = email ?: "-",
        studyProgram = studyProgram ?: "-",
        status = status,
        registeredAt = createdAt
    )
}