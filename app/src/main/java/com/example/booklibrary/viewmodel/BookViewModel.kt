package com.example.booklibrary.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booklibrary.data.AppContainer
import com.example.booklibrary.data.repository.BookRepository
import com.example.booklibrary.model.Book
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

const val ALL_CATEGORIES = "Semua"

data class BookUiState(
    val query: String = "",
    val selectedCategory: String = ALL_CATEGORIES,
    val categories: List<String> = listOf(ALL_CATEGORIES),
    val books: List<Book> = emptyList(),
    val totalBooks: Int = 0
)

class BookViewModel(
    private val repository: BookRepository = AppContainer.bookRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow(ALL_CATEGORIES)

    val uiState: StateFlow<BookUiState> = combine(
        repository.books,
        query,
        selectedCategory
    ) { allBooks, q, category ->
        val filtered = allBooks.filter { book ->
            val matchCategory = category == ALL_CATEGORIES || book.category == category
            val matchQuery = q.isBlank() ||
                    book.title.contains(q, ignoreCase = true) ||
                    book.author.contains(q, ignoreCase = true)
            matchCategory && matchQuery
        }
        BookUiState(
            query = q,
            selectedCategory = category,
            categories = listOf(ALL_CATEGORIES) + allBooks.map { it.category }.distinct(),
            books = filtered,
            totalBooks = allBooks.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BookUiState()
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onCategorySelected(category: String) {
        selectedCategory.value = category
    }

    fun getBook(id: Int): Book? = repository.findById(id)

    fun observeBook(id: Int): Flow<Book?> =
        repository.books.map { list -> list.firstOrNull { it.id == id } }
}