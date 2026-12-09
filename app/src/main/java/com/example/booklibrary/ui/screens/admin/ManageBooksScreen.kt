package com.example.booklibrary.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.Book
import com.example.booklibrary.ui.components.AppCard
import com.example.booklibrary.ui.components.BookCover
import com.example.booklibrary.ui.components.BookFormDialog
import com.example.booklibrary.ui.components.BookSearchField
import com.example.booklibrary.ui.components.ChipTone
import com.example.booklibrary.ui.components.HintText
import com.example.booklibrary.ui.components.NoticeBox
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.viewmodel.ManageBooksViewModel

@Composable
fun ManageBooksScreen(
    viewModel: ManageBooksViewModel,
    onBack: () -> Unit
) {
    val books by viewModel.books.collectAsState()
    val categoryNames by viewModel.categoryNames.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var messageIsSuccess by rememberSaveable { mutableStateOf(true) }
    var showForm by rememberSaveable { mutableStateOf(false) }
    var editingBookId by rememberSaveable { mutableStateOf<Int?>(null) }
    var formError by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingBookId by rememberSaveable { mutableStateOf<Int?>(null) }

    val editingBook = books.firstOrNull { it.id == editingBookId }
    val deletingBook = books.firstOrNull { it.id == deletingBookId }

    val shown = books.filter {
        query.isBlank() ||
                it.title.contains(query, ignoreCase = true) ||
                it.author.contains(query, ignoreCase = true)
    }

    val showResult: (ActionResult) -> Unit = { result ->
        message = result.message
        messageIsSuccess = result.success
    }

    ScreenScaffold(
        title = "Kelola Buku",
        subtitle = "Tambah, ubah, atau hapus buku",
        onBack = onBack,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingBookId = null
                    formError = null
                    showForm = true
                },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah Buku") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) {
        BookSearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = "Cari buku..."
        )

        message?.let {
            NoticeBox(
                text = it,
                tone = if (messageIsSuccess) ChipTone.SUCCESS else ChipTone.DANGER,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        Text(
            text = if (query.isBlank()) {
                "Total ${books.size} buku"
            } else {
                "${shown.size} dari ${books.size} buku"
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
        )

        when {
            books.isEmpty() -> HintText("Belum ada buku. Tekan Tambah Buku untuk menambahkan.")
            shown.isEmpty() -> HintText("Buku tidak ditemukan.")
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shown, key = { it.id }) { book ->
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
    }
    if (showForm && (editingBookId == null || editingBook != null)) {
        BookFormDialog(
            initial = editingBook,
            categories = categoryNames,
            errorMessage = formError,
            onDismiss = {
                showForm = false
                formError = null
            },
            onSave = { title, author, category, publisher, year, pages, isbn,
                       description, stock, coverUri, removeCover ->
                viewModel.saveBook(
                    id = editingBookId,
                    title = title,
                    author = author,
                    category = category,
                    publisher = publisher,
                    yearText = year,
                    pagesText = pages,
                    isbn = isbn,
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
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCover(book = book, width = 56.dp, height = 80.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${book.category} · Stok ${book.stock}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (book.publisher == null || book.publishYear == null ||
                    book.pages == null || book.isbn == null
                ) {
                    Text(
                        text = "Informasi buku belum lengkap",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Column {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Ubah ${book.title}",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Hapus ${book.title}",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}