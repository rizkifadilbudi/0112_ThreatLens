package com.example.threatlens.viewmodel

import android.net.Uri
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

data class ReportUiState(
    val isLoading: Boolean = false,
    val reports: List<Report> = emptyList(),
    val selectedReport: ReportDetail? = null,
    val notesHistory: List<ReportNote> = emptyList(),
    val searchQuery: String = "",
    val statusFilter: String? = null,
    val onlyMine: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val reportCreated: Boolean = false,
    val reportDeleted: Boolean = false
)

class ReportViewModel(private val repository: ThreatLensRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    fun loadReports(
        query: String = _uiState.value.searchQuery,
        status: String? = _uiState.value.statusFilter,
        onlyMine: Boolean = _uiState.value.onlyMine
    ) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                statusFilter = status,
                onlyMine = onlyMine,
                isLoading = true,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            when (val res = repository.getReports(
                query = query.ifBlank { null },
                status = status,
                mine = if (onlyMine) true else null
            )) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, reports = res.data)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun loadReportDetail(reportId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, reportDeleted = false) }
            when (val res = repository.getReportDetail(reportId)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedReport = res.data)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun createReport(
        idCategory: Int?,
        judul: String,
        targetAncaman: String,
        deskripsi: String,
        evidenceUri: Uri?
    ) {
        val cleanJudul = judul.trim()
        val cleanTarget = targetAncaman.trim()
        val cleanDesc = deskripsi.trim()
        if (idCategory == null || cleanJudul.isEmpty() || cleanTarget.isEmpty() || cleanDesc.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Kategori, judul, target ancaman, dan deskripsi wajib diisi.") }
            return
        }
        if (cleanJudul.length !in 5..150) {
            _uiState.update { it.copy(errorMessage = "Judul laporan harus 5 sampai 150 karakter.") }
            return
        }
        if (cleanTarget.length !in 3..255) {
            _uiState.update { it.copy(errorMessage = "Target ancaman harus 3 sampai 255 karakter.") }
            return
        }
        if (cleanDesc.length !in 10..2000) {
            _uiState.update { it.copy(errorMessage = "Deskripsi laporan harus 10 sampai 2000 karakter.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, reportCreated = false) }
            when (val res = repository.createReport(idCategory, judul.trim(), targetAncaman.trim(), deskripsi.trim(), evidenceUri)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = res.message,
                            reportCreated = true
                        )
                    }
                    loadReports()
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun updateReport(
        reportId: Int,
        idCategory: Int,
        judul: String,
        targetAncaman: String,
        deskripsi: String,
        keterangan: String?
    ) {
        val cleanJudul = judul.trim()
        val cleanTarget = targetAncaman.trim()
        val cleanDesc = deskripsi.trim()
        if (cleanJudul.length !in 5..150) {
            _uiState.update { it.copy(errorMessage = "Judul laporan harus 5 sampai 150 karakter.") }
            return
        }
        if (cleanTarget.length !in 3..255) {
            _uiState.update { it.copy(errorMessage = "Target ancaman harus 3 sampai 255 karakter.") }
            return
        }
        if (cleanDesc.length !in 10..2000) {
            _uiState.update { it.copy(errorMessage = "Deskripsi laporan harus 10 sampai 2000 karakter.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = UpdateReportRequest(
                idCategory = idCategory,
                judul = judul.trim(),
                targetAncaman = targetAncaman.trim(),
                deskripsi = deskripsi.trim(),
                keterangan = keterangan?.trim()?.ifBlank { null }
            )
            when (val res = repository.updateReport(reportId, req)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadReportDetail(reportId)
                    loadReports()
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun moderateReport(
        reportId: Int,
        status: String,
        keterangan: String,
        addToWatchlist: Boolean,
        jenisIndikator: String,
        tingkatBahaya: String
    ) {
        val cleanKet = keterangan.trim()
        if (cleanKet.length !in 5..1000) {
            _uiState.update { it.copy(errorMessage = "Keterangan verifikasi Admin harus 5 sampai 1000 karakter.") }
            return
        }
        if (addToWatchlist && jenisIndikator.trim().length !in 2..50) {
            _uiState.update { it.copy(errorMessage = "Jenis indikator harus 2 sampai 50 karakter.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = ModerateReportRequest(
                status = status,
                keterangan = keterangan.trim(),
                addToWatchlist = addToWatchlist,
                jenisIndikator = jenisIndikator,
                tingkatBahaya = tingkatBahaya
            )
            when (val res = repository.moderateReport(reportId, req)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadReportDetail(reportId)
                    loadReports()
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun deleteReport(reportId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteReport(reportId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = res.message,
                            reportDeleted = true,
                            selectedReport = null
                        )
                    }
                    loadReports()
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    // --- Report Notes CRUDS ---
    fun loadNotesHistory(query: String? = null, keputusan: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getReportNotes(query = query?.ifBlank { null }, keputusan = keputusan)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, notesHistory = res.data)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun addReportNote(reportId: Int, keterangan: String, keputusan: String) {
        if (keterangan.trim().length !in 5..1000) {
            _uiState.update { it.copy(errorMessage = "Isi keterangan harus 5 sampai 1000 karakter.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.createReportNote(CreateNoteRequest(reportId, keterangan.trim(), keputusan))) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    loadReportDetail(reportId)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun updateReportNote(noteId: Int, reportId: Int?, keterangan: String, keputusan: String) {
        if (keterangan.trim().length !in 5..1000) {
            _uiState.update { it.copy(errorMessage = "Isi keterangan harus 5 sampai 1000 karakter.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.updateReportNote(noteId, UpdateNoteRequest(keterangan.trim(), keputusan))) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    if (reportId != null) loadReportDetail(reportId)
                    loadNotesHistory()
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun deleteReportNote(noteId: Int, reportId: Int?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.deleteReportNote(noteId)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.message) }
                    if (reportId != null) loadReportDetail(reportId)
                    loadNotesHistory()
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun saveReportLocally(report: ReportDetail) {
        viewModelScope.launch {
            when (val res = repository.saveReportSummaryLocal(report)) {
                is AppResult.Success -> _uiState.update { it.copy(successMessage = res.message) }
                is AppResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null,
                reportCreated = false,
                reportDeleted = false
            )
        }
    }
}
