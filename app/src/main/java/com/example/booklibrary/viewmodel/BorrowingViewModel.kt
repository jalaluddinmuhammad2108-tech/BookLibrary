package com.example.booklibrary.viewmodel

import androidx.lifecycle.ViewModel
import com.example.booklibrary.data.AppContainer
import com.example.booklibrary.data.repository.BorrowingRepository
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.Borrowing
import com.example.booklibrary.model.User
import kotlinx.coroutines.flow.StateFlow

class BorrowingViewModel (
    private val repository: BorrowingRepository = AppContainer.borrowingRepository
) : ViewModel() {
    val borrowings : StateFlow<List<Borrowing>> = repository.borrowings
    fun requestBorrow(bookId: Int, user: User): ActionResult =
        repository.requestBorrow(bookId, user)
    fun approve(id: Int): ActionResult = repository.approve(id)
    fun reject(id: Int): ActionResult = repository.reject(id)
}