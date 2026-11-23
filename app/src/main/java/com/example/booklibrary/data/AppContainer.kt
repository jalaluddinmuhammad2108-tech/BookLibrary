package com.example.booklibrary.data

import com.example.booklibrary.data.repository.BookRepository
import com.example.booklibrary.data.repository.BorrowingRepository

object AppContainer {
    val bookRepository: BookRepository by lazy { BookRepository() }
    val borrowingRepository: BorrowingRepository by lazy { BorrowingRepository(bookRepository) }
}