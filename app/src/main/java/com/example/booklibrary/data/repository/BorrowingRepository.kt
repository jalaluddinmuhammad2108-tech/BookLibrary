package com.example.booklibrary.data.repository

import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.BorrowStatus
import com.example.booklibrary.model.Borrowing
import com.example.booklibrary.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BorrowingRepository(
    private val bookRepository: BookRepository
) {
    private val _borrowings = MutableStateFlow<List<Borrowing>>(emptyList())
    val borrowings: StateFlow<List<Borrowing>> = _borrowings.asStateFlow()

    private var nextId = 1

    fun requestBorrow(bookId: Int, user: User): ActionResult {
        val book = bookRepository.findById(bookId)
            ?: return ActionResult(false, "Buku tidak ditemukan.")

        if (!book.isAvailable) {
            return ActionResult(false, "Stok buku habis, tidak dapat dipinjam.")
        }

        val alreadyRequested = _borrowings.value.any {
            it.bookId == bookId &&
                    it.borrowerUsername == user.username &&
                    (it.status == BorrowStatus.MENUNGGU || it.status == BorrowStatus.DISETUJUI)
        }
        if (alreadyRequested) {
            return ActionResult(false, "Anda sudah mengajukan atau sedang meminjam buku ini.")
        }

        val borrowing = Borrowing(
            id = nextId++,
            bookId = book.id,
            bookTitle = book.title,
            borrowerUsername = user.username,
            borrowerName = user.fullName,
            status = BorrowStatus.MENUNGGU,
            requestedAt = System.currentTimeMillis()
        )
        _borrowings.update { listOf(borrowing) + it }
        return ActionResult(true, "Permintaan peminjaman dikirim. Menunggu persetujuan petugas.")
    }

    fun approve(id: Int): ActionResult {
        val borrowing = _borrowings.value.firstOrNull { it.id == id }
            ?: return ActionResult(false, "Permintaan tidak ditemukan.")

        if (borrowing.status != BorrowStatus.MENUNGGU) {
            return ActionResult(false, "Permintaan ini sudah diproses.")
        }

        // Validasi stok dilakukan lagi di sini, karena beberapa permintaan
        // untuk buku yang sama bisa menunggu bersamaan.
        if (!bookRepository.decreaseStock(borrowing.bookId)) {
            return ActionResult(false, "Stok habis, permintaan tidak dapat disetujui.")
        }

        updateStatus(id, BorrowStatus.DISETUJUI)
        return ActionResult(true, "Permintaan disetujui. Stok buku berkurang 1.")
    }

    fun reject(id: Int): ActionResult {
        val borrowing = _borrowings.value.firstOrNull { it.id == id }
            ?: return ActionResult(false, "Permintaan tidak ditemukan.")

        if (borrowing.status != BorrowStatus.MENUNGGU) {
            return ActionResult(false, "Permintaan ini sudah diproses.")
        }

        updateStatus(id, BorrowStatus.DITOLAK)
        return ActionResult(true, "Permintaan ditolak.")
    }

    private fun updateStatus(id: Int, status: BorrowStatus) {
        _borrowings.update { list ->
            list.map { if (it.id == id) it.copy(status = status) else it }
        }
    }
}