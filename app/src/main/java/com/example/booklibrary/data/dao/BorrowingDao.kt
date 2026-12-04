package com.example.booklibrary.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.booklibrary.data.entity.BorrowingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BorrowingDao {

    @Query("SELECT * FROM borrowings ORDER BY requestedAt DESC")
    fun observeAll(): Flow<List<BorrowingEntity>>

    @Query("SELECT * FROM borrowings WHERE id = :id")
    suspend fun getById(id: Int): BorrowingEntity?

    @Query("SELECT COUNT(*) FROM borrowings WHERE bookId = :bookId AND borrowerUsername = :username AND status IN ('MENUNGGU', 'DISETUJUI')")
    suspend fun countOpenRequests(bookId: Int, username: String): Int

    @Query("SELECT COUNT(*) FROM borrowings WHERE bookId = :bookId AND status IN ('MENUNGGU', 'DISETUJUI')")
    suspend fun countOpenByBook(bookId: Int): Int

    @Insert
    suspend fun insert(borrowing: BorrowingEntity): Long

    @Update
    suspend fun update(borrowing: BorrowingEntity)
}