package com.example.threatlens.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.threatlens.ui.components.FieldCounterText
import com.example.threatlens.ui.components.HairlineDivider
import com.example.threatlens.ui.components.InputLimits
import com.example.threatlens.ui.components.SectionEyebrow
import com.example.threatlens.ui.components.ThreatLensBrandMark
import com.example.threatlens.ui.theme.*
import com.example.threatlens.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = SurfaceCanvas,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Left-aligned editorial brand header (flat ink, zero generic gradients)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfacePaper)
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ThreatLensBrandMark(size = 34.dp, tint = TextPrimary, accent = BrandIndigo)
                    Column {
                        Text(
                            text = "ThreatLens",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        SectionEyebrow(text = "CYBER THREAT INTELLIGENCE")
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Masuk ke Sistem",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Autentikasi akun User atau Admin untuk melaporkan dan memverifikasi indikator ancaman siber.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            HairlineDivider()

            // Flat structured form
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionEyebrow(text = "ALAMAT EMAIL")
                    OutlinedTextField(
                        value = email,
                        onValueChange = { if (it.length <= InputLimits.MAX_EMAIL) email = it },
                        placeholder = { Text("nama@domain.com", color = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = SurfaceSubtle,
                            unfocusedContainerColor = SurfaceSubtle,
                            focusedBorderColor = BrandIndigo,
                            unfocusedBorderColor = OutlineSlate,
                            cursorColor = BrandIndigo
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionEyebrow(text = "KATA SANDI")
                    OutlinedTextField(
                        value = password,
                        onValueChange = { if (it.length <= InputLimits.MAX_PASSWORD) password = it },
                        placeholder = { Text("Masukkan password", color = TextMuted) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = TextMuted
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = SurfaceSubtle,
                            unfocusedContainerColor = SurfaceSubtle,
                            focusedBorderColor = BrandIndigo,
                            unfocusedBorderColor = OutlineSlate,
                            cursorColor = BrandIndigo
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = { authViewModel.login(email, password) },
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Masuk", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                }

                HairlineDivider(modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Belum memiliki akun pelapor?",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    TextButton(
                        onClick = onNavigateToRegister,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Daftar Akun",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = CyberNavyPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onNavigateBackToLogin: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsState()
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.registerSuccess) {
        if (uiState.registerSuccess) {
            onNavigateBackToLogin()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = SurfaceCanvas,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfacePaper)
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                SectionEyebrow(text = "PENDAFTARAN AKUN BARU")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Buat Akun ThreatLens",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Akun baru otomatis terdaftar sebagai pelapor masyarakat (User).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            HairlineDivider()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = SurfaceSubtle,
                    unfocusedContainerColor = SurfaceSubtle,
                    focusedBorderColor = BrandIndigo,
                    unfocusedBorderColor = OutlineSlate,
                    cursorColor = BrandIndigo
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionEyebrow(text = "NAMA LENGKAP")
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { if (it.length <= InputLimits.MAX_NAME) nama = it },
                        placeholder = { Text("Nama lengkap Anda", color = TextMuted) },
                        isError = nama.isNotEmpty() && nama.trim().length < InputLimits.MIN_NAME,
                        supportingText = {
                            FieldCounterText(
                                current = nama.length,
                                max = InputLimits.MAX_NAME,
                                error = if (nama.isNotEmpty() && nama.trim().length < InputLimits.MIN_NAME) "Minimal ${InputLimits.MIN_NAME} karakter" else null
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionEyebrow(text = "ALAMAT EMAIL")
                    OutlinedTextField(
                        value = email,
                        onValueChange = { if (it.length <= InputLimits.MAX_EMAIL) email = it },
                        placeholder = { Text("nama@domain.com", color = TextMuted) },
                        supportingText = { FieldCounterText(current = email.length, max = InputLimits.MAX_EMAIL) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionEyebrow(text = "KATA SANDI (8–64 KARAKTER)")
                    OutlinedTextField(
                        value = password,
                        onValueChange = { if (it.length <= InputLimits.MAX_PASSWORD) password = it },
                        placeholder = { Text("Minimal 8 karakter", color = TextMuted) },
                        isError = password.isNotEmpty() && password.length < InputLimits.MIN_PASSWORD,
                        supportingText = {
                            FieldCounterText(
                                current = password.length,
                                max = InputLimits.MAX_PASSWORD,
                                error = if (password.isNotEmpty() && password.length < InputLimits.MIN_PASSWORD) "Minimal ${InputLimits.MIN_PASSWORD} karakter" else null
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = TextMuted
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionEyebrow(text = "KONFIRMASI KATA SANDI")
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { if (it.length <= InputLimits.MAX_PASSWORD) confirmPassword = it },
                        placeholder = { Text("Ulangi kata sandi", color = TextMuted) },
                        isError = confirmPassword.isNotEmpty() && confirmPassword != password,
                        supportingText = {
                            if (confirmPassword.isNotEmpty() && confirmPassword != password) {
                                Text("Konfirmasi password tidak cocok", color = StatusRejected, style = MaterialTheme.typography.bodySmall)
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = { authViewModel.register(nama, email, password, confirmPassword) },
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Daftar", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sudah memiliki akun?",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    TextButton(onClick = onNavigateBackToLogin) {
                        Text(
                            text = "Kembali ke Login",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = CyberNavyPrimary
                        )
                    }
                }
            }
        }
    }
}
