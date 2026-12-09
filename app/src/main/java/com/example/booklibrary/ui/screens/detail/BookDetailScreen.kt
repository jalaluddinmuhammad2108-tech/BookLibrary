package com.example.booklibrary.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.Book
import com.example.booklibrary.model.LoanRules
import com.example.booklibrary.model.User
import com.example.booklibrary.model.UserRole
import com.example.booklibrary.ui.components.AppCard
import com.example.booklibrary.ui.components.BookCover
import com.example.booklibrary.ui.components.ChipTone
import com.example.booklibrary.ui.components.HintText
import com.example.booklibrary.ui.components.NoticeBox
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.ui.components.StatusChip
import com.example.booklibrary.viewmodel.BookViewModel
import com.example.booklibrary.viewmodel.BorrowingViewModel
import kotlinx.coroutines.flow.map

private data class BookLookup(val book: Book?)

@Composable
fun BookDetailScreen(
    bookId: Int,
    user: User?,
    bookViewModel: BookViewModel,
    borrowingViewModel: BorrowingViewModel,
    onBack: () -> Unit
) {
    val lookupFlow = remember(bookId) {
        bookViewModel.observeBook(bookId).map { BookLookup(it) }
    }
    val lookup by lookupFlow.collectAsState(initial = null)
    val currentLookup = lookup

    var infoMessage by remember { mutableStateOf<String?>(null) }
    var infoIsSuccess by remember { mutableStateOf(false) }

    ScreenScaffold(title = "Detail Buku", onBack = onBack) {
        if (currentLookup == null) {
            HintText("Memuat buku...")
            return@ScreenScaffold
        }

        val currentBook = currentLookup.book
        if (currentBook == null) {
            HintText("Buku tidak ditemukan.")
            return@ScreenScaffold
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BookCover(book = currentBook, width = 150.dp, height = 214.dp)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = currentBook.title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = "oleh ${currentBook.author}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusChip(
                    text = currentBook.category,
                    tone = ChipTone.INFO,
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    large = true
                )
                if (currentBook.isAvailable) {
                    StatusChip(
                        text = "Tersedia · ${currentBook.stock}",
                        tone = ChipTone.SUCCESS,
                        icon = Icons.Filled.CheckCircle,
                        large = true
                    )
                } else {
                    StatusChip(
                        text = "Stok habis",
                        tone = ChipTone.DANGER,
                        icon = Icons.Filled.Cancel,
                        large = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (currentBook.description.isNotBlank()) {
                InfoCard(icon = Icons.AutoMirrored.Filled.MenuBook, title = "Tentang Buku") {
                    Text(
                        text = currentBook.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            InfoCard(icon = Icons.Filled.Info, title = "Informasi Buku") {
                InfoLine("Penulis", currentBook.author)
                InfoLine("Penerbit", currentBook.publisher ?: "-")
                InfoLine("Tahun Terbit", currentBook.publishYear?.toString() ?: "-")
                InfoLine("Halaman", currentBook.pages?.let { "$it halaman" } ?: "-")
                InfoLine("ISBN", currentBook.isbn ?: "-")
            }

            Spacer(modifier = Modifier.height(12.dp))

            InfoCard(icon = Icons.Filled.CalendarMonth, title = "Ketentuan Peminjaman") {
                RuleRow(
                    icon = Icons.Filled.CalendarMonth,
                    text = "Lama peminjaman: ${LoanRules.LOAN_DAYS} hari sejak disetujui petugas"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                RuleRow(
                    icon = Icons.Filled.AccountBalanceWallet,
                    text = "Denda keterlambatan: ${LoanRules.formatRupiah(LoanRules.FINE_PER_DAY)} per hari"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                RuleRow(
                    icon = Icons.Filled.GppMaybe,
                    text = "Peminjaman diblokir sampai denda lunas"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        infoMessage?.let {
            NoticeBox(
                text = it,
                tone = if (infoIsSuccess) ChipTone.SUCCESS else ChipTone.DANGER,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        if (user != null && user.role == UserRole.MAHASISWA) {
            Button(
                onClick = {
                    borrowingViewModel.requestBorrow(currentBook.id, user) { result ->
                        infoMessage = result.message
                        infoIsSuccess = result.success
                    }
                },
                enabled = currentBook.isAvailable,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (currentBook.isAvailable) "Ajukan Peminjaman" else "Stok Habis",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        } else {
            Text(
                text = "Hanya mahasiswa yang dapat mengajukan peminjaman.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}
@Composable
private fun InfoCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            CircleIcon(icon = icon)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                content()
            }
        }
    }
}

@Composable
private fun CircleIcon(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}
@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(112.dp)
        )
        Text(
            text = ":",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(16.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RuleRow(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}