package com.example.booklibrary.data.repository

import com.example.booklibrary.model.User
import com.example.booklibrary.model.UserRole

class AuthRepository {
    private val accounts = listOf(
        User(
            username = "mahasiswa",
            password = "123456",
            fullName = "Budi setiawan",
            role = UserRole.MAHASISWA
        ),
        User(
            username = "petugas",
            password = "123456",
            fullName = "Siti Rahayu",
            role = UserRole.PETUGAS
        )
    )
    fun login(username: String, password: String): User?{
        return accounts.firstOrNull{
            it.username == username.trim() && it.password == password
        }
    }
}