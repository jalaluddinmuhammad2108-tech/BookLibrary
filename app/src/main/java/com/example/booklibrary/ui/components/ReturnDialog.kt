package com.example.booklibrary.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.Borrowing
import com.example.booklibrary.model.LoanRules

@Composable
fun ReturnDialog(
    borrowing: Borrowing,
    onDismiss: () -> Unit,
    onConfirm: (confirmedFine: Long, paidNow: Boolean) -> Unit
) {
    val openedAt = rememberSaveable(borrowing.id) { System.currentTimeMillis() }
    val dueAt = borrowing.dueAt ?: LoanRules.dueDateFor(borrowing.requestedAt)
    val lateDays = LoanRules.lateDays(dueAt, openedAt)
    val fine = LoanRules.fineFor(lateDays)

    var inspected by rememberSaveable(borrowing.id) { mutableStateOf(false) }
    var fineConfirmed by rememberSaveable(borrowing.id) { mutableStateOf(false) }
    var paidNow by rememberSaveable(borrowing.id) { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Konfirmasi Pengembalian") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = borrowing.bookTitle,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Peminjam: ${borrowing.borrowerName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        borrowing.borrowedAt?.let {
                            SummaryRow("Tanggal pinjam", LoanRules.formatDate(it))
                        }
                        SummaryRow("Batas kembali", LoanRules.formatDate(dueAt))
                        SummaryRow("Tanggal pengembalian", LoanRules.formatDate(openedAt))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (lateDays == 0) {
                    NoticeBox(text = "Tepat waktu · Denda Rp0", tone = ChipTone.SUCCESS)
                } else {
                    NoticeBox(
                        text = "Terlambat $lateDays hari × " +
                                "${LoanRules.formatRupiah(LoanRules.FINE_PER_DAY)} = " +
                                LoanRules.formatRupiah(fine),
                        tone = ChipTone.DANGER
                    )
                    Text(
                        text = "Akhir pekan ikut dihitung.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                CheckRow(
                    checked = inspected,
                    label = "Buku sudah diperiksa (kondisi dan kelengkapan)",
                    onCheckedChange = { inspected = it }
                )

                if (fine > 0) {
                    CheckRow(
                        checked = fineConfirmed,
                        label = "Denda ${LoanRules.formatRupiah(fine)} sudah dikonfirmasi ke mahasiswa",
                        onCheckedChange = { fineConfirmed = it }
                    )
                    CheckRow(
                        checked = paidNow,
                        label = "Denda dibayar sekarang (lunas)",
                        onCheckedChange = { paidNow = it }
                    )
                    if (!paidNow) {
                        Text(
                            text = "Jika belum dibayar, peminjaman mahasiswa diblokir " +
                                    "sampai denda dilunasi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(fine, fine > 0 && paidNow) },
                enabled = inspected && (fine == 0L || fineConfirmed)
            ) {
                Text("Konfirmasi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun CheckRow(
    checked: Boolean,
    label: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}