package com.example.booklibrary.ui.screens.home

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.ui.components.MenuButton
import com.example.booklibrary.ui.components.ScreenScaffold

@Composable
fun StudentDashboardScreen(
    userName: String,
    onOpenCatalog: () -> Unit,
    onOpenBorrowing: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSampleDetail: () -> Unit,
    onLogout: () -> Unit,
) {
    ScreenScaffold(
        title = "Dashboard Mahasiswa",
        actions  = {
            TextButton(onClick = onLogout) { Text("Keluar") }
        }
    ) {
        Text(
            text = "Halo, $userName!",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "Mau baca buku apa hari ini?",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(24.dp))

        MenuButton(text = "Katalog Buku", onClick = onOpenCatalog)
        MenuButton(text = "Peminjaman Saya", onClick = onOpenBorrowing)
        MenuButton(text = "Riwayat Peminjaman", onClick = onOpenHistory)
        MenuButton(text = "Contoh  Detail Buku (ID 1)", onClick = onOpenSampleDetail)
    }
}