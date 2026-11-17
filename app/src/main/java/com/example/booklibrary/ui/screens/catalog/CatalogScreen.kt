package com.example.booklibrary.ui.screens.catalog

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.booklibrary.ui.components.MenuButton
import com.example.booklibrary.ui.components.ScreenScaffold

@Composable
fun CatalogScreen(
    onBack: () -> Unit,
    onOpenDetail: (Int) -> Unit
) {
    ScreenScaffold(title = "Katalog Buku", onBack = onBack){
        Text("Daftar buku ")
        MenuButton(text = "Buku Detail Buku ID 1", onClick = { onOpenDetail(1) })
        MenuButton(text = "Buku Detail Buku ID 2", onClick = { onOpenDetail(2) })

    }
}