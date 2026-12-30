package com.example.threatlens.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.threatlens.data.repository.AppResult
import com.example.threatlens.data.repository.ThreatLensRepository
import com.example.threatlens.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MasterUiState(
    val isLoading: Boolean = false,
    val stats: DashboardStats = DashboardStats(),
    val categories: List<ThreatCategory> = emptyList(),
    val users: List<User> = emptyList(),
    val profile: User? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class MasterViewModel(private val repository: ThreatLensRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MasterUiState())
    val uiState: StateFlow<MasterUiState> = _uiState.asStateFlow()

    fun loadDashboardStats() {
        viewModelScope.launch {
            when (val res = repository.getDashboardStats()) {
                is AppResult.Success -> _uiState.update { it.copy(stats = res.data) }
                is AppResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    // --- Categories ---
    fun loadCategories(query: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getCategories(query?.ifBlank { null })) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false, categories = res.data) }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun createCategory(nama: String, deskripsi: String, risiko: String) {
        val cleanNama = nama.trim()
        if (cleanNama.length !in 3..80) {
            _uiState.update { it.copy(errorMessage = "Nama kategori harus 3 sampai 80 karakter.") }
            return
        }
        if (deskripsi.trim().length > 500) {
            _uiState.update { it.copy(errorMessage = "Deskripsi kategori maksimal 500 karakter.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.createCategory(CategoryRequest(nama.trim(), deskripsi.trim().ifBlank { null }, risiko))) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadCategories()
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun updateCategory(id: Int, nama: String, deskripsi: String, risiko: String) {
        val cleanNama = nama.trim()
        if (cleanNama.length !in 3..80) {
            _uiState.update { it.copy(errorMessage = "Nama kategori harus 3 sampai 80 karakter.") }
            return
        }
        if (deskripsi.trim().length > 500) {
            _uiState.update { it.copy(errorMessage = "Deskripsi kategori maksimal 500 karakter.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.updateCategory(id, CategoryRequest(nama.trim(), deskripsi.trim().ifBlank { null }, risiko))) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadCategories()
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteCategory(id)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadCategories()
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    // --- Profile ---
    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getProfile()) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false, profile = res.data) }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun updateProfile(nama: String, email: String, newPassword: String) {
        val cleanNama = nama.trim()
        val cleanEmail = email.trim()
        if (cleanNama.length !in 3..100) {
            _uiState.update { it.copy(errorMessage = "Nama harus 3 sampai 100 karakter.") }
            return
        }
        if (cleanEmail.length > 100 || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid (maks. 100 karakter).") }
            return
        }
        if (newPassword.isNotEmpty() && newPassword.length !in 8..64) {
            _uiState.update { it.copy(errorMessage = "Password baru harus 8 sampai 64 karakter.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = UpdateProfileRequest(
                nama = cleanNama,
                email = cleanEmail,
                password = newPassword.ifBlank { null }
            )
            when (val res = repository.updateProfile(req)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, profile = res.data, successMessage = res.message)
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    // --- Admin User Management ---
    fun loadUsers(query: String? = null, role: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getUsers(query?.ifBlank { null }, role)) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false, users = res.data) }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun createUser(nama: String, email: String, password: String, role: String) {
        if (nama.trim().length !in 3..100) {
            _uiState.update { it.copy(errorMessage = "Nama harus 3 sampai 100 karakter.") }
            return
        }
        if (email.trim().length > 100 || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid (maks. 100 karakter).") }
            return
        }
        if (password.length !in 8..64) {
            _uiState.update { it.copy(errorMessage = "Password harus 8 sampai 64 karakter.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.createUser(AdminUserRequest(nama.trim(), email.trim(), role, password))) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadUsers()
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun updateUser(id: Int, nama: String, email: String, role: String, password: String) {
        if (nama.trim().length !in 3..100) {
            _uiState.update { it.copy(errorMessage = "Nama harus 3 sampai 100 karakter.") }
            return
        }
        if (email.trim().length > 100 || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid (maks. 100 karakter).") }
            return
        }
        if (password.isNotEmpty() && password.length !in 8..64) {
            _uiState.update { it.copy(errorMessage = "Password baru harus 8 sampai 64 karakter.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.updateUser(id, AdminUserRequest(nama.trim(), email.trim(), role, password.ifBlank { null }))) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadUsers()
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteUser(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteUser(id)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadUsers()
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
