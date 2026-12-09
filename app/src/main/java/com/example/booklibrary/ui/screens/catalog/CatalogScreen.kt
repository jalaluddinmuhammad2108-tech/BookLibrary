package com.example.booklibrary.ui.screens.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.booklibrary.ui.components.BookBrowser
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.viewmodel.BookViewModel

@Composable
fun CatalogScreen(
    bookViewModel: BookViewModel,
    onBack: (() -> Unit)?,
    onOpenDetail: (Int) -> Unit,
    bottomBar: @Composable () -> Unit = {}
) {
    val bookState by bookViewModel.uiState.collectAsState()

    ScreenScaffold(
        title = "Katalog Buku",
        subtitle = "Temukan buku yang ingin dipinjam",
        onBack = onBack,
        bottomBar = bottomBar
    ) {
        BookBrowser(
            state = bookState,
            onQueryChange = bookViewModel::onQueryChange,
            onCategorySelected = bookViewModel::onCategorySelected,
            onBookClick = onOpenDetail,
            modifier = Modifier.weight(1f)
        )
    }
}