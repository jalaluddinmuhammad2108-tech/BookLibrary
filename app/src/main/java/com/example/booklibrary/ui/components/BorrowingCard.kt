package com.example.booklibrary.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

    val statusColor: Color = when (borrowing.status) {
        BorrowStatus.MENUNGGU -> MaterialTheme.colorScheme.tertiary
        BorrowStatus.DISETUJUI -> MaterialTheme.colorScheme.primary
        BorrowStatus.DITOLAK -> MaterialTheme.colorScheme.error
        BorrowStatus.DIKEMBALIKAN -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = borrowing.bookTitle,
                style = MaterialTheme.typography.titleMedium
            )
            if (showBorrower) {
                Text(
                    text = "Peminjam: ${borrowing.borrowerName}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            DetailLine("Diajukan: ${LoanRules.formatDateTime(borrowing.requestedAt)}")
            borrowing.borrowedAt?.let { DetailLine("Dipinjam: ${LoanRules.formatDate(it)}") }
            borrowing.dueAt?.let { DetailLine("Jatuh tempo: ${LoanRules.formatDate(it)}") }
            borrowing.returnedAt?.let {
                DetailLine("Dikembalikan: ${LoanRules.formatDateTime(it)}")
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = borrowing.status.label,
                style = MaterialTheme.typography.labelLarge,
                color = statusColor
            )

            val dueAt = borrowing.dueAt
            if (borrowing.status == BorrowStatus.DISETUJUI && dueAt != null) {
                val daysLeft = LoanRules.daysUntilDue(dueAt, now)
                when {
                    daysLeft < 0 -> Text(
                        text = "Terlambat ${-daysLeft} hari · denda berjalan " +
                                LoanRules.formatRupiah(LoanRules.fineFor(-daysLeft)),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    daysLeft == 0 -> Text(
                        text = "Jatuh tempo hari ini",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    else -> DetailLine("Sisa $daysLeft hari")
                }
            }
            if (borrowing.status == BorrowStatus.DIKEMBALIKAN) {
                if (borrowing.fineAmount > 0) {
                    Text(
                        text = "Terlambat ${borrowing.lateDays} hari · denda " +
                                LoanRules.formatRupiah(borrowing.fineAmount),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    val paidAt = borrowing.finePaidAt
                    if (paidAt != null) {
                        Text(
                            text = "Denda lunas (${LoanRules.formatDate(paidAt)})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = "Denda belum lunas",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else if (borrowing.dueAt != null) {
                    Text(
                        text = "Dikembalikan tepat waktu, denda Rp0",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            actions()
        }
    }
}

@Composable
private fun DetailLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}