package com.example.booklibrary.ui.screens.borrowing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.User
import com.example.booklibrary.model.UserRole
import com.example.booklibrary.ui.components.BorrowingCard
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.viewmodel.BorrowingViewModel

@Composable
fun HistoryScreen(
    user: User?,
    borrowingViewModel: BorrowingViewModel,
    onBack: () -> Unit
) {
    val borrowings by borrowingViewModel.borrowings.collectAsState()
    val isStaff = user?.role == UserRole.PETUGAS

    val history = if (isStaff) {
        borrowings
    } else {
        borrowings.filter { it.borrowerUsername == user?.username }
    }

    ScreenScaffold(title = "Riwayat Peminjaman", onBack = onBack) {
        if (history.isEmpty()) {
            Text("Belum ada riwayat peminjaman.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history, key = { it.id }) { borrowing ->
                    BorrowingCard(borrowing = borrowing, showBorrower = isStaff)
                }
            }
        }
    }
}