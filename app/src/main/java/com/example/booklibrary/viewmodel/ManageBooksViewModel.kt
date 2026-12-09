package com.example.booklibrary.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booklibrary.data.AppContainer
import com.example.booklibrary.data.local.CoverStorage
import com.example.booklibrary.data.repository.BookRepository
import com.example.booklibrary.data.repository.CategoryRepository
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.Book
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ManageBooksViewModel(
    private val repository: BookRepository = AppContainer.bookRepository,
    private val coverStorage: CoverStorage = AppContainer.coverStorage,
    categoryRepository: CategoryRepository = AppContainer.categoryRepository
) : ViewModel() {

    val books: StateFlow<List<Book>> = repository.books.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )
    val categoryNames: StateFlow<List<String>> = categoryRepository.categories
        .map { list -> list.map { it.name } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun saveBook(
        id: Int?,
        title: String,
        author: String,
        category: String,
        publisher: String,
        yearText: String,
        pagesText: String,
        isbn: String,
        description: String,
        stockText: String,
        coverUri: Uri?,
        removeCover: Boolean,
        onResult: (ActionResult) -> Unit
    ) {
        val year = yearText.trim().toIntOrNull()
        val pages = pagesText.trim().toIntOrNull()
        val stock = stockText.trim().toIntOrNull()

        viewModelScope.launch {
            val oldPath = if (id != null) repository.findById(id)?.coverPath else null

            var newPath: String? = oldPath
            var savedNewFile = false

            if (coverUri != null) {
                newPath = coverStorage.saveFromUri(coverUri)
                if (newPath == null) {
                    onResult(ActionResult(false, "Foto tidak dapat dibaca. Pilih foto lain."))
                    return@launch
                }
                savedNewFile = true
            } else if (removeCover) {
                newPath = null
            }

            val result = if (id == null) {
                repository.addBook(
                    title, author, category, publisher, year, pages, isbn,
                    description, stock, newPath
                )
            } else {
                repository.updateBook(
                    id, title, author, category, publisher, year, pages, isbn,
                    description, stock, newPath
                )
            }

            if (result.success) {
                if (oldPath != null && oldPath != newPath) {
                    coverStorage.delete(oldPath)
                }
            } else if (savedNewFile) {
                coverStorage.delete(newPath)
            }

            onResult(result)
        }
    }

    fun deleteBook(id: Int, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch {
            val coverPath = repository.findById(id)?.coverPath
            val result = repository.deleteBook(id)
            if (result.success) {
                coverStorage.delete(coverPath)
            }
            onResult(result)
        }
    }
}