package com.example.booklibrary.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.Book
import com.example.booklibrary.ui.components.BookCover
import com.example.booklibrary.ui.components.BookFormDialog
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.viewmodel.ManageBooksViewModel

@Composable
fun ManageBooksScreen(
    viewModel: ManageBooksViewModel,
    onBack: () -> Unit
) {
    val books by viewModel.books.collectAsState()
    val categoryNames by viewModel.categoryNames.collectAsState()

    // Status layar memakai rememberSaveable agar dialog dan pesan bertahan saat layar diputar.
    // Buku yang sedang diubah atau dihapus disimpan sebagai id, lalu dicari lagi dari daftar.
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var messageIsSuccess by rememberSaveable { mutableStateOf(true) }
    var showForm by rememberSaveable { mutableStateOf(false) }
    var editingBookId by rememberSaveable { mutableStateOf<Int?>(null) }
    var formError by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingBookId by rememberSaveable { mutableStateOf<Int?>(null) }

    val editingBook = books.firstOrNull { it.id == editingBookId }
    val deletingBook = books.firstOrNull { it.id == deletingBookId }

    val showResult: (ActionResult) -> Unit = { result ->
        message = result.message
        messageIsSuccess = result.success
    }

    ScreenScaffold(title = "Kelola Buku", onBack = onBack) {
        Button(
            onClick = {
                editingBookId = null
                formError = null
                showForm = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Tambah Buku")
        }

        message?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = if (messageIsSuccess) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Text(
            text = "Total ${books.size} buku",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(books, key = { it.id }) { book ->
                ManageBookItem(
                    book = book,
                    onEdit = {
                        editingBookId = book.id
                        formError = null
                        showForm = true
                    },
                    onDelete = { deletingBookId = book.id }
                )
            }
        }
    }

    // Saat mode ubah dipulihkan setelah layar diputar, tunggu sampai daftar buku
    // terbaca supaya isian yang sudah diketik tidak tertimpa data lama.
    if (showForm && (editingBookId == null || editingBook != null)) {
        BookFormDialog(
            initial = editingBook,
            categories = categoryNames,
            errorMessage = formError,
            onDismiss = {
                showForm = false
                formError = null
            },
            onSave = { title, author, category, description, stock, coverUri, removeCover ->
                viewModel.saveBook(
                    id = editingBookId,
                    title = title,
                    author = author,
                    category = category,
                    description = description,
                    stockText = stock,
                    coverUri = coverUri,
                    removeCover = removeCover
                ) { result ->
                    if (result.success) {
                        showForm = false
                        formError = null
                        editingBookId = null
                        showResult(result)
                    } else {
                        formError = result.message
                    }
                }
            }
        )
    }

    deletingBook?.let { book ->
        AlertDialog(
            onDismissRequest = { deletingBookId = null },
            title = { Text("Hapus buku?") },
            text = { Text("\"${book.title}\" akan dihapus dari katalog.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteBook(book.id) { result -> showResult(result) }
                    deletingBookId = null
                }) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingBookId = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun ManageBookItem(
    book: Book,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp)) {
            BookCover(book = book, width = 48.dp, height = 68.dp)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${book.category} · Stok ${book.stock}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    TextButton(onClick = onEdit) { Text("Ubah") }
                    TextButton(onClick = onDelete) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}