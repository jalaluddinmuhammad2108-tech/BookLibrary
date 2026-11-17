package com.example.booklibrary.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.Book

@Composable
fun BookCover(
    book: Book,
    modifier: Modifier = Modifier,
    width: Dp = 60.dp,
    height: Dp = 90.dp
){
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(book.coverColor)),
        contentAlignment = Alignment.Center
    ){
        Text(
            text = book.title.take(1),
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
    }
}