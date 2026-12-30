package com.example.threatlens.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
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
import com.example.threatlens.ui.components.StatusBadge
import com.example.threatlens.ui.theme.CyberNavyPrimary
import com.example.threatlens.ui.theme.StatusRejected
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

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Profil Akun", fontWeight = FontWeight.Bold) })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar & Role Card
            Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(CyberNavyPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(email, style = MaterialTheme.typography.bodySmall)
                    }
                    StatusBadge(label = session.role)
                }
            }

            // Edit Profile Form (SRS 3.6)
            Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Edit Profil", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("Password Baru (kosongkan jika tidak diubah)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { masterViewModel.updateProfile(nama, email, newPassword) },
                        enabled = !masterState.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan Perubahan")
                    }
                }
            }

            // Local Files Shortcut
            OutlinedButton(
                onClick = onOpenSavedFiles,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Folder, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Buka File Tersimpan Lokal")
            }

            // Logout Button (SRS 3.7)
            Button(
                onClick = { showLogoutDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = StatusRejected),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout", fontWeight = FontWeight.Bold)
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
