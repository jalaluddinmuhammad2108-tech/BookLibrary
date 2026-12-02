package com.example.booklibrary.model

data class Borrowing(
    val id: Int,
    val bookId: Int,
    val bookTitle: String,
    val borrowerUsername: String,
    val borrowerName: String,
    val status: BorrowStatus,
    val requestedAt: Long,
    val returnedAt: Long? = null
)