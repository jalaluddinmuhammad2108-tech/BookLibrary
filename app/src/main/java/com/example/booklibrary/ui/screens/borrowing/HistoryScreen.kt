package com.example.booklibrary.ui.screens.borrowing

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.booklibrary.ui.components.ScreenScaffold

@Composable
fun HistoryScreen(onBack: () -> Unit){
    ScreenScaffold(title = "Riwayat Peminjaman", onBack = onBack){
        Text("Riwayat peminjaman akan ditampilkan di sini")
    }
}