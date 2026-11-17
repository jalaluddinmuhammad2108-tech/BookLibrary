package com.example.booklibrary.ui.screens.borrowing

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.booklibrary.ui.components.ScreenScaffold

@Composable
fun BorrowingScreen(onBack: () -> Unit){
    ScreenScaffold(title = "Peminjaman Buku", onBack = onBack){
        Text("Daftar permintaan dan peminjaman aktif")
    }
}