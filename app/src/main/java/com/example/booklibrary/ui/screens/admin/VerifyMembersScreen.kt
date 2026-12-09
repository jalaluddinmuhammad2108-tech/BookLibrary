package com.example.booklibrary.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.ActionResult
import com.example.booklibrary.model.Member
import com.example.booklibrary.model.MembershipStatus
import com.example.booklibrary.ui.components.CategoryChips
import com.example.booklibrary.ui.components.ChipTone
import com.example.booklibrary.ui.components.HintText
import com.example.booklibrary.ui.components.MemberCard
import com.example.booklibrary.ui.components.NoticeBox
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.viewmodel.VerifyMembersViewModel

private enum class MemberAction { APPROVE, REJECT, DEACTIVATE, ACTIVATE, DELETE }

private val tabOrder = listOf(
    MembershipStatus.PENDING,
    MembershipStatus.ACTIVE,
    MembershipStatus.REJECTED,
    MembershipStatus.INACTIVE
)

@Composable
fun VerifyMembersScreen(
    viewModel: VerifyMembersViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var tabIndex by rememberSaveable { mutableStateOf(0) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var messageIsSuccess by rememberSaveable { mutableStateOf(true) }
    var confirmMemberId by rememberSaveable { mutableStateOf<Int?>(null) }
    var confirmAction by rememberSaveable { mutableStateOf(MemberAction.APPROVE.name) }

    val tab = tabOrder[tabIndex.coerceIn(0, tabOrder.lastIndex)]
    val counts = state.members.groupingBy { it.status }.eachCount()
    val labels = tabOrder.map { "${tabLabel(it)} (${counts[it] ?: 0})" }

    val shown = state.members
        .filter { it.status == tab }
        // Antrean verifikasi: yang mendaftar lebih dulu ditangani lebih dulu.
        .let { list -> if (tab == MembershipStatus.PENDING) list.sortedBy { it.registeredAt } else list }

    val showResult: (ActionResult) -> Unit = { result ->
        message = result.message
        messageIsSuccess = result.success
    }

    val ask: (Member, MemberAction) -> Unit = { member, action ->
        confirmMemberId = member.id
        confirmAction = action.name
    }

    ScreenScaffold(
        title = "Verifikasi Anggota",
        subtitle = "Setujui, tolak, atau kelola akun anggota",
        onBack = onBack
    ) {
        CategoryChips(
            categories = labels,
            selected = labels[tabOrder.indexOf(tab)],
            onSelected = { label -> tabIndex = labels.indexOf(label).coerceAtLeast(0) }
        )

        message?.let {
            NoticeBox(
                text = it,
                tone = if (messageIsSuccess) ChipTone.SUCCESS else ChipTone.DANGER,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        when {
            state.isLoading -> HintText("Memuat anggota...", Modifier.padding(top = 8.dp))
            shown.isEmpty() -> HintText(emptyText(tab), Modifier.padding(top = 8.dp))
            else -> LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 12.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shown, key = { it.id }) { member ->
                    MemberCard(member = member) {
                        MemberActions(member = member, onAction = { ask(member, it) })
                    }
                }
            }
        }
    }
    val confirmMember = state.members.firstOrNull { it.id == confirmMemberId }
    confirmMember?.let { member ->
        val action = MemberAction.valueOf(confirmAction)
        AlertDialog(
            onDismissRequest = { confirmMemberId = null },
            title = { Text(dialogTitle(action)) },
            text = { Text(dialogBody(action, member)) },
            confirmButton = {
                Button(onClick = {
                    when (action) {
                        MemberAction.APPROVE -> viewModel.approve(member.id, showResult)
                        MemberAction.REJECT -> viewModel.reject(member.id, showResult)
                        MemberAction.DEACTIVATE -> viewModel.deactivate(member.id, showResult)
                        MemberAction.ACTIVATE -> viewModel.activate(member.id, showResult)
                        MemberAction.DELETE -> viewModel.delete(member.id, showResult)
                    }
                    confirmMemberId = null
                }) {
                    Text(confirmLabel(action))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmMemberId = null }) { Text("Batal") }
            }
        )
    }
}
@Composable
private fun MemberActions(
    member: Member,
    onAction: (MemberAction) -> Unit
) {
    val buttonShape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (member.status) {
            MembershipStatus.PENDING -> {
                OutlinedButton(
                    onClick = { onAction(MemberAction.REJECT) },
                    shape = buttonShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Tolak")
                }
                Button(
                    onClick = { onAction(MemberAction.APPROVE) },
                    shape = buttonShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Setujui")
                }
            }
            MembershipStatus.ACTIVE -> {
                OutlinedButton(
                    onClick = { onAction(MemberAction.DEACTIVATE) },
                    shape = buttonShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Nonaktifkan")
                }
                DeleteButton { onAction(MemberAction.DELETE) }
            }
            MembershipStatus.REJECTED -> {
                Button(
                    onClick = { onAction(MemberAction.APPROVE) },
                    shape = buttonShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Setujui Ulang")
                }
                DeleteButton { onAction(MemberAction.DELETE) }
            }
            MembershipStatus.INACTIVE -> {
                Button(
                    onClick = { onAction(MemberAction.ACTIVATE) },
                    shape = buttonShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Aktifkan Kembali")
                }
                DeleteButton { onAction(MemberAction.DELETE) }
            }
        }
    }
}

