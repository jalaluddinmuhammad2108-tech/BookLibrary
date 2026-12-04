package com.example.booklibrary.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.booklibrary.data.local.ImageUtils
import com.example.booklibrary.model.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun BookCover(
    book: Book,
    modifier: Modifier = Modifier,
    width: Dp = 64.dp,
    height: Dp = 90.dp
) {
    CoverBox(
        color = Color(book.coverColor),
        initial = book.title.take(1),
        width = width,
        height = height,
        modifier = modifier,
        contentDescription = book.title,
        imageKey = book.coverPath,
        loadImage = { reqWidth, reqHeight ->
            book.coverPath?.let { path ->
                ImageUtils.decodeFile(path, reqWidth, reqHeight)?.asImageBitmap()
            }
        }
    )
}

@Composable
fun CoverBox(
    color: Color,
    initial: String,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    imageKey: Any? = null,
    loadImage: (reqWidth: Int, reqHeight: Int) -> ImageBitmap? = { _, _ -> null }
) {
    val density = LocalDensity.current
    val reqWidth = with(density) { width.roundToPx() }
    val reqHeight = with(density) { height.roundToPx() }

    val image by produceState<ImageBitmap?>(
        initialValue = null,
        imageKey,
        reqWidth,
        reqHeight
    ) {
        value = if (imageKey == null) {
            null
        } else {
            withContext(Dispatchers.IO) { loadImage(reqWidth, reqHeight) }
        }
    }

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(8.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        val bitmap = image
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
        }
    }
}