package com.example.booklibrary.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booklibrary.data.AppContainer
import com.example.booklibrary.data.repository.BookRepository
import com.example.booklibrary.data.repository.CategoryRepository
import com.example.booklibrary.model.ActionResult
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoryItem(
    val id: Int,
    val name: String,
    val bookCount: Int
)
data class CategoriesUiState(
    val items: List<CategoryItem> = emptyList(),
    val isLoading: Boolean = true
)

class ManageCategoriesViewModel(
    private val categoryRepository: CategoryRepository = AppContainer.categoryRepository,
    bookRepository: BookRepository = AppContainer.bookRepository
) : ViewModel() {
    val uiState: StateFlow<CategoriesUiState> = combine(
        categoryRepository.categories,
        bookRepository.books
    ) { categories, books ->
        val counts = books.groupingBy { it.category }.eachCount()
        CategoriesUiState(
            items = categories.map { CategoryItem(it.id, it.name, counts[it.name] ?: 0) },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CategoriesUiState()
    )
    fun saveCategory(id: Int?, name: String, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch {
            val result = if (id == null) {
                categoryRepository.addCategory(name)
            } else {
                categoryRepository.renameCategory(id, name)
            }
            onResult(result)
        }
    }

    fun deleteCategory(id: Int, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch { onResult(categoryRepository.deleteCategory(id)) }
    }
}