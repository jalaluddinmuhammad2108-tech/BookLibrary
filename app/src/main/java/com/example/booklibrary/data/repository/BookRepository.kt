package com.example.booklibrary.data.repository

import com.example.booklibrary.data.dao.BookDao
import com.example.booklibrary.data.local.DummyData
import com.example.booklibrary.model.Book
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BookRepository(
    private val dao: BookDao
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
    }
}