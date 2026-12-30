package com.example.threatlens.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.threatlens.data.repository.AppResult
import com.example.threatlens.data.repository.ThreatLensRepository
import com.example.threatlens.model.SavedLocalFile
import com.example.threatlens.model.WatchlistItem
import com.example.threatlens.model.WatchlistRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WatchlistUiState(
    val isLoading: Boolean = false,
    val items: List<WatchlistItem> = emptyList(),
    val savedFiles: List<SavedLocalFile> = emptyList(),
    val searchQuery: String = "",
    val dangerFilter: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class WatchlistViewModel(private val repository: ThreatLensRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(WatchlistUiState())
    val uiState: StateFlow<WatchlistUiState> = _uiState.asStateFlow()

    fun loadWatchlist(
        query: String = _uiState.value.searchQuery,
        dangerLevel: String? = _uiState.value.dangerFilter
    ) {
        _uiState.update {
            it.copy(searchQuery = query, dangerFilter = dangerLevel, isLoading = true, errorMessage = null)
        }
        viewModelScope.launch {
            when (val res = repository.getWatchlist(
                query = query.ifBlank { null },
                tingkatBahaya = dangerLevel
            )) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false, items = res.data) }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun createWatchlist(
        indikator: String,
        jenis: String,
        tingkatBahaya: String,
        statusAktif: Boolean,
        idReport: Int? = null
    ) {
        if (indikator.isBlank() || jenis.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Indikator ancaman dan jenis indikator wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = WatchlistRequest(
                idReport = idReport,
                indikatorAncaman = indikator.trim(),
                jenisIndikator = jenis.trim(),
                tingkatBahaya = tingkatBahaya,
                statusAktif = statusAktif
            )
            when (val res = repository.createWatchlist(req)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadWatchlist()
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun updateWatchlist(
        id: Int,
        indikator: String,
        jenis: String,
        tingkatBahaya: String,
        statusAktif: Boolean
    ) {
        if (indikator.isBlank() || jenis.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Indikator ancaman dan jenis indikator wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = WatchlistRequest(
                indikatorAncaman = indikator.trim(),
                jenisIndikator = jenis.trim(),
                tingkatBahaya = tingkatBahaya,
                statusAktif = statusAktif
            )
            when (val res = repository.updateWatchlist(id, req)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadWatchlist()
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteWatchlist(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteWatchlist(id)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadWatchlist()
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun saveWatchlistLocally() {
        viewModelScope.launch {
            when (val res = repository.saveWatchlistSummaryLocal(_uiState.value.items)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(successMessage = res.message) }
                    loadSavedFiles()
                }
                is AppResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun loadSavedFiles() {
        viewModelScope.launch {
            val files = repository.listSavedFiles()
            _uiState.update { it.copy(savedFiles = files) }
        }
    }

    fun deleteSavedFile(fileName: String) {
        viewModelScope.launch {
            val deleted = repository.deleteSavedFile(fileName)
            if (deleted) {
                _uiState.update { it.copy(successMessage = "File $fileName berhasil dihapus.") }
                loadSavedFiles()
            } else {
                _uiState.update { it.copy(errorMessage = "Gagal menghapus file $fileName.") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
