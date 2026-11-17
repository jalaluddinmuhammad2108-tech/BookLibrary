package com.example.booklibrary.ui.screens.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.data.repository.SampleBooks
import com.example.booklibrary.ui.components.BookCover
import com.example.booklibrary.ui.components.ScreenScaffold
import androidx.compose.foundation.layout.padding

@Composable
fun BookDetailScreen(
    bookId: Int,
    onBack: () -> Unit
) {
    val book = remember(bookId) { SampleBooks.findById(bookId) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    ScreenScaffold(title = "Detail Buku", onBack = onBack) {
        if (book == null) {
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
            BookCover(book = book, width = 140.dp, height = 200.dp)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = book.title,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "oleh ${book.author}",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Kategori: ${book.category}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (book.isAvailable) "Stok tersedia: ${book.stock}" else "Stok habis",
                style = MaterialTheme.typography.labelLarge,
                color = if (book.isAvailable) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = book.description,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth()
            )
        }

        infoMessage?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Button(
            onClick = { infoMessage = "Proses peminjaman dibuat di Tahap 5." },
            enabled = book.isAvailable,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (book.isAvailable) "Pinjam Buku" else "Stok Habis")
        }
    }
}