package com.example.booklibrary.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.BorrowStatus
import com.example.booklibrary.model.Borrowing
import com.example.booklibrary.ui.components.AppCard
import com.example.booklibrary.ui.components.ChipTone
import com.example.booklibrary.ui.components.IconBadge
import com.example.booklibrary.ui.components.NoticeBox
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.ui.components.SectionTitle
import com.example.booklibrary.ui.components.toneColor

@Composable
fun StaffDashboardScreen(
    userName: String,
    totalBooks: Int,
    totalMembers: Int,
    activeCount: Int,
    pendingCount: Int,
    pendingMemberCount: Int,
    unpaidFineCount: Int,
    borrowings: List<Borrowing>,
    onOpenManageBooks: () -> Unit,
    onOpenManageCategories: () -> Unit,
    onOpenVerifyMembers: () -> Unit,
    onOpenBorrowing: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenCatalog: () -> Unit,
    onLogout: () -> Unit
) {
    val firstName = userName.substringBefore(" ")

    ScreenScaffold(
        title = "Halo, $firstName",
        subtitle = "Petugas perpustakaan",
        actions = {
            IconButton(onClick = onLogout) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Keluar"
                )
            }
        },
        padded = false
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(
                    icon = Icons.Filled.Book,
                    value = totalBooks.toString(),
                    label = "Total Buku",
                    tone = ChipTone.INFO,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Filled.Groups,
                    value = totalMembers.toString(),
                    label = "Anggota Aktif",
                    tone = ChipTone.SUCCESS,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(
                    icon = Icons.Filled.SwapHoriz,
                    value = activeCount.toString(),
                    label = "Sedang Dipinjam",
                    tone = ChipTone.INFO,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Filled.Schedule,
                    value = pendingCount.toString(),
                    label = "Permintaan Menunggu",
                    tone = ChipTone.WARNING,
                    modifier = Modifier.weight(1f)
                )
            }

            if (unpaidFineCount > 0) {
                NoticeBox(
                    text = "$unpaidFineCount denda belum lunas menunggu pembayaran. Ketuk untuk membuka.",
                    tone = ChipTone.WARNING,
                    onClick = onOpenBorrowing
                )
            }

            SectionTitle(text = "Menu Pengelolaan", modifier = Modifier.padding(top = 4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MenuTile(
                    icon = Icons.Filled.Book,
                    label = "Kelola Buku",
                    onClick = onOpenManageBooks,
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    icon = Icons.Filled.Category,
                    label = "Kelola Kategori",
                    onClick = onOpenManageCategories,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MenuTile(
                    icon = Icons.Filled.Group,
                    label = "Verifikasi Anggota",
                    badge = pendingMemberCount,
                    onClick = onOpenVerifyMembers,
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    icon = Icons.Filled.SwapHoriz,
                    label = "Peminjaman dan Pengembalian",
                    badge = pendingCount,
                    onClick = onOpenBorrowing,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MenuTile(
                    icon = Icons.Filled.History,
                    label = "Riwayat Peminjaman",
                    onClick = onOpenHistory,
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    icon = Icons.Filled.Book,
                    label = "Lihat Katalog",
                    onClick = onOpenCatalog,
                    modifier = Modifier.weight(1f)
                )
            }

            SectionTitle(text = "Aktivitas Terbaru", modifier = Modifier.padding(top = 4.dp))
            RecentActivity(borrowings = borrowings)
        }
    }
}

@Composable
private fun StatTile(
    icon: ImageVector,
    value: String,
    label: String,
    tone: ChipTone,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(icon = icon, tint = toneColor(tone))
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MenuTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Int = 0
) {
    AppCard(modifier = modifier.height(116.dp), onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBadge(icon = icon)
                Spacer(modifier = Modifier.weight(1f))
                if (badge > 0) {
                    CountBadge(count = badge)
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CountBadge(count: Int) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.error),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (count > 99) "99+" else count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onError
        )
    }
}

@Composable
private fun RecentActivity(borrowings: List<Borrowing>) {
    val now = remember { System.currentTimeMillis() }
    val recent = borrowings.sortedByDescending { eventTime(it) }.take(4)

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
            if (recent.isEmpty()) {
                Text(
                    text = "Belum ada aktivitas peminjaman.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
            recent.forEachIndexed { index, borrowing ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(icon = Icons.Filled.SwapHoriz, size = 36.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = "${borrowing.borrowerName} ${eventVerb(borrowing.status)}",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = borrowing.bookTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = relativeTime(eventTime(borrowing), now),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun eventTime(borrowing: Borrowing): Long =
    borrowing.returnedAt ?: borrowing.borrowedAt ?: borrowing.requestedAt

private fun eventVerb(status: BorrowStatus): String = when (status) {
    BorrowStatus.MENUNGGU -> "mengajukan peminjaman"
    BorrowStatus.DISETUJUI -> "meminjam buku"
    BorrowStatus.DITOLAK -> "pengajuannya ditolak"
    BorrowStatus.DIKEMBALIKAN -> "mengembalikan buku"
    BorrowStatus.DIBATALKAN -> "membatalkan pengajuan"
}

private fun relativeTime(then: Long, now: Long): String {
    val minutes = ((now - then) / 60_000L).coerceAtLeast(0L)
    return when {
        minutes < 1L -> "baru saja"
        minutes < 60L -> "$minutes mnt lalu"
        minutes < 60L * 24L -> "${minutes / 60L} jam lalu"
        else -> "${minutes / (60L * 24L)} hari lalu"
    }
}