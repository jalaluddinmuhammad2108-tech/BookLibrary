package com.example.booklibrary.ui.screens.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.User
import com.example.booklibrary.model.UserRole
import com.example.booklibrary.ui.components.BookCover
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.viewmodel.BookViewModel
import com.example.booklibrary.viewmodel.BorrowingViewModel

@Composable
fun BookDetailScreen(
    bookId: Int,
    user: User?,
    bookViewModel: BookViewModel,
    borrowingViewModel: BorrowingViewModel,
    onBack: () -> Unit
) {
    val bookFlow = remember(bookId) { bookViewModel.observeBook(bookId) }
    val book by bookFlow.collectAsState(initial = bookViewModel.getBook(bookId))
    val currentBook = book

    var infoMessage by remember { mutableStateOf<String?>(null) }
    var infoIsSuccess by remember { mutableStateOf(false) }

    ScreenScaffold(title = "Detail Buku", onBack = onBack) {
        if (currentBook == null) {
            Text("Buku tidak ditemukan.")
            return@ScreenScaffold
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BookCover(book = currentBook, width = 140.dp, height = 200.dp)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = currentBook.title,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "oleh ${currentBook.author}",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Kategori: ${currentBook.category}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (currentBook.isAvailable) {
                    "Stok tersedia: ${currentBook.stock}"
                } else {
                    "Stok habis"
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (currentBook.isAvailable) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = currentBook.description,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth()
            )
        }

        infoMessage?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = if (infoIsSuccess) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (user != null && user.role == UserRole.MAHASISWA) {
            Button(
                onClick = {
                    val result = borrowingViewModel.requestBorrow(currentBook.id, user)
                    infoMessage = result.message
                    infoIsSuccess = result.success
                },
                enabled = currentBook.isAvailable,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (currentBook.isAvailable) "Pinjam Buku" else "Stok Habis")
            }
        } else {
            Text(
                text = "Hanya mahasiswa yang dapat mengajukan peminjaman.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}