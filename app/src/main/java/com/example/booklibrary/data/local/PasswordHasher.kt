package com.example.booklibrary.data.local

import android.os.Build
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {

    private const val SALT_BYTES = 16
    private const val KEY_BITS = 256
    private const val PBKDF2_SHA256 = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_SHA1 = "PBKDF2WithHmacSHA1"
    private const val ITERATIONS_SHA256 = 310_000
    private const val ITERATIONS_SHA1 = 600_000

    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val algorithm =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) PBKDF2_SHA256 else PBKDF2_SHA1
        val iterations =
            if (algorithm == PBKDF2_SHA256) ITERATIONS_SHA256 else ITERATIONS_SHA1

        val derived = derive(password, salt, algorithm, iterations)
        return listOf(algorithm, iterations.toString(), encode(salt), encode(derived))
            .joinToString(":")
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 4) return false

        return try {
            val algorithm = parts[0]
            val iterations = parts[1].toIntOrNull() ?: return false
            val salt = decode(parts[2])
            val expected = decode(parts[3])
            val actual = derive(password, salt, algorithm, iterations)
            MessageDigest.isEqual(expected, actual)
        } catch (e: Exception) {
            false
        }
    }
    private fun derive(
        password: String,
        salt: ByteArray,
        algorithm: String,
        iterations: Int
    ): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(algorithm).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
    private fun encode(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun decode(text: String): ByteArray =
        Base64.decode(text, Base64.NO_WRAP)
}