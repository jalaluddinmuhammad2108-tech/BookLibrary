package com.example.booklibrary.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.LoanRules
import com.example.booklibrary.model.Member
import com.example.booklibrary.model.MembershipStatus

@Composable
fun MemberCard(
    member: Member,
    modifier: Modifier = Modifier,
    actions: @Composable ColumnScope.() -> Unit = {}
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsAvatar(name = member.fullName)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = member.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "NIM ${member.nim}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusChip(
                    text = statusText(member.status),
                    tone = statusTone(member.status)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            DetailRow("Email", member.email)
            DetailRow("Program studi", member.studyProgram)
            DetailRow("Terdaftar", LoanRules.formatDate(member.registeredAt))

            actions()
        }
    }
}

private fun statusText(status: MembershipStatus): String = when (status) {
    MembershipStatus.PENDING -> "Menunggu"
    MembershipStatus.ACTIVE -> "Aktif"
    MembershipStatus.REJECTED -> "Ditolak"
    MembershipStatus.INACTIVE -> "Nonaktif"
}

private fun statusTone(status: MembershipStatus): ChipTone = when (status) {
    MembershipStatus.PENDING -> ChipTone.WARNING
    MembershipStatus.ACTIVE -> ChipTone.SUCCESS
    MembershipStatus.REJECTED -> ChipTone.DANGER
    MembershipStatus.INACTIVE -> ChipTone.NEUTRAL
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp)
        )
    }
}