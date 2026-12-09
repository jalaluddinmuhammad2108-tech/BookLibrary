package com.example.booklibrary.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booklibrary.data.AppContainer
import com.example.booklibrary.data.repository.BorrowingRepository
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.Borrowing
import com.example.booklibrary.model.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BorrowingViewModel(
    private val repository: BorrowingRepository = AppContainer.borrowingRepository
) : ViewModel() {

    val borrowings: StateFlow<List<Borrowing>> = repository.borrowings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun requestBorrow(bookId: Int, user: User, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch { onResult(repository.requestBorrow(bookId, user)) }
    }
    fun cancelRequest(id: Int, user: User, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch { onResult(repository.cancelRequest(id, user)) }
    }

    fun approve(id: Int, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch { onResult(repository.approve(id)) }
    }

    fun reject(id: Int, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch { onResult(repository.reject(id)) }
    }
    fun returnBook(
        id: Int,
        confirmedFine: Long,
        paidNow: Boolean,
        onResult: (ActionResult) -> Unit
    ) {
        viewModelScope.launch { onResult(repository.returnBook(id, confirmedFine, paidNow)) }
    }

    fun payFine(id: Int, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch { onResult(repository.payFine(id)) }
    }
}