package com.example.booklibrary.ui.screens.borrowing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.booklibrary.ui.components.ChipTone
import com.example.booklibrary.ui.components.HintText
import com.example.booklibrary.ui.components.NoticeBox
import com.example.booklibrary.ui.components.ReturnDialog
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.ui.components.SectionTitle
import com.example.booklibrary.ui.components.SegmentedTabs
import com.example.booklibrary.viewmodel.BorrowingViewModel

@Composable
fun BorrowingScreen(
    user: User?,
    borrowingViewModel: BorrowingViewModel,
    onBack: (() -> Unit)?,
    bottomBar: @Composable () -> Unit = {}
) {
    val borrowings by borrowingViewModel.borrowings.collectAsState()
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var messageIsSuccess by rememberSaveable { mutableStateOf(true) }
    var returnTargetId by rememberSaveable { mutableStateOf<Int?>(null) }
    var payTargetId by rememberSaveable { mutableStateOf<Int?>(null) }
    var cancelTargetId by rememberSaveable { mutableStateOf<Int?>(null) }
    var studentTab by rememberSaveable { mutableStateOf(0) }
    val isStaff = user?.role == UserRole.PETUGAS
    val showResult: (ActionResult) -> Unit = { result ->
        message = result.message
        messageIsSuccess = result.success
    }

    ScreenScaffold(
        title = if (isStaff) "Peminjaman dan Pengembalian" else "Peminjaman Saya",
        subtitle = if (isStaff) null else "Pantau status dan jatuh tempo",
        onBack = onBack,
        bottomBar = bottomBar
    ) {
        if (isStaff) {
            val pending = borrowings.filter { it.status == BorrowStatus.MENUNGGU }
            val active = borrowings.filter { it.status == BorrowStatus.DISETUJUI }
            val unpaid = borrowings.filter { it.hasUnpaidFine }

            message?.let {
                NoticeBox(
                    text = it,
                    tone = if (messageIsSuccess) ChipTone.SUCCESS else ChipTone.DANGER,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { SectionTitle("Permintaan Menunggu (${pending.size})") }
                if (pending.isEmpty()) {
                    item { HintText("Tidak ada permintaan baru.") }
                }
                items(pending, key = { "pending-${it.id}" }) { borrowing ->
                    BorrowingCard(borrowing = borrowing, showBorrower = true) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 12.dp)
                        ) {
                            Button(
                                onClick = {
                                    borrowingViewModel.approve(borrowing.id) { result ->
                                        showResult(result)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Setujui")
                            }
                            OutlinedButton(
                                onClick = {
                                    borrowingViewModel.reject(borrowing.id) { result ->
                                        showResult(result)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Tolak")
                            }
                        }
                    }
                }

                item {
                    SectionTitle(
                        text = "Peminjaman Aktif (${active.size})",
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                if (active.isEmpty()) {
                    item { HintText("Belum ada peminjaman aktif.") }
                }
                items(active, key = { "active-${it.id}" }) { borrowing ->
                    BorrowingCard(borrowing = borrowing, showBorrower = true) {
                        Button(
                            onClick = { returnTargetId = borrowing.id },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(top = 12.dp)
                        ) {
                            Text("Proses Pengembalian")
                        }
                    }
                }

                item {
                    SectionTitle(
                        text = "Denda Belum Lunas (${unpaid.size})",
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                if (unpaid.isEmpty()) {
                    item { HintText("Tidak ada denda yang belum lunas.") }
                }
                items(unpaid, key = { "fine-${it.id}" }) { borrowing ->
                    BorrowingCard(borrowing = borrowing, showBorrower = true) {
                        Button(
                            onClick = { payTargetId = borrowing.id },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(top = 12.dp)
                        ) {
                            Text("Terima Pembayaran Denda")
                        }
                    }
                }
            }
        } else {
            val mineAll = borrowings.filter { it.borrowerUsername == user?.username }
            val totalFine = mineAll.filter { it.hasUnpaidFine }.sumOf { it.fineAmount }
            val active = mineAll.filter {
                it.status == BorrowStatus.MENUNGGU ||
                        it.status == BorrowStatus.DISETUJUI ||
                        it.hasUnpaidFine
            }
            val history = mineAll.filter {
                (it.status == BorrowStatus.DITOLAK ||
                        it.status == BorrowStatus.DIKEMBALIKAN ||
                        it.status == BorrowStatus.DIBATALKAN) &&
                        !it.hasUnpaidFine
            }

            SegmentedTabs(
                options = listOf("Aktif (${active.size})", "Riwayat (${history.size})"),
                selectedIndex = studentTab,
                onSelect = { studentTab = it },
                modifier = Modifier.padding(bottom = 12.dp)
            )

            message?.let {
                NoticeBox(
                    text = it,
                    tone = if (messageIsSuccess) ChipTone.SUCCESS else ChipTone.DANGER,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            if (studentTab == 0 && totalFine > 0) {
                NoticeBox(
                    text = "Denda belum lunas ${LoanRules.formatRupiah(totalFine)}. " +
                            "Peminjaman buku diblokir sampai denda lunas, bayar ke petugas perpustakaan.",
                    tone = ChipTone.DANGER,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            val shown = if (studentTab == 0) active else history
            if (shown.isEmpty()) {
                HintText(
                    if (studentTab == 0) {
                        "Belum ada permintaan atau peminjaman aktif."
                    } else {
                        "Belum ada riwayat peminjaman."
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(shown, key = { it.id }) { borrowing ->
                        BorrowingCard(borrowing = borrowing) {
                            when (borrowing.status) {
                                BorrowStatus.MENUNGGU -> if (user != null) {
                                    Text(
                                        text = "Pengajuan hanya bisa dibatalkan sebelum disetujui petugas.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                    OutlinedButton(
                                        onClick = { cancelTargetId = borrowing.id },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.error
                                        ),
                                        modifier = Modifier.padding(top = 8.dp)
                                    ) {
                                        Text("Batalkan Pengajuan")
                                    }
                                }
                                BorrowStatus.DISETUJUI -> Text(
                                    text = "Sudah disetujui petugas, tidak dapat dibatalkan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                                else -> Unit
                            }
                        }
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
    val cancelTarget = borrowings.firstOrNull {
        it.id == cancelTargetId && it.status == BorrowStatus.MENUNGGU
    }
    cancelTarget?.let { borrowing ->
        AlertDialog(
            onDismissRequest = { cancelTargetId = null },
            title = { Text("Batalkan pengajuan?") },
            text = {
                Text(
                    "Pengajuan peminjaman buku \"${borrowing.bookTitle}\" akan dibatalkan. " +
                            "Anda bisa mengajukannya lagi kapan saja."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (user != null) {
                            borrowingViewModel.cancelRequest(borrowing.id, user) { result ->
                                showResult(result)
                            }
                        }
                        cancelTargetId = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Ya, Batalkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelTargetId = null }) { Text("Tidak") }
            }
        )
    }
}