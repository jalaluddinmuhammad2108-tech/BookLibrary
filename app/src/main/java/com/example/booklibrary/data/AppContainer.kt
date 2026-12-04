package com.example.booklibrary.data

import android.content.Context
import com.example.booklibrary.data.local.AppDatabase
import com.example.booklibrary.data.local.CoverStorage
import com.example.booklibrary.data.repository.BookRepository
import com.example.booklibrary.data.repository.BorrowingRepository
import com.example.booklibrary.data.repository.CategoryRepository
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

    lateinit var categoryRepository: CategoryRepository
        private set

    lateinit var coverStorage: CoverStorage
        private set

    fun init(context: Context) {
        if (::database.isInitialized) return

        database = AppDatabase.create(context)
        coverStorage = CoverStorage(context.applicationContext)
        bookRepository = BookRepository(
            database = database,
            dao = database.bookDao(),
            borrowingDao = database.borrowingDao(),
            categoryDao = database.categoryDao()
        )
        borrowingRepository = BorrowingRepository(
            database = database,
            bookDao = database.bookDao(),
            borrowingDao = database.borrowingDao()
        )
        categoryRepository = CategoryRepository(
            database = database,
            categoryDao = database.categoryDao(),
            bookDao = database.bookDao()
        )
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            bookRepository.seedIfEmpty()
        }
    }
}