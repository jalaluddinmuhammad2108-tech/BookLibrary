package com.example.booklibrary.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.booklibrary.ui.components.BookGridCard
import com.example.booklibrary.ui.components.BookSearchField
import com.example.booklibrary.ui.components.CategoryChips
import com.example.booklibrary.ui.components.HintText
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.ui.components.SectionTitle
import com.example.booklibrary.ui.theme.Navy
import com.example.booklibrary.ui.theme.NavyLight
import com.example.booklibrary.viewmodel.ALL_CATEGORIES
import com.example.booklibrary.viewmodel.BookViewModel

@Composable
fun StudentDashboardScreen(
    userName: String,
    bookViewModel: BookViewModel,
    onOpenCatalog: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val state by bookViewModel.uiState.collectAsState()
    val firstName = userName.substringBefore(" ")
    val filtering = state.query.isNotBlank() || state.selectedCategory != ALL_CATEGORIES

    ScreenScaffold(
        title = "Halo, $firstName",
        subtitle = "Mau membaca buku apa hari ini?",
        bottomBar = bottomBar,
        padded = false,
        headerExtra = {
            BookSearchField(
                query = state.query,
                onQueryChange = bookViewModel::onQueryChange,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                HeroBanner(onExplore = onOpenCatalog)
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionTitle("Kategori")
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                CategoryChips(
                    categories = state.categories,
                    selected = state.selectedCategory,
                    onSelected = bookViewModel::onCategorySelected
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionTitle(if (filtering) "Hasil pencarian" else "Koleksi buku")
            }

            when {
                state.isLoading -> item(span = { GridItemSpan(maxLineSpan) }) {
                    HintText("Memuat buku...")
                }
                state.totalBooks == 0 -> item(span = { GridItemSpan(maxLineSpan) }) {
                    HintText("Belum ada buku di perpustakaan.")
                }
                state.books.isEmpty() -> item(span = { GridItemSpan(maxLineSpan) }) {
                    HintText("Buku tidak ditemukan.")
                }
                else -> items(state.books, key = { it.id }) { book ->
                    BookGridCard(book = book, onClick = { onOpenDetail(book.id) })
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(onExplore: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(Navy, NavyLight)))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Perpustakaan Digital",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Pilih buku, ajukan pinjaman, lalu ambil di perpustakaan.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onExplore,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Navy
                )
            ) {
                Text("Jelajahi Katalog")
            }
        }
    }
}