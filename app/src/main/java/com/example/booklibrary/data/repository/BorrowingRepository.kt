package com.example.booklibrary.data.repository

import androidx.room.withTransaction
import com.example.booklibrary.data.dao.BookDao
import com.example.booklibrary.data.dao.BorrowingDao
import com.example.booklibrary.data.dao.UserDao
import com.example.booklibrary.data.entity.BorrowingEntity
import com.example.booklibrary.data.local.AppDatabase
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.BorrowStatus
import com.example.booklibrary.model.Borrowing
import com.example.booklibrary.model.LoanRules
import com.example.booklibrary.model.MembershipStatus
import com.example.booklibrary.model.User
import com.example.booklibrary.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BorrowingRepository(
    private val database: AppDatabase,
    private val bookDao: BookDao,
    private val borrowingDao: BorrowingDao,
    private val userDao: UserDao
) {
    val borrowings: Flow<List<Borrowing>> =
        borrowingDao.observeAll().map { list -> list.map { it.toModel() } }

    suspend fun requestBorrow(bookId: Int, user: User): ActionResult =
        database.withTransaction {
            // Status akun dibaca ulang dari database, bukan dipercaya dari sesi login.
            val account = userDao.getById(user.id)
            if (account == null || account.role != UserRole.MAHASISWA) {
                return@withTransaction ActionResult(
                    false,
                    "Hanya akun mahasiswa yang dapat meminjam buku."
                )
            }
            when (account.status) {
                MembershipStatus.ACTIVE -> Unit
                MembershipStatus.PENDING -> return@withTransaction ActionResult(
                    false,
                    "Akun Anda belum diverifikasi petugas, belum dapat meminjam buku."
                )
                MembershipStatus.REJECTED -> return@withTransaction ActionResult(
                    false,
                    "Pendaftaran akun Anda ditolak, tidak dapat meminjam buku."
                )
                MembershipStatus.INACTIVE -> return@withTransaction ActionResult(
                    false,
                    "Akun Anda dinonaktifkan petugas, tidak dapat meminjam buku."
                )
            }
            val unpaidFine = borrowingDao.unpaidFineTotal(user.username)
            if (unpaidFine > 0) {
                return@withTransaction ActionResult(
                    false,
                    "Anda masih memiliki denda ${LoanRules.formatRupiah(unpaidFine)} yang belum lunas. " +
                            "Peminjaman diblokir sampai denda dilunasi di petugas perpustakaan."
                )
            }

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
            ActionResult(
                true,
                "Permintaan peminjaman dikirim. Lama peminjaman ${LoanRules.LOAN_DAYS} hari " +
                        "sejak disetujui petugas, denda ${LoanRules.formatRupiah(LoanRules.FINE_PER_DAY)} " +
                        "per hari keterlambatan."
            )
        }
    suspend fun cancelRequest(id: Int, user: User): ActionResult =
        database.withTransaction {
            val borrowing = borrowingDao.getById(id)
                ?: return@withTransaction ActionResult(false, "Pengajuan tidak ditemukan.")

            if (borrowing.borrowerUsername != user.username) {
                return@withTransaction ActionResult(
                    false,
                    "Anda hanya dapat membatalkan pengajuan milik sendiri."
                )
            }

            when (borrowing.status) {
                BorrowStatus.MENUNGGU -> Unit
                BorrowStatus.DISETUJUI -> return@withTransaction ActionResult(
                    false,
                    "Peminjaman ini sudah disetujui petugas sehingga tidak dapat dibatalkan. " +
                            "Kembalikan bukunya ke petugas perpustakaan."
                )
                else -> return@withTransaction ActionResult(
                    false,
                    "Pengajuan ini sudah diproses, tidak dapat dibatalkan."
                )
            }

            borrowingDao.update(borrowing.copy(status = BorrowStatus.DIBATALKAN))
            ActionResult(true, "Pengajuan peminjaman \"${borrowing.bookTitle}\" dibatalkan.")
        }
    suspend fun approve(id: Int): ActionResult =
        database.withTransaction {
            val borrowing = borrowingDao.getById(id)
                ?: return@withTransaction ActionResult(false, "Permintaan tidak ditemukan.")

            if (borrowing.status != BorrowStatus.MENUNGGU) {
                return@withTransaction ActionResult(false, "Permintaan ini sudah diproses.")
            }
            val borrower = userDao.findByUsername(borrowing.borrowerUsername)
            if (borrower == null || borrower.status != MembershipStatus.ACTIVE) {
                return@withTransaction ActionResult(
                    false,
                    "Akun peminjam tidak aktif, permintaan tidak dapat disetujui."
                )
            }
            val unpaidFine = borrowingDao.unpaidFineTotal(borrowing.borrowerUsername)
            if (unpaidFine > 0) {
                return@withTransaction ActionResult(
                    false,
                    "Peminjam masih memiliki denda ${LoanRules.formatRupiah(unpaidFine)} " +
                            "yang belum lunas, permintaan tidak dapat disetujui."
                )
            }
            if (bookDao.decreaseStock(borrowing.bookId) == 0) {
                return@withTransaction ActionResult(
                    false,
                    "Stok habis, permintaan tidak dapat disetujui."
                )
            }

            val now = System.currentTimeMillis()
            val dueAt = LoanRules.dueDateFor(now)
            borrowingDao.update(
                borrowing.copy(
                    status = BorrowStatus.DISETUJUI,
                    borrowedAt = now,
                    dueAt = dueAt
                )
            )
            ActionResult(
                true,
                "Permintaan disetujui. Stok buku berkurang 1. " +
                        "Jatuh tempo: ${LoanRules.formatDate(dueAt)}."
            )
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
    suspend fun returnBook(id: Int, confirmedFine: Long, paidNow: Boolean): ActionResult =
        database.withTransaction {
            val borrowing = borrowingDao.getById(id)
                ?: return@withTransaction ActionResult(false, "Peminjaman tidak ditemukan.")

            if (borrowing.status != BorrowStatus.DISETUJUI) {
                return@withTransaction ActionResult(false, "Buku ini tidak sedang dipinjam.")
            }

            val now = System.currentTimeMillis()
            val dueAt = borrowing.dueAt ?: LoanRules.dueDateFor(borrowing.requestedAt)
            val lateDays = LoanRules.lateDays(dueAt, now)
            val fine = LoanRules.fineFor(lateDays)

            if (fine != confirmedFine) {
                return@withTransaction ActionResult(
                    false,
                    "Denda berubah menjadi ${LoanRules.formatRupiah(fine)} karena tanggal berganti. " +
                            "Buka ulang proses pengembalian untuk mengonfirmasi."
                )
            }

            val finePaidAt = if (fine > 0 && paidNow) now else null

            bookDao.increaseStock(borrowing.bookId)
            borrowingDao.update(
                borrowing.copy(
                    status = BorrowStatus.DIKEMBALIKAN,
                    returnedAt = now,
                    lateDays = lateDays,
                    fineAmount = fine,
                    finePaidAt = finePaidAt
                )
            )

            val message = when {
                fine == 0L ->
                    "Buku dikembalikan tepat waktu, denda Rp0. Stok buku bertambah 1."
                finePaidAt != null ->
                    "Buku dikembalikan terlambat $lateDays hari. Denda ${LoanRules.formatRupiah(fine)} " +
                            "sudah dibayar lunas. Stok buku bertambah 1."
                else ->
                    "Buku dikembalikan terlambat $lateDays hari. Denda ${LoanRules.formatRupiah(fine)} " +
                            "belum lunas, peminjaman mahasiswa diblokir sampai denda dibayar. " +
                            "Stok buku bertambah 1."
            }
            ActionResult(true, message)
        }
    suspend fun payFine(id: Int): ActionResult =
        database.withTransaction {
            val borrowing = borrowingDao.getById(id)
                ?: return@withTransaction ActionResult(false, "Data denda tidak ditemukan.")

            if (borrowing.fineAmount <= 0) {
                return@withTransaction ActionResult(false, "Peminjaman ini tidak memiliki denda.")
            }
            if (borrowing.finePaidAt != null) {
                return@withTransaction ActionResult(false, "Denda ini sudah lunas.")
            }

            borrowingDao.update(borrowing.copy(finePaidAt = System.currentTimeMillis()))
            ActionResult(
                true,
                "Pembayaran denda ${LoanRules.formatRupiah(borrowing.fineAmount)} dari " +
                        "${borrowing.borrowerName} dicatat. Denda lunas."
            )
        }
}