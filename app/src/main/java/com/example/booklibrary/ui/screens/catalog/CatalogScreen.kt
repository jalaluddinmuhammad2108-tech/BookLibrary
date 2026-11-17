package com.example.booklibrary.ui.screens.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.booklibrary.data.repository.SampleBooks
import com.example.booklibrary.ui.components.BookBrowser
import com.example.booklibrary.ui.components.ScreenScaffold

@Composable
fun CatalogScreen(
    onBack: () -> Unit,
    onOpenDetail: (Int) -> Unit
) {
    ScreenScaffold(title = "Katalog Buku", onBack = onBack) {
        BookBrowser(
            books = SampleBooks.all,
            onBookClick = onOpenDetail,
            modifier = Modifier.weight(1f)
        )
    }
}