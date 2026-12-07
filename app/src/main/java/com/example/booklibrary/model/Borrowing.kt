package com.example.booklibrary.model

data class Borrowing(
    val id: Int,
    val bookId: Int,
    val bookTitle: String,
    val borrowerUsername: String,
    val borrowerName: String,
    val status: BorrowStatus,
    val requestedAt: Long,
    val returnedAt: Long? = null,
    val borrowedAt: Long? = null,
    val dueAt: Long? = null,
    val lateDays: Int = 0,
    val fineAmount: Long = 0L,
    val finePaidAt: Long? = null
) {
    val hasUnpaidFine: Boolean get() = fineAmount > 0 && finePaidAt == null
}