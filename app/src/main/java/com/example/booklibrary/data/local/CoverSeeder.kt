package com.example.booklibrary.data.local

import android.content.Context
import com.example.booklibrary.data.dao.BookDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object CoverSeeder {

    suspend fun install(context: Context, bookDao: BookDao) {
        withContext(Dispatchers.IO) {
            val withCover = bookDao.getAll().filter { it.coverPath != null }
            if (withCover.isEmpty()) return@withContext

            val coversDir = File(context.filesDir, "covers").also { it.mkdirs() }

            for (book in withCover) {
                val oldPath = book.coverPath ?: continue
                val fileName = File(oldPath).name
                val target = File(coversDir, fileName)

                if (!target.exists()) {
                    try {
                        context.assets.open("covers/$fileName").use { input ->
                            FileOutputStream(target).use { output -> input.copyTo(output) }
                        }
                    } catch (e: Exception) {
                        // Foto tidak ada di assets atau gagal disalin: buang sisa file setengah jadi.
                        target.delete()
                        continue
                    }
                }

                if (target.absolutePath != oldPath) {
                    bookDao.update(book.copy(coverPath = target.absolutePath))
                }
            }
        }
    }
}