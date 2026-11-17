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
fun StaffDashboardScreen(
    userName: String,
    onOpenManageBooks: () -> Unit,
    onOpenBorrowing: () -> Unit,
    onOpenCatalog: () -> Unit,
    onLogout: () -> Unit
) {
    ScreenScaffold(
        title = "Dashboard Petugas",
        actions = {
            TextButton(onClick = onLogout) { Text("Keluar") }
        }
    ) {
        Text(
            text = "Halo, $userName!",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "Kelola buku dan permintaan peminjaman. ",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer (modifier = Modifier.height(24.dp))

        MenuButton(text = "Kelola Buku", onClick = onOpenManageBooks)
        MenuButton(text = "Permintaan Peminjaman", onClick = onOpenBorrowing)
        MenuButton(text = "Lihat Katalog", onClick = onOpenCatalog)

    }
}