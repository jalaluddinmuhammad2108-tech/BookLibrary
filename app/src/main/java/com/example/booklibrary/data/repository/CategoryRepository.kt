package com.example.booklibrary.data.repository

import androidx.room.withTransaction
import com.example.booklibrary.data.dao.BookDao
import com.example.booklibrary.data.dao.CategoryDao
import com.example.booklibrary.data.entity.CategoryEntity
import com.example.booklibrary.data.local.AppDatabase
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepository(
    private val database: AppDatabase,
    private val categoryDao: CategoryDao,
    private val bookDao: BookDao
) {
    val categories: Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toModel() } }

    suspend fun addCategory(name: String): ActionResult {
        val cleaned = clean(name)
        validate(cleaned, excludeId = 0)?.let { return ActionResult(false, it) }

        categoryDao.insert(CategoryEntity(name = cleaned))
        return ActionResult(true, "Kategori \"$cleaned\" ditambahkan.")
    }

    suspend fun renameCategory(id: Int, newName: String): ActionResult =
        database.withTransaction {
            val existing = categoryDao.getById(id)
                ?: return@withTransaction ActionResult(false, "Kategori tidak ditemukan.")

            val cleaned = clean(newName)
            validate(cleaned, excludeId = id)?.let {
                return@withTransaction ActionResult(false, it)
            }

            if (cleaned == existing.name) {
                return@withTransaction ActionResult(true, "Tidak ada perubahan pada kategori.")
            }

            categoryDao.update(existing.copy(name = cleaned))
            bookDao.renameCategory(existing.name, cleaned)
            ActionResult(true, "Kategori diubah menjadi \"$cleaned\".")
        }

    suspend fun deleteCategory(id: Int): ActionResult =
        database.withTransaction {
            val existing = categoryDao.getById(id)
                ?: return@withTransaction ActionResult(false, "Kategori tidak ditemukan.")

            val used = bookDao.countByCategory(existing.name)
            if (used > 0) {
                return@withTransaction ActionResult(
                    false,
                    "Kategori \"${existing.name}\" masih dipakai $used buku, tidak dapat dihapus. " +
                            "Pindahkan buku-bukunya ke kategori lain dulu."
                )
            }

            categoryDao.delete(id)
            ActionResult(true, "Kategori \"${existing.name}\" dihapus.")
        }
    private fun clean(name: String): String = name.trim().replace(Regex("\\s+"), " ")
    private suspend fun validate(cleaned: String, excludeId: Int): String? = when {
        cleaned.isBlank() -> "Nama kategori wajib diisi."
        cleaned.length > MAX_LENGTH -> "Nama kategori maksimal $MAX_LENGTH karakter."
        cleaned.equals(RESERVED_NAME, ignoreCase = true) ->
            "Nama \"$RESERVED_NAME\" dipakai untuk filter semua buku, pilih nama lain."
        categoryDao.countByName(cleaned, excludeId) > 0 -> "Kategori \"$cleaned\" sudah ada."
        else -> null
    }

    private companion object {
        const val MAX_LENGTH = 30
        const val RESERVED_NAME = "Semua"
    }
}