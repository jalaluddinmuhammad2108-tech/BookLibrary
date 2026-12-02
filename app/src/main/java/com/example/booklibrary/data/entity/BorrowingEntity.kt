package com.example.booklibrary.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.booklibrary.model.BorrowStatus
import com.example.booklibrary.model.Borrowing

@Entity(tableName = "borrowings")
data class BorrowingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookId: Int,
    val bookTitle: String,
    val borrowerUsername: String,
    val borrowerName: String,
    val status: BorrowStatus,
    val requestedAt: Long,
    val returnedAt: Long? = null
) {
    fun toModel() = Borrowing(
        id = id,
        bookId = bookId,
        bookTitle = bookTitle,
        borrowerUsername = borrowerUsername,
        borrowerName = borrowerName,
        status = status,
        requestedAt = requestedAt,
        returnedAt = returnedAt
    )
}