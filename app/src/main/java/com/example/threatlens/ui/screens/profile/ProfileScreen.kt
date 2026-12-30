package com.example.threatlens.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.threatlens.model.UserSession
import com.example.threatlens.ui.components.ConfirmActionDialog
import com.example.threatlens.ui.components.FieldCounterText
import com.example.threatlens.ui.components.HairlineDivider
import com.example.threatlens.ui.components.InputLimits
import com.example.threatlens.ui.components.SectionEyebrow
import com.example.threatlens.ui.components.StatusBadge
import com.example.threatlens.ui.theme.*
import com.example.threatlens.viewmodel.AuthViewModel
import com.example.threatlens.viewmodel.MasterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    session: UserSession,
    masterViewModel: MasterViewModel,
    authViewModel: AuthViewModel,
    onOpenSavedFiles: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val masterState by masterViewModel.uiState.collectAsState()
    var nama by remember { mutableStateOf(session.nama) }
    var email by remember { mutableStateOf(session.email) }
    var newPassword by remember { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        masterViewModel.loadProfile()
    }

    LaunchedEffect(masterState.profile) {
        masterState.profile?.let {
            nama = it.nama
            email = it.email
        }
    }

    LaunchedEffect(masterState.errorMessage, masterState.successMessage) {
        masterState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            masterViewModel.clearMessages()
        }
        masterState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            newPassword = ""
            masterViewModel.clearMessages()
        }
    }

    val initials = remember(nama) {
        nama.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "TL" }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedContainerColor = SurfaceSubtle,
        unfocusedContainerColor = SurfaceSubtle,
        focusedBorderColor = BrandIndigo,
        unfocusedBorderColor = OutlineSlate,
        cursorColor = BrandIndigo
    )

    Scaffold(
        containerColor = SurfaceCanvas,
        topBar = {
            Column(modifier = Modifier.background(SurfacePaper)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfacePaper),
                    title = {
                        Text(
                            text = "Profil Pengguna",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                )
                HairlineDivider()
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Identity Strip (flat paper, square monogram mark)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfacePaper)
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(BrandIndigo),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(nama, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        email,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = MonoFontFamily,
                        color = TextSecondary
                    )
                }
                StatusBadge(label = session.role)
            }

            HairlineDivider()

            // Edit Profile Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SectionEyebrow(text = "PEMBARUAN DATA AKUN")

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionEyebrow(text = "NAMA LENGKAP")
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { if (it.length <= InputLimits.MAX_NAME) nama = it },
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
                        supportingText = { FieldCounterText(current = email.length, max = InputLimits.MAX_EMAIL) },
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionEyebrow(text = "PASSWORD BARU (OPSIONAL, 8–64 KARAKTER)")
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { if (it.length <= InputLimits.MAX_PASSWORD) newPassword = it },
                        placeholder = { Text("Kosongkan jika tidak diubah", color = TextMuted) },
                        isError = newPassword.isNotEmpty() && newPassword.length < InputLimits.MIN_PASSWORD,
                        supportingText = {
                            FieldCounterText(
                                current = newPassword.length,
                                max = InputLimits.MAX_PASSWORD,
                                error = if (newPassword.isNotEmpty() && newPassword.length < InputLimits.MIN_PASSWORD) "Minimal ${InputLimits.MIN_PASSWORD} karakter" else null
                            )
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Button(
                    onClick = { masterViewModel.updateProfile(nama, email, newPassword) },
                    enabled = !masterState.isLoading,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandIndigo, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Simpan Perubahan", fontWeight = FontWeight.SemiBold)
                }
            }

            HairlineDivider()

            // Offline Storage & Session Control
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionEyebrow(text = "PENYIMPANAN & SESI")

                OutlinedButton(
                    onClick = onOpenSavedFiles,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, OutlineSlate),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text("Buka File Tersimpan Lokal", color = TextPrimary, fontWeight = FontWeight.Medium)
                }

                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, StatusRejected.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text("Logout dari Akun", color = StatusRejected, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = "Konfirmasi Logout",
            message = "Apakah Anda yakin ingin keluar dari akun ThreatLens?",
            confirmText = "Ya, Keluar",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                authViewModel.logout(onDone = onLoggedOut)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}
