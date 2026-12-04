package com.example.booklibrary.ui.screens.borrowing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.BorrowStatus
import com.example.booklibrary.model.User
import com.example.booklibrary.model.UserRole
import com.example.booklibrary.ui.components.BorrowingCard
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.viewmodel.BorrowingViewModel

@Composable
fun BorrowingScreen(
    user: User?,
    borrowingViewModel: BorrowingViewModel,
    onBack: () -> Unit
) {
    val borrowings by borrowingViewModel.borrowings.collectAsState()
    var message by remember { mutableStateOf<String?>(null) }
    var messageIsSuccess by remember { mutableStateOf(true) }
    val isStaff = user?.role == UserRole.PETUGAS

    val showResult: (ActionResult) -> Unit = { result ->
        message = result.message
        messageIsSuccess = result.success
    }

    ScreenScaffold(
        title = if (isStaff) "Permintaan Peminjaman" else "Peminjaman Saya",
        onBack = onBack
    ) {
        if (isStaff) {
            val pending = borrowings.filter { it.status == BorrowStatus.MENUNGGU }
            val active = borrowings.filter { it.status == BorrowStatus.DISETUJUI }

            message?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (messageIsSuccess) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "Permintaan Menunggu (${pending.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (pending.isEmpty()) {
                    item { Text("Tidak ada permintaan baru.") }
                }
                items(pending, key = { it.id }) { borrowing ->
                    BorrowingCard(borrowing = borrowing, showBorrower = true) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Button(onClick = {
                                borrowingViewModel.approve(borrowing.id) { result ->
                                    showResult(result)
                                }
                            }) {
                                Text("Setujui")
                            }
                            OutlinedButton(onClick = {
                                borrowingViewModel.reject(borrowing.id) { result ->
                                    showResult(result)
                                }
                            }) {
                                Text("Tolak")
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Peminjaman Aktif (${active.size})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                if (active.isEmpty()) {
                    item { Text("Belum ada peminjaman aktif.") }
                }
                items(active, key = { it.id }) { borrowing ->
                    BorrowingCard(borrowing = borrowing, showBorrower = true) {
                        Button(
                            onClick = {
                                borrowingViewModel.returnBook(borrowing.id) { result ->
                                    showResult(result)
                                }
                            },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Tandai Dikembalikan")
                        }
                    }
                }
            }
        } else {
            val mine = borrowings.filter {
                it.borrowerUsername == user?.username &&
                        (it.status == BorrowStatus.MENUNGGU || it.status == BorrowStatus.DISETUJUI)
            }

            if (mine.isEmpty()) {
                Text("Belum ada permintaan atau peminjaman aktif.")
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(mine, key = { it.id }) { borrowing ->
                        BorrowingCard(borrowing = borrowing)
                    }
                }
            }
        }
    }
}