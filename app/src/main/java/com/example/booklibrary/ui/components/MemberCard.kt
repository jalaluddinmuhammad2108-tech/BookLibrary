package com.example.booklibrary.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.Member
import com.example.booklibrary.model.MembershipStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MemberCard(
    member: Member,
    modifier: Modifier = Modifier,
    actions: @Composable ColumnScope.() -> Unit = {}
) {
    val statusColor: Color = when (member.status) {
        MembershipStatus.PENDING -> MaterialTheme.colorScheme.tertiary
        MembershipStatus.ACTIVE -> MaterialTheme.colorScheme.primary
        MembershipStatus.REJECTED -> MaterialTheme.colorScheme.error
        MembershipStatus.INACTIVE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = member.fullName,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "NIM: ${member.nim}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = member.email,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Program studi: ${member.studyProgram}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Terdaftar: ${formatDate(member.registeredAt)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = member.status.label,
                style = MaterialTheme.typography.labelLarge,
                color = statusColor
            )
            actions()
        }
    }
}

private fun formatDate(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(millis))