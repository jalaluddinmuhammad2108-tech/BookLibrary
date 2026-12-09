package com.example.booklibrary.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.booklibrary.data.entity.BookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Query("SELECT * FROM books ORDER BY id")
    fun observeAll(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :id")
    fun observeById(id: Int): Flow<BookEntity?>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getById(id: Int): BookEntity?

    @Query("SELECT * FROM books")
    suspend fun getAll(): List<BookEntity>

    @Query("SELECT COUNT(*) FROM books")
    suspend fun count(): Int

    @Query("SELECT DISTINCT category FROM books")
    suspend fun getCategories(): List<String>

    @Query("SELECT COUNT(*) FROM books WHERE category = :name")
    suspend fun countByCategory(name: String): Int

    @Query("UPDATE books SET category = :newName WHERE category = :oldName")
    suspend fun renameCategory(oldName: String, newName: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(books: List<BookEntity>)

    @Insert
    suspend fun insert(book: BookEntity): Long

    @Update
    suspend fun update(book: BookEntity)

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun delete(id: Int): Int

    @Query("UPDATE books SET stock = stock - 1 WHERE id = :id AND stock > 0")
    suspend fun decreaseStock(id: Int): Int

    @Query("UPDATE books SET stock = stock + 1 WHERE id = :id")
    suspend fun increaseStock(id: Int): Int
}