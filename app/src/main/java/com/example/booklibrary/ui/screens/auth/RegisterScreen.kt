package com.example.booklibrary.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.booklibrary.ui.components.ChipTone
import com.example.booklibrary.ui.components.IconBadge
import com.example.booklibrary.ui.components.NoticeBox
import com.example.booklibrary.ui.components.ScreenScaffold
import com.example.booklibrary.ui.components.toneColor
import com.example.booklibrary.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    ScreenScaffold(
        title = "Daftar Anggota",
        subtitle = "Buat akun untuk menggunakan BookLibrary",
        onBack = onBack
    ) {
        if (state.isSuccess) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconBadge(
                    icon = Icons.Filled.CheckCircle,
                    tint = toneColor(ChipTone.SUCCESS),
                    size = 72.dp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Pendaftaran berhasil",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Akun Anda berstatus menunggu verifikasi petugas perpustakaan. " +
                            "Anda baru bisa masuk dan meminjam buku setelah akun disetujui.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Setelah disetujui, masuk dengan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "NIM ${state.registeredNim}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "atau email yang Anda daftarkan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(28.dp))
                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Kembali ke Login",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NoticeBox(
                    text = "Akun baru diverifikasi oleh petugas perpustakaan sebelum bisa dipakai.",
                    tone = ChipTone.INFO
                )

                Spacer(modifier = Modifier.height(4.dp))

                FormField(
                    value = state.fullName,
                    onValueChange = viewModel::onFullNameChange,
                    label = "Nama lengkap",
                    icon = Icons.Filled.Person,
                    enabled = !state.isLoading
                )
                FormField(
                    value = state.nim,
                    onValueChange = viewModel::onNimChange,
                    label = "NIM",
                    icon = Icons.Filled.Badge,
                    hint = "NIM juga dipakai untuk masuk",
                    enabled = !state.isLoading
                )
                FormField(
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    label = "Email",
                    icon = Icons.Filled.Email,
                    keyboardType = KeyboardType.Email,
                    enabled = !state.isLoading
                )
                FormField(
                    value = state.studyProgram,
                    onValueChange = viewModel::onStudyProgramChange,
                    label = "Program studi",
                    icon = Icons.Filled.School,
                    enabled = !state.isLoading
                )
                FormField(
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = "Password",
                    icon = Icons.Filled.Lock,
                    hint = "Minimal 6 karakter",
                    keyboardType = KeyboardType.Password,
                    isPassword = true,
                    enabled = !state.isLoading
                )
                FormField(
                    value = state.confirmPassword,
                    onValueChange = viewModel::onConfirmPasswordChange,
                    label = "Konfirmasi password",
                    icon = Icons.Filled.Lock,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    isPassword = true,
                    enabled = !state.isLoading,
                    onDone = viewModel::register
                )

                state.errorMessage?.let {
                    NoticeBox(text = it, tone = ChipTone.DANGER)
                }

                Button(
                    onClick = viewModel::register,
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(top = 0.dp)
                ) {
                    Text(
                        text = if (state.isLoading) "Mendaftarkan..." else "Daftar",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                TextButton(
                    onClick = onBack,
                    enabled = !state.isLoading,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Sudah punya akun? Masuk")
                }
            }
        }
    }
}
@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    hint: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    isPassword: Boolean = false,
    onDone: (() -> Unit)? = null
) {
    var visible by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(imageVector = icon, contentDescription = null) },
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        imageVector = if (visible) {
                            Icons.Filled.VisibilityOff
                        } else {
                            Icons.Filled.Visibility
                        },
                        contentDescription = if (visible) {
                            "Sembunyikan password"
                        } else {
                            "Tampilkan password"
                        }
                    )
                }
            }
        } else {
            null
        },
        supportingText = if (hint != null) {
            { Text(hint) }
        } else {
            null
        },
        singleLine = true,
        enabled = enabled,
        visualTransformation = if (isPassword && !visible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        modifier = modifier.fillMaxWidth()
    )
}