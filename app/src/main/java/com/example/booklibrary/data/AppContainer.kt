package com.example.booklibrary.data

import android.content.Context
import com.example.booklibrary.data.local.AppDatabase
import com.example.booklibrary.data.local.CoverSeeder
import com.example.booklibrary.data.local.CoverStorage
import com.example.booklibrary.data.repository.AuthRepository
import com.example.booklibrary.data.repository.BookRepository
import com.example.booklibrary.data.repository.BorrowingRepository
import com.example.booklibrary.data.repository.CategoryRepository
import com.example.booklibrary.data.repository.MemberRepository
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

    lateinit var authRepository: AuthRepository
        private set

    lateinit var memberRepository: MemberRepository
        private set

    lateinit var coverStorage: CoverStorage
        private set

    fun init(context: Context) {
        if (::database.isInitialized) return

        val appContext = context.applicationContext

        database = AppDatabase.create(appContext)
        coverStorage = CoverStorage(appContext)
        bookRepository = BookRepository(
            database = database,
            dao = database.bookDao(),
            borrowingDao = database.borrowingDao(),
            categoryDao = database.categoryDao()
        )
        borrowingRepository = BorrowingRepository(
            database = database,
            bookDao = database.bookDao(),
            borrowingDao = database.borrowingDao(),
            userDao = database.userDao()
        )
        categoryRepository = CategoryRepository(
            database = database,
            categoryDao = database.categoryDao(),
            bookDao = database.bookDao()
        )
        authRepository = AuthRepository(
            database = database,
            userDao = database.userDao()
        )
        memberRepository = MemberRepository(
            database = database,
            userDao = database.userDao(),
            borrowingDao = database.borrowingDao()
        )
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            bookRepository.seedIfEmpty()
            CoverSeeder.install(appContext, database.bookDao())
            authRepository.seedDefaultAccounts()
        }
    }
}