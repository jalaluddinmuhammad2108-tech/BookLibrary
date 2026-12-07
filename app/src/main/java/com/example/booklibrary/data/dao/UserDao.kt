package com.example.booklibrary.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.booklibrary.data.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:loginId) OR LOWER(email) = LOWER(:loginId) LIMIT 1")
    suspend fun findByLoginId(loginId: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: Int): UserEntity?

    @Query("SELECT COUNT(*) FROM users WHERE LOWER(username) = LOWER(:value) OR LOWER(nim) = LOWER(:value)")
    suspend fun countByUsernameOrNim(value: String): Int

    @Query("SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(:email)")
    suspend fun countByEmail(email: String): Int

    @Query("SELECT * FROM users WHERE role = 'MAHASISWA' ORDER BY createdAt DESC")
    fun observeStudents(): Flow<List<UserEntity>>

    @Insert
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun delete(id: Int): Int
}