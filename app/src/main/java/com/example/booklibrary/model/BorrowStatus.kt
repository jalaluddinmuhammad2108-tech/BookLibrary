package com.example.booklibrary.model

enum class BorrowStatus(val label: String) {
    MENUNGGU("Menunggu persetujuan"),
    DISETUJUI("Disetujui"),
    DITOLAK("Ditolak"),
    DIKEMBALIKAN("Dikembalikan"),
    DIBATALKAN("Dibatalkan")
}