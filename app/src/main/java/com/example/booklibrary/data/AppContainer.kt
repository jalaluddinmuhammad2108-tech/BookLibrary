package com.example.booklibrary.data

import android.content.Context
import com.example.booklibrary.data.local.AppDatabase
import com.example.booklibrary.data.repository.BookRepository
import com.example.booklibrary.data.repository.BorrowingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object AppContainer {

    private lateinit var database: AppDatabase

    lateinit var bookRepository: BookRepository
        private set

    lateinit var borrowingRepository: BorrowingRepository
        private set

    fun init(context: Context) {
        if (::database.isInitialized) return

        database = AppDatabase.create(context)
        bookRepository = BookRepository(database.bookDao())
        borrowingRepository = BorrowingRepository(
            database = database,
            bookDao = database.bookDao(),
            borrowingDao = database.borrowingDao()
        )

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            bookRepository.seedIfEmpty()
        }
    }
}