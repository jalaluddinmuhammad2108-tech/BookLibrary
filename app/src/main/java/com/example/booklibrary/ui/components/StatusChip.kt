package com.example.booklibrary.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

enum class ChipTone { SUCCESS, WARNING, DANGER, INFO, NEUTRAL }
@Composable
fun toneColor(tone: ChipTone): Color {
    val dark = isSystemInDarkTheme()
    return when (tone) {
        ChipTone.SUCCESS -> if (dark) Color(0xFF5BD39A) else Color(0xFF1E8E5A)
        ChipTone.WARNING -> if (dark) Color(0xFFF0B968) else Color(0xFFB26A00)
        ChipTone.DANGER -> MaterialTheme.colorScheme.error
        ChipTone.INFO -> MaterialTheme.colorScheme.primary
        ChipTone.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}

@Composable
fun StatusChip(
    text: String,
    tone: ChipTone,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    large: Boolean = false
) {
    val color = toneColor(tone)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(if (large) 20.dp else 8.dp),
        color = color.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (large) 14.dp else 10.dp,
                vertical = if (large) 8.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(if (large) 18.dp else 14.dp)
                )
                Spacer(modifier = Modifier.width(if (large) 8.dp else 6.dp))
            }
            Text(
                text = text,
                style = if (large) {
                    MaterialTheme.typography.labelLarge
                } else {
                    MaterialTheme.typography.labelMedium
                },
                color = color
            )
        }
    }
}
@Composable
fun NoticeBox(
    text: String,
    tone: ChipTone,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val color = toneColor(tone)
    val shape = RoundedCornerShape(12.dp)
    val background = color.copy(alpha = 0.12f)
    val body: @Composable () -> Unit = {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = color,
            modifier = Modifier.padding(12.dp)
        )
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = background,
            content = body
        )
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = background,
            content = body
        )
    }
}