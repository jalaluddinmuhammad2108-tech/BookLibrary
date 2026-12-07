package com.example.booklibrary.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booklibrary.data.AppContainer
import com.example.booklibrary.data.repository.MemberRepository
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.Member
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MembersUiState(
    val members: List<Member> = emptyList(),
    val isLoading: Boolean = true
)

class VerifyMembersViewModel(
    private val repository: MemberRepository = AppContainer.memberRepository
) : ViewModel() {

    val uiState: StateFlow<MembersUiState> = repository.members
        .map { MembersUiState(members = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MembersUiState()
        )

    fun approve(id: Int, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch { onResult(repository.approve(id)) }
    }

    fun reject(id: Int, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch { onResult(repository.reject(id)) }
    }

    fun deactivate(id: Int, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch { onResult(repository.deactivate(id)) }
    }

    fun activate(id: Int, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch { onResult(repository.activate(id)) }
    }

    fun delete(id: Int, onResult: (ActionResult) -> Unit) {
        viewModelScope.launch { onResult(repository.delete(id)) }
    }
}