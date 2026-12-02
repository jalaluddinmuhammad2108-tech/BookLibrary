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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.BorrowStatus
import com.example.booklibrary.model.Borrowing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BorrowingCard(
    borrowing: Borrowing,
    modifier: Modifier = Modifier,
    showBorrower: Boolean = false,
    actions: @Composable ColumnScope.() -> Unit = {}
) {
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
            Text(
                text = "Diajukan: ${formatDate(borrowing.requestedAt)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            borrowing.returnedAt?.let {
                Text(
                    text = "Dikembalikan: ${formatDate(it)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = borrowing.status.label,
                style = MaterialTheme.typography.labelLarge,
                color = statusColor
            )
            actions()
        }
    }
}

private fun formatDate(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(millis))