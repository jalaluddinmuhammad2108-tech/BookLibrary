package com.example.booklibrary.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.BorrowStatus
import com.example.booklibrary.model.Borrowing
import com.example.booklibrary.model.LoanRules

@Composable
fun BorrowingCard(
    borrowing: Borrowing,
    modifier: Modifier = Modifier,
    showBorrower: Boolean = false,
    actions: @Composable ColumnScope.() -> Unit = {}
) {
    val now = remember { System.currentTimeMillis() }

    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = borrowing.bookTitle,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                StatusChip(
                    text = statusText(borrowing.status),
                    tone = statusTone(borrowing.status)
                )
            }

            if (showBorrower) {
                Text(
                    text = "Peminjam: ${borrowing.borrowerName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            InfoRow("Diajukan", LoanRules.formatDateTime(borrowing.requestedAt))
            borrowing.borrowedAt?.let { InfoRow("Dipinjam", LoanRules.formatDate(it)) }
            borrowing.dueAt?.let { InfoRow("Batas kembali", LoanRules.formatDate(it)) }
            borrowing.returnedAt?.let {
                InfoRow("Dikembalikan", LoanRules.formatDateTime(it))
            }
            val dueAt = borrowing.dueAt
            if (borrowing.status == BorrowStatus.DISETUJUI && dueAt != null) {
                val daysLeft = LoanRules.daysUntilDue(dueAt, now)
                Spacer(modifier = Modifier.height(8.dp))
                when {
                    daysLeft < 0 -> NoticeBox(
                        text = "Terlambat ${-daysLeft} hari · denda berjalan " +
                                LoanRules.formatRupiah(LoanRules.fineFor(-daysLeft)),
                        tone = ChipTone.DANGER
                    )
                    daysLeft == 0 -> NoticeBox(
                        text = "Jatuh tempo hari ini",
                        tone = ChipTone.WARNING
                    )
                    else -> NoticeBox(
                        text = "Sisa $daysLeft hari",
                        tone = ChipTone.INFO
                    )
                }
            }
            if (borrowing.status == BorrowStatus.DIKEMBALIKAN) {
                if (borrowing.fineAmount > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    NoticeBox(
                        text = "Terlambat ${borrowing.lateDays} hari · denda " +
                                LoanRules.formatRupiah(borrowing.fineAmount),
                        tone = ChipTone.DANGER
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val paidAt = borrowing.finePaidAt
                    if (paidAt != null) {
                        NoticeBox(
                            text = "Denda lunas (${LoanRules.formatDate(paidAt)})",
                            tone = ChipTone.SUCCESS
                        )
                    } else {
                        NoticeBox(text = "Denda belum lunas", tone = ChipTone.DANGER)
                    }
                } else if (borrowing.dueAt != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    NoticeBox(
                        text = "Dikembalikan tepat waktu, denda Rp0",
                        tone = ChipTone.SUCCESS
                    )
                }
            }

            actions()
        }
    }
}

private fun statusText(status: BorrowStatus): String = when (status) {
    BorrowStatus.MENUNGGU -> "Menunggu"
    BorrowStatus.DISETUJUI -> "Dipinjam"
    BorrowStatus.DITOLAK -> "Ditolak"
    BorrowStatus.DIKEMBALIKAN -> "Dikembalikan"
    BorrowStatus.DIBATALKAN -> "Dibatalkan"
}

private fun statusTone(status: BorrowStatus): ChipTone = when (status) {
    BorrowStatus.MENUNGGU -> ChipTone.WARNING
    BorrowStatus.DISETUJUI -> ChipTone.INFO
    BorrowStatus.DITOLAK -> ChipTone.DANGER
    BorrowStatus.DIKEMBALIKAN -> ChipTone.SUCCESS
    BorrowStatus.DIBATALKAN -> ChipTone.NEUTRAL
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall
        )
    }
}