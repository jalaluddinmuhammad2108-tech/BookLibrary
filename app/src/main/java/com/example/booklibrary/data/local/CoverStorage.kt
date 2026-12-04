package com.example.booklibrary.data.local

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class CoverStorage(private val context: Context) {

    private val directory: File
        get() = File(context.filesDir, "covers").also { it.mkdirs() }

    suspend fun saveFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val bitmap = ImageUtils.decodeUri(context, uri, MAX_SIDE, MAX_SIDE)
                ?: return@withContext null

            val file = File(directory, "cover_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)
            }
            bitmap.recycle()
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    suspend fun delete(path: String?): Unit = withContext(Dispatchers.IO) {
        if (path == null) return@withContext
        val file = File(path)
        if (file.parentFile == directory) {
            file.delete()
        }
    }

    private companion object {
        const val MAX_SIDE = 800
    }
}