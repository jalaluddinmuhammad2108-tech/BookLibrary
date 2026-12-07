package com.example.booklibrary.data.entity

import androidx.room.ColumnInfo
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
    val returnedAt: Long? = null,
    val borrowedAt: Long? = null,
    val dueAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val lateDays: Int = 0,
    @ColumnInfo(defaultValue = "0") val fineAmount: Long = 0L,
    val finePaidAt: Long? = null
) {
    fun toModel() = Borrowing(
        id = id,
        bookId = bookId,
        bookTitle = bookTitle,
        borrowerUsername = borrowerUsername,
        borrowerName = borrowerName,
        status = status,
        requestedAt = requestedAt,
        returnedAt = returnedAt,
        borrowedAt = borrowedAt,
        dueAt = dueAt,
        lateDays = lateDays,
        fineAmount = fineAmount,
        finePaidAt = finePaidAt
    )
}