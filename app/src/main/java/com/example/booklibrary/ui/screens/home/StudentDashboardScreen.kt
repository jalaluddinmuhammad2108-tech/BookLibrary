package com.example.booklibrary.ui.screens.home

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.ui.components.BookBrowser
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.ui.components.StudentBottomBar
import com.example.booklibrary.viewmodel.BookViewModel

@Composable
fun StudentDashboardScreen(
    userName: String,
    bookViewModel: BookViewModel,
    onOpenCatalog: () -> Unit,
    onOpenBorrowing: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val bookState by bookViewModel.uiState.collectAsState()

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
            state = bookState,
            onQueryChange = bookViewModel::onQueryChange,
            onCategorySelected = bookViewModel::onCategorySelected,
            onBookClick = onOpenDetail,
            heading = "Buku Populer",
            modifier = Modifier.weight(1f)
        )
    }
}