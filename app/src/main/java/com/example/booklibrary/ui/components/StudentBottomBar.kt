package com.example.booklibrary.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun StudentBottomBar(
    onOpenCatalog: () -> Unit,
    onOpenBorrowing: () -> Unit,
    onOpenHistory: () -> Unit
){
    NavigationBar{
        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
            label = { Text("Beranda") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onOpenCatalog,
            icon = { Icon(Icons.Filled.Search, contentDescription = null) },
            label = { Text("Katalog") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onOpenBorrowing,
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)},
            label = { Text("Pinjaman") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onOpenHistory,
            icon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
            label = { Text("Riwayat") }
        )
    }
}