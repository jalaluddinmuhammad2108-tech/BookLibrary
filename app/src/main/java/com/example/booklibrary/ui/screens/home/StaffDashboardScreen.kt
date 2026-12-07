package com.example.booklibrary.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.ui.components.MenuButton
import com.example.booklibrary.ui.components.ScreenScaffold

@Composable
fun StaffDashboardScreen(
    userName: String,
    totalBooks: Int,
    activeCount: Int,
    pendingCount: Int,
    pendingMemberCount: Int,
    unpaidFineCount: Int,
    onOpenManageBooks: () -> Unit,
    onOpenManageCategories: () -> Unit,
    onOpenVerifyMembers: () -> Unit,
    onOpenBorrowing: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenCatalog: () -> Unit,
    onLogout: () -> Unit
) {
    ScreenScaffold(
        title = "Dashboard Petugas",
        actions = {
            TextButton(onClick = onLogout) { Text("Keluar") }
        }
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Halo, $userName!",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Kelola buku, anggota, peminjaman, dan denda.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryCard(
                    label = "Total Buku",
                    value = totalBooks.toString(),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label = "Dipinjam",
                    value = activeCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label = "Permintaan",
                    value = pendingCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            MenuButton(
                text = if (pendingMemberCount > 0) {
                    "Verifikasi Anggota ($pendingMemberCount menunggu)"
                } else {
                    "Verifikasi Anggota"
                },
                onClick = onOpenVerifyMembers
            )
            MenuButton(
                text = if (unpaidFineCount > 0) {
                    "Peminjaman dan Pengembalian ($unpaidFineCount denda belum lunas)"
                } else {
                    "Peminjaman dan Pengembalian"
                },
                onClick = onOpenBorrowing
            )
            MenuButton(text = "Kelola Buku", onClick = onOpenManageBooks)
            MenuButton(text = "Kelola Kategori", onClick = onOpenManageCategories)
            MenuButton(text = "Riwayat Peminjaman", onClick = onOpenHistory)
            MenuButton(text = "Lihat Katalog", onClick = onOpenCatalog)
        }
    }
}

@Composable
private fun SummaryCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}