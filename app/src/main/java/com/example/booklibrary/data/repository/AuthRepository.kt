package com.example.booklibrary.data.repository

import android.util.Patterns
import androidx.room.withTransaction
import com.example.booklibrary.data.dao.UserDao
import com.example.booklibrary.data.entity.UserEntity
import com.example.booklibrary.data.local.AppDatabase
import com.example.booklibrary.data.local.PasswordHasher
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.LoginResult
import com.example.booklibrary.model.MembershipStatus
import com.example.booklibrary.model.UserRole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(
    private val database: AppDatabase,
    private val userDao: UserDao
) {

    suspend fun login(loginId: String, password: String): LoginResult {
        val account = userDao.findByLoginId(loginId.trim())
            ?: return LoginResult.InvalidCredentials

        val passwordOk = withContext(Dispatchers.Default) {
            PasswordHasher.verify(password, account.passwordHash)
        }
        if (!passwordOk) return LoginResult.InvalidCredentials

        return when (account.status) {
            MembershipStatus.ACTIVE -> LoginResult.Success(account.toModel())
            MembershipStatus.PENDING -> LoginResult.Pending
            MembershipStatus.REJECTED -> LoginResult.Rejected
            MembershipStatus.INACTIVE -> LoginResult.Inactive
        }
    }

    suspend fun register(
        fullName: String,
        nim: String,
        email: String,
        studyProgram: String,
        password: String,
        confirmPassword: String
    ): ActionResult {
        val name = fullName.trim().replace(Regex("\\s+"), " ")
        val nimClean = nim.trim()
        val emailClean = email.trim().lowercase()
        val program = studyProgram.trim()

        validate(name, nimClean, emailClean, program, password, confirmPassword)
            ?.let { return ActionResult(false, it) }

        val hash = withContext(Dispatchers.Default) { PasswordHasher.hash(password) }

        return try {
            database.withTransaction {
                if (userDao.countByUsernameOrNim(nimClean) > 0) {
                    return@withTransaction ActionResult(false, "NIM sudah digunakan oleh akun lain.")
                }
                if (userDao.countByEmail(emailClean) > 0) {
                    return@withTransaction ActionResult(false, "Email sudah digunakan oleh akun lain.")
                }

                userDao.insert(
                    UserEntity(
                        username = nimClean,
                        fullName = name,
                        role = UserRole.MAHASISWA,
                        status = MembershipStatus.PENDING,
                        nim = nimClean,
                        email = emailClean,
                        studyProgram = program,
                        passwordHash = hash,
                        createdAt = System.currentTimeMillis()
                    )
                )
                ActionResult(
                    true,
                    "Pendaftaran berhasil. Akun Anda menunggu verifikasi petugas perpustakaan."
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ActionResult(false, "Pendaftaran gagal. NIM atau email mungkin sudah terdaftar.")
        }
    }

    suspend fun seedDefaultAccounts() {
        seedIfMissing("petugas", "Siti Rahayu", UserRole.PETUGAS, "admin123")
        seedIfMissing("mahasiswa", "Budi Santoso", UserRole.MAHASISWA, "123456")
    }

    private suspend fun seedIfMissing(
        username: String,
        fullName: String,
        role: UserRole,
        password: String
    ) {
        if (userDao.countByUsernameOrNim(username) > 0) return

        val hash = withContext(Dispatchers.Default) { PasswordHasher.hash(password) }
        userDao.insert(
            UserEntity(
                username = username,
                fullName = fullName,
                role = role,
                status = MembershipStatus.ACTIVE,
                passwordHash = hash,
                createdAt = System.currentTimeMillis()
            )
        )
    }
    private fun validate(
        name: String,
        nim: String,
        email: String,
        program: String,
        password: String,
        confirmPassword: String
    ): String? = when {
        name.isBlank() -> "Nama lengkap wajib diisi."
        name.length > MAX_TEXT -> "Nama lengkap maksimal $MAX_TEXT karakter."
        nim.isBlank() -> "NIM wajib diisi."
        !NIM_REGEX.matches(nim) -> "NIM harus 5 sampai 20 karakter, hanya huruf dan angka."
        email.isBlank() -> "Email wajib diisi."
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid."
        program.isBlank() -> "Program studi wajib diisi."
        program.length > MAX_TEXT -> "Program studi maksimal $MAX_TEXT karakter."
        password.isEmpty() -> "Password wajib diisi."
        password.length < MIN_PASSWORD -> "Password minimal $MIN_PASSWORD karakter."
        confirmPassword.isEmpty() -> "Konfirmasi password wajib diisi."
        password != confirmPassword -> "Password dan konfirmasi password tidak sama."
        else -> null
    }

    private companion object {
        const val MAX_TEXT = 60
        const val MIN_PASSWORD = 6
        val NIM_REGEX = Regex("^[A-Za-z0-9]{5,20}$")
    }
}