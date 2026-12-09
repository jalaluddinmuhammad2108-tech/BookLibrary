package com.example.booklibrary.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

enum class StudentTab { HOME, CATALOG, BORROWING, PROFILE }

private data class TabSpec(val tab: StudentTab, val label: String, val icon: ImageVector)

private val studentTabs = listOf(
    TabSpec(StudentTab.HOME, "Beranda", Icons.Filled.Home),
    TabSpec(StudentTab.CATALOG, "Katalog", Icons.Filled.Book),
    TabSpec(StudentTab.BORROWING, "Peminjaman", Icons.Filled.SwapHoriz),
    TabSpec(StudentTab.PROFILE, "Profil", Icons.Filled.Person)
)

@Composable
fun StudentBottomBar(
    selected: StudentTab,
    onSelect: (StudentTab) -> Unit
) {
    NavigationBar {
        studentTabs.forEach { spec ->
            NavigationBarItem(
                selected = spec.tab == selected,
                onClick = { if (spec.tab != selected) onSelect(spec.tab) },
                icon = { Icon(imageVector = spec.icon, contentDescription = null) },
                label = { Text(spec.label) }
            )
        }
    }
}