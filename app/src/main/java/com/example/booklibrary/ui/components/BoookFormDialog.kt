package com.example.booklibrary.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.booklibrary.data.local.ImageUtils
import com.example.booklibrary.model.Book

@Composable
fun BookFormDialog(
    initial: Book?,
    categories: List<String>,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        author: String,
        category: String,
        publisher: String,
        year: String,
        pages: String,
        isbn: String,
        description: String,
        stock: String,
        coverUri: Uri?,
        removeCover: Boolean
    ) -> Unit
) {
    var title by rememberSaveable(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var author by rememberSaveable(initial?.id) { mutableStateOf(initial?.author ?: "") }
    var category by rememberSaveable(initial?.id) { mutableStateOf(initial?.category ?: "") }
    var publisher by rememberSaveable(initial?.id) { mutableStateOf(initial?.publisher ?: "") }
    var year by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.publishYear?.toString() ?: "")
    }
    var pages by rememberSaveable(initial?.id) {
        mutableStateOf(initial?.pages?.toString() ?: "")
    }
    var isbn by rememberSaveable(initial?.id) { mutableStateOf(initial?.isbn ?: "") }
    var description by rememberSaveable(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var stock by rememberSaveable(initial?.id) { mutableStateOf(initial?.stock?.toString() ?: "") }
    var pickedUri by rememberSaveable(initial?.id) { mutableStateOf<Uri?>(null) }
    var removeCover by rememberSaveable(initial?.id) { mutableStateOf(false) }
    var categoryMenuOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedUri = uri
            removeCover = false
        }
    }
    val previewKey: Any? = pickedUri ?: if (removeCover) null else initial?.coverPath
    val hasImage = previewKey != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Buku" else "Ubah Buku") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CoverBox(
                        color = initial?.let { Color(it.coverColor) }
                            ?: MaterialTheme.colorScheme.primary,
                        initial = title.take(1),
                        width = 96.dp,
                        height = 136.dp,
                        contentDescription = "Pratinjau cover",
                        imageKey = previewKey,
                        loadImage = { reqWidth, reqHeight ->
                            when (val key = previewKey) {
                                is Uri -> ImageUtils.decodeUri(context, key, reqWidth, reqHeight)
                                    ?.asImageBitmap()
                                is String -> ImageUtils.decodeFile(key, reqWidth, reqHeight)
                                    ?.asImageBitmap()
                                else -> null
                            }
                        }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            picker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }) {
                            Text(if (hasImage) "Ganti Foto" else "Pilih Foto")
                        }
                        if (hasImage) {
                            TextButton(onClick = {
                                pickedUri = null
                                removeCover = true
                            }) {
                                Text("Hapus Foto")
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Penulis") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori") },
                        placeholder = { Text("Pilih kategori") },
                        trailingIcon = {
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(enabled = categories.isNotEmpty()) {
                                categoryMenuOpen = true
                            }
                    )
                    DropdownMenu(
                        expanded = categoryMenuOpen,
                        onDismissRequest = { categoryMenuOpen = false }
                    ) {
                        categories.forEach { name ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                onClick = {
                                    category = name
                                    categoryMenuOpen = false
                                }
                            )
                        }
                    }
                }
                if (categories.isEmpty()) {
                    Text(
                        text = "Belum ada kategori. Tambahkan dulu di menu Kelola Kategori.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                OutlinedTextField(
                    value = publisher,
                    onValueChange = { publisher = it },
                    label = { Text("Penerbit") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("Tahun terbit") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pages,
                        onValueChange = { pages = it },
                        label = { Text("Halaman") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = isbn,
                    onValueChange = { isbn = it },
                    label = { Text("ISBN") },
                    supportingText = { Text("10 atau 13 digit, boleh memakai tanda hubung") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stock,
                    onValueChange = { stock = it },
                    label = { Text("Stok") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                errorMessage?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    title, author, category, publisher, year, pages, isbn,
                    description, stock, pickedUri, removeCover
                )
            }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}