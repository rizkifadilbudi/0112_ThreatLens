package com.example.threatlens.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.threatlens.data.repository.AppResult
import com.example.threatlens.data.repository.ThreatLensRepository
import com.example.threatlens.model.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val registerSuccess: Boolean = false
)

class AuthViewModel(private val repository: ThreatLensRepository) : ViewModel() {

    val session: StateFlow<UserSession?> = repository.sessionFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email dan password tidak boleh kosong.") }
            return
        }
        if (cleanEmail.length > 100 || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid (maks. 100 karakter).") }
            return
        }
        if (password.length > 64) {
            _uiState.update { it.copy(errorMessage = "Password maksimal 64 karakter.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val res = repository.login(cleanEmail, password)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = res.message)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun register(nama: String, email: String, password: String, confirmPassword: String) {
        val cleanNama = nama.trim()
        val cleanEmail = email.trim()
        if (cleanNama.isEmpty() || cleanEmail.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom wajib diisi.") }
            return
        }
        if (cleanNama.length !in 3..100) {
            _uiState.update { it.copy(errorMessage = "Nama harus terdiri dari 3 sampai 100 karakter.") }
            return
        }
        if (cleanEmail.length > 100 || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid (maks. 100 karakter).") }
            return
        }
        if (password.length !in 8..64) {
            _uiState.update { it.copy(errorMessage = "Password harus terdiri dari 8 sampai 64 karakter.") }
            return
        }
        if (password != confirmPassword) {
            _uiState.update { it.copy(errorMessage = "Konfirmasi password tidak cocok.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, registerSuccess = false) }
            when (val res = repository.register(cleanNama, cleanEmail, password)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = res.message,
                            registerSuccess = true
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun logout(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.logout()
            _uiState.update { AuthUiState() }
            onDone()
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null, registerSuccess = false) }
    }
}
