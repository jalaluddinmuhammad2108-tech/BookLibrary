package com.example.booklibrary.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
        label = book.title,
        loadImage = { reqWidth, reqHeight ->
            book.coverPath?.let { path ->
                ImageUtils.decodeFile(path, reqWidth, reqHeight)?.asImageBitmap()
            }
        }
    )
}

@Composable
fun BookCoverFill(
    book: Book,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 3f / 4f
) {
    BoxWithConstraints(modifier = modifier) {
        val reqWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else 400
        val reqHeight = (reqWidth / aspectRatio).toInt()
        CoverSurface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio),
            color = Color(book.coverColor),
            initial = book.title.take(1),
            label = book.title,
            contentDescription = book.title,
            imageKey = book.coverPath,
            reqWidth = reqWidth,
            reqHeight = reqHeight,
            loadImage = { w, h ->
                book.coverPath?.let { path ->
                    ImageUtils.decodeFile(path, w, h)?.asImageBitmap()
                }
            }
        )
    }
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
    label: String? = null,
    loadImage: (reqWidth: Int, reqHeight: Int) -> ImageBitmap? = { _, _ -> null }
) {
    val density = LocalDensity.current
    val reqWidth = with(density) { width.roundToPx() }
    val reqHeight = with(density) { height.roundToPx() }

    CoverSurface(
        modifier = modifier.size(width = width, height = height),
        color = color,
        initial = initial,
        label = if (width >= 80.dp) label else null,
        contentDescription = contentDescription,
        imageKey = imageKey,
        reqWidth = reqWidth,
        reqHeight = reqHeight,
        loadImage = loadImage
    )
}

@Composable
private fun CoverSurface(
    modifier: Modifier,
    color: Color,
    initial: String,
    label: String?,
    contentDescription: String?,
    imageKey: Any?,
    reqWidth: Int,
    reqHeight: Int,
    loadImage: (Int, Int) -> ImageBitmap?
) {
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

    val darker = Color(color.red * 0.55f, color.green * 0.55f, color.blue * 0.55f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(color, darker))),
        contentAlignment = Alignment.Center
    ) {
        val bitmap = image
        when {
            bitmap != null -> Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            label != null -> Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(8.dp)
            )
            else -> Text(
                text = initial,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
        }
    }
}