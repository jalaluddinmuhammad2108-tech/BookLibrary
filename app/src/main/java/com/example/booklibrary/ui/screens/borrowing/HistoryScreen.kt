package com.example.booklibrary.ui.screens.borrowing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.BorrowStatus
import com.example.booklibrary.model.Borrowing
import com.example.booklibrary.model.User
import com.example.booklibrary.model.UserRole
import com.example.booklibrary.ui.components.BorrowingCard
import com.example.booklibrary.ui.components.CategoryChips
import com.example.booklibrary.ui.components.HintText
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.viewmodel.BorrowingViewModel

private enum class HistoryFilter(val label: String) {
    ALL("Semua"),
    WAITING("Menunggu"),
    BORROWED("Dipinjam"),
    RETURNED("Dikembalikan"),
    REJECTED("Ditolak"),
    CANCELED("Dibatalkan");

    fun matches(borrowing: Borrowing): Boolean = when (this) {
        ALL -> true
        WAITING -> borrowing.status == BorrowStatus.MENUNGGU
        BORROWED -> borrowing.status == BorrowStatus.DISETUJUI
        RETURNED -> borrowing.status == BorrowStatus.DIKEMBALIKAN
        REJECTED -> borrowing.status == BorrowStatus.DITOLAK
        CANCELED -> borrowing.status == BorrowStatus.DIBATALKAN
    }
}

@Composable
fun HistoryScreen(
    user: User?,
    borrowingViewModel: BorrowingViewModel,
    onBack: () -> Unit
) {
    val borrowings by borrowingViewModel.borrowings.collectAsState()
    val isStaff = user?.role == UserRole.PETUGAS
    var filterIndex by rememberSaveable { mutableStateOf(0) }
    val visible = if (isStaff) {
        borrowings
    } else {
        borrowings.filter { it.borrowerUsername == user?.username }
    }
    val filters = HistoryFilter.entries
    val filter = filters[filterIndex.coerceIn(0, filters.lastIndex)]
    val labels = filters.map { it.label }
    val shown = visible.filter { filter.matches(it) }

    ScreenScaffold(
        title = "Riwayat Transaksi",
        subtitle = if (isStaff) "Semua transaksi peminjaman" else "Catatan peminjaman Anda",
        onBack = onBack
    ) {
        CategoryChips(
            categories = labels,
            selected = filter.label,
            onSelected = { label -> filterIndex = labels.indexOf(label).coerceAtLeast(0) }
        )

        Text(
            text = "${shown.size} transaksi",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
        )

        if (shown.isEmpty()) {
            HintText(
                if (filter == HistoryFilter.ALL) {
                    "Belum ada riwayat peminjaman."
                } else {
                    "Tidak ada transaksi dengan status ${filter.label.lowercase()}."
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shown, key = { it.id }) { borrowing ->
                    BorrowingCard(borrowing = borrowing, showBorrower = isStaff)
                }
            }
        }
    }
}