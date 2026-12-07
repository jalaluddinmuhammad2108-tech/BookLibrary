package com.example.booklibrary.data.repository

import androidx.room.withTransaction
import com.example.booklibrary.data.dao.BorrowingDao
import com.example.booklibrary.data.dao.UserDao
import com.example.booklibrary.data.entity.UserEntity
import com.example.booklibrary.data.local.AppDatabase
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.LoanRules
import com.example.booklibrary.model.Member
import com.example.booklibrary.model.MembershipStatus
import com.example.booklibrary.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MemberRepository(
    private val database: AppDatabase,
    private val userDao: UserDao,
    private val borrowingDao: BorrowingDao
) {
    val members: Flow<List<Member>> =
        userDao.observeStudents().map { list -> list.map { it.toMember() } }

    private suspend fun findStudent(id: Int): UserEntity? =
        userDao.getById(id)?.takeIf { it.role == UserRole.MAHASISWA }

    suspend fun approve(id: Int): ActionResult =
        database.withTransaction {
            val account = findStudent(id)
                ?: return@withTransaction ActionResult(false, "Anggota tidak ditemukan.")

            if (account.status != MembershipStatus.PENDING &&
                account.status != MembershipStatus.REJECTED
            ) {
                return@withTransaction ActionResult(
                    false,
                    "Hanya pendaftaran yang menunggu atau ditolak yang dapat disetujui."
                )
            }

            userDao.update(account.copy(status = MembershipStatus.ACTIVE))
            ActionResult(true, "${account.fullName} disetujui dan kini berstatus aktif.")
        }

    suspend fun reject(id: Int): ActionResult =
        database.withTransaction {
            val account = findStudent(id)
                ?: return@withTransaction ActionResult(false, "Anggota tidak ditemukan.")

            if (account.status != MembershipStatus.PENDING) {
                return@withTransaction ActionResult(
                    false,
                    "Hanya pendaftaran yang menunggu verifikasi yang dapat ditolak."
                )
            }

            userDao.update(account.copy(status = MembershipStatus.REJECTED))
            ActionResult(true, "Pendaftaran ${account.fullName} ditolak.")
        }

    suspend fun deactivate(id: Int): ActionResult =
        database.withTransaction {
            val account = findStudent(id)
                ?: return@withTransaction ActionResult(false, "Anggota tidak ditemukan.")

            if (account.status != MembershipStatus.ACTIVE) {
                return@withTransaction ActionResult(
                    false,
                    "Hanya anggota yang berstatus aktif yang dapat dinonaktifkan."
                )
            }

            userDao.update(account.copy(status = MembershipStatus.INACTIVE))
            ActionResult(
                true,
                "Akun ${account.fullName} dinonaktifkan. Tidak dapat masuk atau meminjam buku."
            )
        }

    suspend fun activate(id: Int): ActionResult =
        database.withTransaction {
            val account = findStudent(id)
                ?: return@withTransaction ActionResult(false, "Anggota tidak ditemukan.")

            if (account.status != MembershipStatus.INACTIVE) {
                return@withTransaction ActionResult(
                    false,
                    "Hanya anggota yang dinonaktifkan yang dapat diaktifkan kembali."
                )
            }

            userDao.update(account.copy(status = MembershipStatus.ACTIVE))
            ActionResult(true, "Akun ${account.fullName} diaktifkan kembali.")
        }

    suspend fun delete(id: Int): ActionResult =
        database.withTransaction {
            val account = findStudent(id)
                ?: return@withTransaction ActionResult(false, "Anggota tidak ditemukan.")

            if (borrowingDao.countOpenByBorrower(account.username) > 0) {
                return@withTransaction ActionResult(
                    false,
                    "${account.fullName} masih memiliki permintaan atau peminjaman aktif, " +
                            "akun tidak dapat dihapus."
                )
            }

            val unpaidFine = borrowingDao.unpaidFineTotal(account.username)
            if (unpaidFine > 0) {
                return@withTransaction ActionResult(
                    false,
                    "${account.fullName} masih memiliki denda ${LoanRules.formatRupiah(unpaidFine)} " +
                            "yang belum lunas, akun tidak dapat dihapus."
                )
            }

            userDao.delete(id)
            ActionResult(
                true,
                "Akun ${account.fullName} dihapus. Riwayat peminjamannya tetap tersimpan."
            )
        }
}