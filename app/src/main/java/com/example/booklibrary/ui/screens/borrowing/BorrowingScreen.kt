package com.example.booklibrary.ui.screens.borrowing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.BorrowStatus
import com.example.booklibrary.model.LoanRules
import com.example.booklibrary.model.User
import com.example.booklibrary.model.UserRole
import com.example.booklibrary.ui.components.BorrowingCard
import com.example.booklibrary.ui.components.ReturnDialog
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.viewmodel.BorrowingViewModel

@Composable
fun BorrowingScreen(
    user: User?,
    borrowingViewModel: BorrowingViewModel,
    onBack: () -> Unit
) {
    val borrowings by borrowingViewModel.borrowings.collectAsState()
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var messageIsSuccess by rememberSaveable { mutableStateOf(true) }
    var returnTargetId by rememberSaveable { mutableStateOf<Int?>(null) }
    var payTargetId by rememberSaveable { mutableStateOf<Int?>(null) }

    val isStaff = user?.role == UserRole.PETUGAS

    val showResult: (ActionResult) -> Unit = { result ->
        message = result.message
        messageIsSuccess = result.success
    }

    ScreenScaffold(
        title = if (isStaff) "Peminjaman dan Pengembalian" else "Peminjaman Saya",
        onBack = onBack
    ) {
        if (isStaff) {
            val pending = borrowings.filter { it.status == BorrowStatus.MENUNGGU }
            val active = borrowings.filter { it.status == BorrowStatus.DISETUJUI }
            val unpaid = borrowings.filter { it.hasUnpaidFine }

            message?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (messageIsSuccess) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "Permintaan Menunggu (${pending.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (pending.isEmpty()) {
                    item { Text("Tidak ada permintaan baru.") }
                }
                items(pending, key = { "pending-${it.id}" }) { borrowing ->
                    BorrowingCard(borrowing = borrowing, showBorrower = true) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Button(onClick = {
                                borrowingViewModel.approve(borrowing.id) { result ->
                                    showResult(result)
                                }
                            }) {
                                Text("Setujui")
                            }
                            OutlinedButton(onClick = {
                                borrowingViewModel.reject(borrowing.id) { result ->
                                    showResult(result)
                                }
                            }) {
                                Text("Tolak")
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Peminjaman Aktif (${active.size})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                if (active.isEmpty()) {
                    item { Text("Belum ada peminjaman aktif.") }
                }
                items(active, key = { "active-${it.id}" }) { borrowing ->
                    BorrowingCard(borrowing = borrowing, showBorrower = true) {
                        Button(
                            onClick = { returnTargetId = borrowing.id },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Proses Pengembalian")
                        }
                    }
                }

                item {
                    Text(
                        text = "Denda Belum Lunas (${unpaid.size})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                if (unpaid.isEmpty()) {
                    item { Text("Tidak ada denda yang belum lunas.") }
                }
                items(unpaid, key = { "fine-${it.id}" }) { borrowing ->
                    BorrowingCard(borrowing = borrowing, showBorrower = true) {
                        Button(
                            onClick = { payTargetId = borrowing.id },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Terima Pembayaran Denda")
                        }
                    }
                }
            }
        } else {
            val myUnpaid = borrowings.filter {
                it.borrowerUsername == user?.username && it.hasUnpaidFine
            }
            val totalFine = myUnpaid.sumOf { it.fineAmount }
            val mine = borrowings.filter {
                it.borrowerUsername == user?.username &&
                        (it.status == BorrowStatus.MENUNGGU ||
                                it.status == BorrowStatus.DISETUJUI ||
                                it.hasUnpaidFine)
            }

            if (totalFine > 0) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Denda belum lunas: ${LoanRules.formatRupiah(totalFine)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Peminjaman buku diblokir sampai denda lunas. " +
                                    "Bayar denda ke petugas perpustakaan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            if (mine.isEmpty()) {
                Text("Belum ada permintaan atau peminjaman aktif.")
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(mine, key = { it.id }) { borrowing ->
                        BorrowingCard(borrowing = borrowing)
                    }
                }
            }
        }
    }

    val returnTarget = borrowings.firstOrNull {
        it.id == returnTargetId && it.status == BorrowStatus.DISETUJUI
    }
    returnTarget?.let { borrowing ->
        ReturnDialog(
            borrowing = borrowing,
            onDismiss = { returnTargetId = null },
            onConfirm = { confirmedFine, paidNow ->
                borrowingViewModel.returnBook(borrowing.id, confirmedFine, paidNow) { result ->
                    showResult(result)
                }
                returnTargetId = null
            }
        )
    }

    val payTarget = borrowings.firstOrNull { it.id == payTargetId && it.hasUnpaidFine }
    payTarget?.let { borrowing ->
        AlertDialog(
            onDismissRequest = { payTargetId = null },
            title = { Text("Terima pembayaran denda?") },
            text = {
                Text(
                    "Denda ${LoanRules.formatRupiah(borrowing.fineAmount)} dari " +
                            "${borrowing.borrowerName} untuk buku \"${borrowing.bookTitle}\" " +
                            "akan dicatat lunas."
                )
            },
            confirmButton = {
                Button(onClick = {
                    borrowingViewModel.payFine(borrowing.id) { result -> showResult(result) }
                    payTargetId = null
                }) {
                    Text("Catat Lunas")
                }
            },
            dismissButton = {
                TextButton(onClick = { payTargetId = null }) { Text("Batal") }
            }
        )
    }
}