package com.example.booklibrary.data.repository

import androidx.room.withTransaction
import com.example.booklibrary.data.dao.BookDao
import com.example.booklibrary.data.dao.BorrowingDao
import com.example.booklibrary.data.dao.CategoryDao
import com.example.booklibrary.data.entity.BookEntity
import com.example.booklibrary.data.entity.CategoryEntity
import com.example.booklibrary.data.local.AppDatabase
import com.example.booklibrary.data.local.DummyData
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.Book
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

class BookRepository(
    private val database: AppDatabase,
    private val dao: BookDao,
    private val borrowingDao: BorrowingDao,
    private val categoryDao: CategoryDao
) {
    val books: Flow<List<Book>> =
        dao.observeAll().map { list -> list.map { it.toModel() } }

    fun observeBook(id: Int): Flow<Book?> =
        dao.observeById(id).map { it?.toModel() }

    suspend fun findById(id: Int): Book? = dao.getById(id)?.toModel()

    suspend fun seedIfEmpty() {
        if (dao.count() == 0) {
            dao.insertAll(DummyData.books)
        }
        categoryDao.insertAll(dao.getCategories().map { CategoryEntity(name = it) })
    }

    suspend fun addBook(
        title: String,
        author: String,
        category: String,
        publisher: String,
        publishYear: Int?,
        pages: Int?,
        isbn: String,
        description: String,
        stock: Int?,
        coverPath: String?
    ): ActionResult {
        validate(title, author, category, publisher, publishYear, pages, isbn, stock)
            ?.let { return ActionResult(false, it) }
        val categoryName = resolveCategory(category)
            ?: return ActionResult(false, "Kategori tidak valid. Pilih kategori dari daftar.")

        dao.insert(
            BookEntity(
                title = title.trim(),
                author = author.trim(),
                category = categoryName,
                description = description.trim(),
                coverColor = coverColorFor(title),
                stock = requireNotNull(stock),
                coverPath = coverPath,
                publisher = publisher.trim(),
                publishYear = requireNotNull(publishYear),
                pages = requireNotNull(pages),
                isbn = cleanIsbn(isbn)
            )
        )
        return ActionResult(true, "Buku \"${title.trim()}\" ditambahkan.")
    }

    suspend fun updateBook(
        id: Int,
        title: String,
        author: String,
        category: String,
        publisher: String,
        publishYear: Int?,
        pages: Int?,
        isbn: String,
        description: String,
        stock: Int?,
        coverPath: String?
    ): ActionResult {
        validate(title, author, category, publisher, publishYear, pages, isbn, stock)
            ?.let { return ActionResult(false, it) }
        val categoryName = resolveCategory(category)
            ?: return ActionResult(false, "Kategori tidak valid. Pilih kategori dari daftar.")

        val existing = dao.getById(id)
            ?: return ActionResult(false, "Buku tidak ditemukan.")

        dao.update(
            existing.copy(
                title = title.trim(),
                author = author.trim(),
                category = categoryName,
                description = description.trim(),
                stock = requireNotNull(stock),
                coverPath = coverPath,
                publisher = publisher.trim(),
                publishYear = requireNotNull(publishYear),
                pages = requireNotNull(pages),
                isbn = cleanIsbn(isbn)
            )
        )
        return ActionResult(true, "Perubahan pada \"${title.trim()}\" disimpan.")
    }

    suspend fun deleteBook(id: Int): ActionResult =
        database.withTransaction {
            val book = dao.getById(id)
                ?: return@withTransaction ActionResult(false, "Buku tidak ditemukan.")

            if (borrowingDao.countOpenByBook(id) > 0) {
                return@withTransaction ActionResult(
                    false,
                    "Buku masih memiliki permintaan atau peminjaman aktif, tidak dapat dihapus."
                )
            }

            dao.delete(id)
            ActionResult(true, "Buku \"${book.title}\" dihapus.")
        }
    private fun validate(
        title: String,
        author: String,
        category: String,
        publisher: String,
        publishYear: Int?,
        pages: Int?,
        isbn: String,
        stock: Int?
    ): String? {
        val maxYear = Calendar.getInstance().get(Calendar.YEAR) + 1
        val isbnDigits = isbn.replace(Regex("[\\s-]"), "")

        return when {
            title.isBlank() -> "Judul wajib diisi."
            author.isBlank() -> "Penulis wajib diisi."
            category.isBlank() -> "Kategori wajib dipilih."
            publisher.isBlank() -> "Penerbit wajib diisi."
            publisher.trim().length > MAX_PUBLISHER -> "Penerbit maksimal $MAX_PUBLISHER karakter."
            publishYear == null -> "Tahun terbit harus berupa angka, contoh 2005."
            publishYear < MIN_YEAR || publishYear > maxYear ->
                "Tahun terbit harus antara $MIN_YEAR dan $maxYear."
            pages == null -> "Jumlah halaman harus berupa angka."
            pages < 1 || pages > MAX_PAGES -> "Jumlah halaman harus antara 1 dan $MAX_PAGES."
            isbn.isBlank() -> "ISBN wajib diisi."
            !ISBN_REGEX.matches(isbnDigits) ->
                "ISBN harus 10 atau 13 digit (boleh memakai tanda hubung)."
            stock == null -> "Stok harus berupa angka bulat."
            stock < 0 -> "Stok tidak boleh negatif."
            else -> null
        }
    }
    private fun cleanIsbn(isbn: String): String = isbn.trim().replace(Regex("\\s+"), " ")
    private suspend fun resolveCategory(input: String): String? =
        categoryDao.getByName(input.trim())?.name

    private fun coverColorFor(title: String): Long =
        COVER_COLORS[Math.floorMod(title.hashCode(), COVER_COLORS.size)]

    private companion object {
        const val MAX_PUBLISHER = 60
        const val MIN_YEAR = 1000
        const val MAX_PAGES = 10_000
        val ISBN_REGEX = Regex("^(\\d{13}|\\d{9}[\\dXx])$")

        val COVER_COLORS = listOf(
            0xFFE65100,
            0xFF1565C0,
            0xFF2E7D32,
            0xFF6A1B9A,
            0xFF00695C,
            0xFF4E342E,
            0xFFEF6C00,
            0xFFAD1457
        )
    }
}