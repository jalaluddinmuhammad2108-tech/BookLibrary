package com.example.booklibrary.ui.screens.admin

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.booklibrary.ui.components.ScreenScaffold

@Composable
fun ManageBooksScreen(onBack: () -> Unit){
    ScreenScaffold(title = "Kelola Buku", onBack = onBack){
        Text("Manajemen buku")
    }
}