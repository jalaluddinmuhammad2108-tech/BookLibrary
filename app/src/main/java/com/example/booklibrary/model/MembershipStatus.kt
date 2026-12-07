package com.example.booklibrary.model

enum class MembershipStatus(val label: String) {
    PENDING("Menunggu verifikasi"),
    ACTIVE("Aktif"),
    REJECTED("Ditolak"),
    INACTIVE("Dinonaktifkan")
}