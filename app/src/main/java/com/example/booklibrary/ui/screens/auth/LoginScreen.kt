package com.example.booklibrary.ui.screens.auth

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.booklibrary.model.User
import com.example.booklibrary.ui.components.ChipTone
import com.example.booklibrary.ui.components.NoticeBox
import com.example.booklibrary.ui.components.SystemBarIcons
import com.example.booklibrary.viewmodel.AuthViewModel

private class LoginColors(
    val navy: Color,
    val onNavy: Color,
    val teal: Color,
    val background: Color,
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color
)

@Composable
private fun loginColors(): LoginColors {
    val scheme = MaterialTheme.colorScheme
    return if (isSystemInDarkTheme()) {
        LoginColors(
            navy = scheme.primary,
            onNavy = scheme.onPrimary,
            teal = Color(0xFF6CCFC8),
            background = scheme.background,
            surface = scheme.surface,
            textPrimary = scheme.onSurface,
            textSecondary = scheme.onSurfaceVariant,
            border = scheme.outlineVariant
        )
    } else {
        LoginColors(
            navy = Color(0xFF123E5A),
            onNavy = Color.White,
            teal = Color(0xFF2D7D78),
            background = Color(0xFFF3F6FA),
            surface = Color.White,
            textPrimary = Color(0xFF172B3A),
            textSecondary = Color(0xFF64748B),
            border = Color(0xFFE1E7EC)
        )
    }
}

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (User) -> Unit,
    onOpenRegister: () -> Unit
) {
    SystemBarIcons(darkIcons = !isSystemInDarkTheme())

    val colors = loginColors()
    val uiState by viewModel.uiState.collectAsState()
    var showPassword by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val versionName = remember { appVersionName(context) }
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val canSubmit = uiState.username.isNotBlank() && uiState.password.isNotEmpty()
    val submit: () -> Unit = {
        if (canSubmit && !uiState.isLoading) {
            focusManager.clearFocus()
            viewModel.login(onLoginSuccess)
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        label = "loginButtonPress"
    )

    Scaffold(containerColor = colors.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoStories,
                        contentDescription = null,
                        tint = colors.navy,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "BookLibrary",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.navy,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Temukan Buku, Perluas Pengetahuan",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        OutlinedTextField(
                            value = uiState.username,
                            onValueChange = viewModel::onUsernameChange,
                            label = { Text("NIM / Email / Username") },
                            placeholder = { Text("Masukkan NIM, email, atau username") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Filled.Person, contentDescription = null)
                            },
                            singleLine = true,
                            readOnly = uiState.isLoading,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors(colors),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = uiState.password,
                            onValueChange = viewModel::onPasswordChange,
                            label = { Text("Password") },
                            placeholder = { Text("Masukkan password") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Filled.Lock, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) {
                                            Icons.Filled.VisibilityOff
                                        } else {
                                            Icons.Filled.Visibility
                                        },
                                        contentDescription = if (showPassword) {
                                            "Sembunyikan password"
                                        } else {
                                            "Tampilkan password"
                                        }
                                    )
                                }
                            },
                            singleLine = true,
                            readOnly = uiState.isLoading,
                            visualTransformation = if (showPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors(colors),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { submit() }),
                            modifier = Modifier.fillMaxWidth()
                        )

                        uiState.errorMessage?.let { message ->
                            NoticeBox(
                                text = message,
                                tone = ChipTone.DANGER,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = submit,
                            enabled = canSubmit,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.navy,
                                contentColor = colors.onNavy,
                                disabledContainerColor = colors.navy.copy(alpha = 0.28f),
                                disabledContentColor = colors.onNavy.copy(alpha = 0.8f)
                            ),
                            interactionSource = interactionSource,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .graphicsLayer {
                                    scaleX = pressScale
                                    scaleY = pressScale
                                }
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.onNavy
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Memeriksa...",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Login,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Masuk",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Belum punya akun?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    TextButton(
                        onClick = onOpenRegister,
                        enabled = !uiState.isLoading,
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.teal)
                    ) {
                        Text(
                            text = "Daftar",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (!keyboardOpen) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "BookLibrary • Digital Library",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    if (versionName != null) {
                        Text(
                            text = "Versi $versionName",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun fieldColors(colors: LoginColors) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = colors.textPrimary,
    unfocusedTextColor = colors.textPrimary,
    focusedContainerColor = colors.surface,
    unfocusedContainerColor = colors.surface,
    cursorColor = colors.navy,
    focusedBorderColor = colors.navy,
    unfocusedBorderColor = colors.border,
    focusedLabelColor = colors.navy,
    unfocusedLabelColor = colors.textSecondary,
    focusedLeadingIconColor = colors.navy,
    unfocusedLeadingIconColor = colors.textSecondary,
    focusedTrailingIconColor = colors.navy,
    unfocusedTrailingIconColor = colors.textSecondary,
    focusedPlaceholderColor = colors.textSecondary.copy(alpha = 0.7f),
    unfocusedPlaceholderColor = colors.textSecondary.copy(alpha = 0.7f),
    focusedSupportingTextColor = colors.textSecondary,
    unfocusedSupportingTextColor = colors.textSecondary
)
@Suppress("DEPRECATION")
private fun appVersionName(context: Context): String? = try {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName
} catch (e: Exception) {
    null
}