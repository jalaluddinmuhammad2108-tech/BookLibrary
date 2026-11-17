package com.example.booklibrary.ui.screens.home

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.data.repository.SampleBooks
import com.example.booklibrary.ui.components.BookBrowser
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.ui.components.StudentBottomBar

@Composable
fun StudentDashboardScreen(
    userName: String,
    onOpenCatalog: () -> Unit,
    onOpenBorrowing: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    onLogout: () -> Unit
) {
    ScreenScaffold(
        title = "BookLibrary",
        actions = {
            TextButton(onClick = onLogout) { Text("Keluar") }
        },
        bottomBar = {
            StudentBottomBar(
                onOpenCatalog = onOpenCatalog,
                onOpenBorrowing = onOpenBorrowing,
                onOpenHistory = onOpenHistory
            )
        }
    ) {
        Text(
            text = "Halo, $userName!",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "Mau baca buku apa hari ini?",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        BookBrowser(
            books = SampleBooks.all,
            onBookClick = onOpenDetail,
            heading = "Buku Populer",
            modifier = Modifier.weight(1f)
        )
    }
}