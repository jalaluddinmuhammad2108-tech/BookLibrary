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

    // Nilai status ditulis sama dengan nama enum BorrowStatus.
    // Jika nama enum diubah, query ini harus ikut diubah.
    @Query(
        "SELECT COUNT(*) FROM borrowings " +
                "WHERE bookId = :bookId AND borrowerUsername = :username " +
                "AND status IN ('MENUNGGU', 'DISETUJUI')"
    )
    suspend fun countOpenRequests(bookId: Int, username: String): Int

    @Insert
    suspend fun insert(borrowing: BorrowingEntity): Long

    @Update
    suspend fun update(borrowing: BorrowingEntity)
}