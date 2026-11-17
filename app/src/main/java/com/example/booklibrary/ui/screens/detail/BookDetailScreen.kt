package com.example.booklibrary.ui.screens.detail

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.booklibrary.ui.components.ScreenScaffold

@Composable
fun BookDetailScreen(
    bookId: Int,
    onBack: () -> Unit
){
    ScreenScaffold(title = "Detail Buku", onBack = onBack) {
        Text("Menampilkan buku dengan ID: $bookId")
        Text("Detail lengkap dan tombol Pinjam ")
    }
}