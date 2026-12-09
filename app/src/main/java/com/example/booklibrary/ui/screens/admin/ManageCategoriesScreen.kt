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
import androidx.compose.material.icons.filled.Category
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
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.ui.components.AppCard
import com.example.booklibrary.ui.components.CategoryFormDialog
import com.example.booklibrary.ui.components.ChipTone
import com.example.booklibrary.ui.components.HintText
import com.example.booklibrary.ui.components.IconBadge
import com.example.booklibrary.ui.components.NoticeBox
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.viewmodel.CategoryItem
import com.example.booklibrary.viewmodel.ManageCategoriesViewModel

@Composable
fun ManageCategoriesScreen(
    viewModel: ManageCategoriesViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var messageIsSuccess by rememberSaveable { mutableStateOf(true) }
    var showForm by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<Int?>(null) }
    var formError by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Int?>(null) }

    val editing = state.items.firstOrNull { it.id == editingId }
    val deleting = state.items.firstOrNull { it.id == deletingId }

    val showResult: (ActionResult) -> Unit = { result ->
        message = result.message
        messageIsSuccess = result.success
    }

    ScreenScaffold(
        title = "Kelola Kategori",
        subtitle = "Tambah, ubah, atau hapus kategori",
        onBack = onBack,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingId = null
                    formError = null
                    showForm = true
                },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah Kategori") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) {
        message?.let {
            NoticeBox(
                text = it,
                tone = if (messageIsSuccess) ChipTone.SUCCESS else ChipTone.DANGER
            )
        }

        Text(
            text = "Total ${state.items.size} kategori",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = if (message != null) 12.dp else 0.dp, bottom = 8.dp)
        )

        when {
            state.isLoading -> HintText("Memuat kategori...")
            state.items.isEmpty() ->
                HintText("Belum ada kategori. Tekan Tambah Kategori untuk membuatnya.")
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                // Ruang di bawah agar tombol melayang tidak menutupi kategori terakhir.
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.id }) { item ->
                    CategoryRow(
                        item = item,
                        onEdit = {
                            editingId = item.id
                            formError = null
                            showForm = true
                        },
                        onDelete = { deletingId = item.id }
                    )
                }
            }
        }
    }
    if (showForm && (editingId == null || editing != null)) {
        CategoryFormDialog(
            initialId = editingId,
            initialName = editing?.name ?: "",
            errorMessage = formError,
            onDismiss = {
                showForm = false
                formError = null
            },
            onSave = { name ->
                viewModel.saveCategory(editingId, name) { result ->
                    if (result.success) {
                        showForm = false
                        formError = null
                        editingId = null
                        showResult(result)
                    } else {
                        formError = result.message
                    }
                }
            }
        )
    }

    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = { deletingId = null },
            title = { Text("Hapus kategori?") },
            text = { Text("Kategori \"${item.name}\" akan dihapus.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteCategory(item.id) { result -> showResult(result) }
                    deletingId = null
                }) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingId = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun CategoryRow(
    item: CategoryItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(icon = Icons.Filled.Category)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${item.bookCount} buku",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Ubah ${item.name}",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Hapus ${item.name}",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}