@Composable
private fun DeleteButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text("Hapus", color = MaterialTheme.colorScheme.error)
    }
}

private fun tabLabel(status: MembershipStatus): String = when (status) {
    MembershipStatus.PENDING -> "Menunggu"
    MembershipStatus.ACTIVE -> "Aktif"
    MembershipStatus.REJECTED -> "Ditolak"
    MembershipStatus.INACTIVE -> "Nonaktif"
}

private fun emptyText(status: MembershipStatus): String = when (status) {
    MembershipStatus.PENDING -> "Tidak ada pendaftar yang menunggu verifikasi."
    MembershipStatus.ACTIVE -> "Belum ada anggota aktif."
    MembershipStatus.REJECTED -> "Tidak ada pendaftaran yang ditolak."
    MembershipStatus.INACTIVE -> "Tidak ada anggota yang dinonaktifkan."
}

private fun dialogTitle(action: MemberAction): String = when (action) {
    MemberAction.APPROVE -> "Setujui pendaftaran?"
    MemberAction.REJECT -> "Tolak pendaftaran?"
    MemberAction.DEACTIVATE -> "Nonaktifkan akun?"
    MemberAction.ACTIVATE -> "Aktifkan kembali akun?"
    MemberAction.DELETE -> "Hapus akun?"
}

private fun dialogBody(action: MemberAction, member: Member): String {
    val who = "${member.fullName} (NIM ${member.nim})"
    return when (action) {
        MemberAction.APPROVE ->
            "$who akan menjadi anggota aktif dan dapat masuk serta meminjam buku."
        MemberAction.REJECT ->
            "Pendaftaran $who akan ditolak dan akun tidak dapat masuk."
        MemberAction.DEACTIVATE ->
            "$who tidak akan bisa masuk atau meminjam buku. Akun tidak dihapus dan " +
                    "bisa diaktifkan kembali kapan saja."
        MemberAction.ACTIVATE ->
            "$who akan kembali bisa masuk dan meminjam buku."
        MemberAction.DELETE ->
            "Akun $who akan dihapus permanen dan tidak bisa dikembalikan. " +
                    "Riwayat peminjamannya tetap tersimpan. Akun yang masih punya " +
                    "pinjaman aktif atau denda belum lunas tidak dapat dihapus."
    }
}

private fun confirmLabel(action: MemberAction): String = when (action) {
    MemberAction.APPROVE -> "Setujui"
    MemberAction.REJECT -> "Tolak"
    MemberAction.DEACTIVATE -> "Nonaktifkan"
    MemberAction.ACTIVATE -> "Aktifkan"
    MemberAction.DELETE -> "Hapus"
}