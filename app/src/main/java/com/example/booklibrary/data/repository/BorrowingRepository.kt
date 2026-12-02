package com.example.booklibrary.data.repository

import androidx.room.withTransaction
import com.example.booklibrary.data.dao.BookDao
import com.example.booklibrary.data.dao.BorrowingDao
import com.example.booklibrary.data.entity.BorrowingEntity
import com.example.booklibrary.data.local.AppDatabase
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.BorrowStatus
import com.example.booklibrary.model.Borrowing
import com.example.booklibrary.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BorrowingRepository(
    private val database: AppDatabase,
    private val bookDao: BookDao,
    private val borrowingDao: BorrowingDao
) {
    val borrowings: Flow<List<Borrowing>> =
        borrowingDao.observeAll().map { list -> list.map { it.toModel() } }

    suspend fun requestBorrow(bookId: Int, user: User): ActionResult =
        database.withTransaction {
            val book = bookDao.getById(bookId)
                ?: return@withTransaction ActionResult(false, "Buku tidak ditemukan.")

            if (book.stock <= 0) {
                return@withTransaction ActionResult(false, "Stok buku habis, tidak dapat dipinjam.")
            }

            if (borrowingDao.countOpenRequests(bookId, user.username) > 0) {
                return@withTransaction ActionResult(
                    false,
                    "Anda sudah mengajukan atau sedang meminjam buku ini."
                )
            }

            borrowingDao.insert(
                BorrowingEntity(
                    bookId = book.id,
                    bookTitle = book.title,
                    borrowerUsername = user.username,
                    borrowerName = user.fullName,
                    status = BorrowStatus.MENUNGGU,
                    requestedAt = System.currentTimeMillis()
                )
            )
            ActionResult(true, "Permintaan peminjaman dikirim. Menunggu persetujuan petugas.")
        }

    suspend fun approve(id: Int): ActionResult =
        database.withTransaction {
            val borrowing = borrowingDao.getById(id)
                ?: return@withTransaction ActionResult(false, "Permintaan tidak ditemukan.")

            if (borrowing.status != BorrowStatus.MENUNGGU) {
                return@withTransaction ActionResult(false, "Permintaan ini sudah diproses.")
            }

            if (bookDao.decreaseStock(borrowing.bookId) == 0) {
                return@withTransaction ActionResult(
                    false,
                    "Stok habis, permintaan tidak dapat disetujui."
                )
            }

            borrowingDao.update(borrowing.copy(status = BorrowStatus.DISETUJUI))
            ActionResult(true, "Permintaan disetujui. Stok buku berkurang 1.")
        }

    suspend fun reject(id: Int): ActionResult =
        database.withTransaction {
            val borrowing = borrowingDao.getById(id)
                ?: return@withTransaction ActionResult(false, "Permintaan tidak ditemukan.")

            if (borrowing.status != BorrowStatus.MENUNGGU) {
                return@withTransaction ActionResult(false, "Permintaan ini sudah diproses.")
            }

            borrowingDao.update(borrowing.copy(status = BorrowStatus.DITOLAK))
            ActionResult(true, "Permintaan ditolak.")
        }

    suspend fun returnBook(id: Int): ActionResult =
        database.withTransaction {
            val borrowing = borrowingDao.getById(id)
                ?: return@withTransaction ActionResult(false, "Peminjaman tidak ditemukan.")

            if (borrowing.status != BorrowStatus.DISETUJUI) {
                return@withTransaction ActionResult(false, "Buku ini tidak sedang dipinjam.")
            }

            bookDao.increaseStock(borrowing.bookId)
            borrowingDao.update(
                borrowing.copy(
                    status = BorrowStatus.DIKEMBALIKAN,
                    returnedAt = System.currentTimeMillis()
                )
            )
            ActionResult(true, "Buku dikembalikan. Stok buku bertambah 1.")
        }
}