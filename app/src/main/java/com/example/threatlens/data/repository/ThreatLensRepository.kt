package com.example.threatlens.data.repository

import android.net.Uri
import com.example.threatlens.data.local.LocalFileStorage
import com.example.threatlens.data.local.TokenManager
import com.example.threatlens.data.remote.ThreatLensApi
import com.example.threatlens.model.*
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.IOException

sealed class AppResult<out T> {
    data class Success<T>(val data: T, val message: String = "") : AppResult<T>()
    data class Error(val message: String) : AppResult<Nothing>()
}

class ThreatLensRepository(
    private val api: ThreatLensApi,
    private val tokenManager: TokenManager,
    private val localFileStorage: LocalFileStorage
) {
    private val gson = Gson()

    val sessionFlow: Flow<UserSession?> = tokenManager.sessionFlow

    private suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): AppResult<T> {
        return withContext(Dispatchers.IO) {
            try {
                val response = call()
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    @Suppress("UNCHECKED_CAST")
                    AppResult.Success(body.data as T, body.message)
                } else {
                    val errorMsg = parseErrorMessage(response)
                    AppResult.Error(errorMsg)
                }
            } catch (_: IOException) {
                AppResult.Error("Gagal terhubung ke server. Periksa koneksi internet atau pastikan server aktif.")
            } catch (_: Exception) {
                AppResult.Error("Terjadi kesalahan tak terduga. Silakan coba lagi.")
            }
        }
    }

    private fun <T> parseErrorMessage(response: Response<ApiResponse<T>>): String {
        val bodyMsg = response.body()?.message
        if (!bodyMsg.isNullOrBlank()) return bodyMsg

        return try {
            val rawError = response.errorBody()?.string()
            if (!rawError.isNullOrBlank()) {
                val parsed = gson.fromJson(rawError, ApiResponse::class.java)
                parsed?.message ?: "Permintaan gagal (${response.code()})."
            } else {
                "Permintaan gagal (${response.code()})."
            }
        } catch (_: Exception) {
            "Permintaan gagal (${response.code()})."
        }
    }

    // --- Auth ---
    suspend fun register(nama: String, email: String, password: String): AppResult<User> {
        return safeApiCall { api.register(RegisterRequest(nama, email, password)) }
    }

    suspend fun login(email: String, password: String): AppResult<LoginData> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        if (result is AppResult.Success) {
            tokenManager.saveSession(
                accessToken = result.data.accessToken,
                refreshToken = result.data.refreshToken,
                user = result.data.user
            )
        }
        return result
    }

    suspend fun logout(): AppResult<Unit> {
        // Attempt server logout, always clear local tokens afterward
        try {
            withContext(Dispatchers.IO) { api.logout() }
        } catch (_: Exception) {
            // Proceed to clear local session even if server unreachable
        }
        tokenManager.clearSession()
        return AppResult.Success(Unit, "Logout berhasil.")
    }

    // --- Dashboard ---
    suspend fun getDashboardStats(): AppResult<DashboardStats> {
        return safeApiCall { api.getDashboardStats() }
    }

    // --- Reports ---
    suspend fun getReports(
        query: String? = null,
        status: String? = null,
        categoryId: Int? = null,
        mine: Boolean? = null
    ): AppResult<List<Report>> {
        return safeApiCall { api.getReports(query, status, categoryId, mine) }
    }

    suspend fun getReportDetail(id: Int): AppResult<ReportDetail> {
        return safeApiCall { api.getReportDetail(id) }
    }

    suspend fun createReport(
        idCategory: Int,
        judul: String,
        targetAncaman: String,
        deskripsi: String,
        evidenceUri: Uri?
    ): AppResult<Report> {
        return withContext(Dispatchers.IO) {
            val textPlain = "text/plain".toMediaType()
            val catPart = idCategory.toString().toRequestBody(textPlain)
            val judulPart = judul.toRequestBody(textPlain)
            val targetPart = targetAncaman.toRequestBody(textPlain)
            val deskPart = deskripsi.toRequestBody(textPlain)

            var tempFileToDelete: java.io.File? = null
            val buktiPart = if (evidenceUri != null) {
                val copied = localFileStorage.copyUriToTempFile(evidenceUri)
                if (copied != null) {
                    val (file, mime) = copied
                    tempFileToDelete = file
                    val reqFile = file.asRequestBody(mime.toMediaType())
                    MultipartBody.Part.createFormData("bukti", file.name, reqFile)
                } else {
                    null
                }
            } else {
                null
            }

            try {
                safeApiCall { api.createReport(catPart, judulPart, targetPart, deskPart, buktiPart) }
            } finally {
                tempFileToDelete?.delete()
            }
        }
    }

    suspend fun updateReport(id: Int, request: UpdateReportRequest): AppResult<Report> {
        return safeApiCall { api.updateReport(id, request) }
    }

    suspend fun moderateReport(id: Int, request: ModerateReportRequest): AppResult<Map<String, Any>> {
        return safeApiCall { api.moderateReport(id, request) }
    }

    suspend fun deleteReport(id: Int): AppResult<Unit> {
        return safeApiCall { api.deleteReport(id) }
    }

    // --- Report Notes ---
    suspend fun getReportNotes(
        query: String? = null,
        keputusan: String? = null,
        idReport: Int? = null
    ): AppResult<List<ReportNote>> {
        return safeApiCall { api.getReportNotes(query, keputusan, idReport) }
    }

    suspend fun createReportNote(request: CreateNoteRequest): AppResult<ReportNote> {
        return safeApiCall { api.createReportNote(request) }
    }

    suspend fun updateReportNote(id: Int, request: UpdateNoteRequest): AppResult<ReportNote> {
        return safeApiCall { api.updateReportNote(id, request) }
    }

    suspend fun deleteReportNote(id: Int): AppResult<Unit> {
        return safeApiCall { api.deleteReportNote(id) }
    }

    // --- Categories ---
    suspend fun getCategories(query: String? = null): AppResult<List<ThreatCategory>> {
        return safeApiCall { api.getCategories(query) }
    }

    suspend fun createCategory(request: CategoryRequest): AppResult<ThreatCategory> {
        return safeApiCall { api.createCategory(request) }
    }

    suspend fun updateCategory(id: Int, request: CategoryRequest): AppResult<ThreatCategory> {
        return safeApiCall { api.updateCategory(id, request) }
    }

    suspend fun deleteCategory(id: Int): AppResult<Unit> {
        return safeApiCall { api.deleteCategory(id) }
    }

    // --- Watchlist ---
    suspend fun getWatchlist(
        query: String? = null,
        tingkatBahaya: String? = null,
        statusAktif: Boolean? = null
    ): AppResult<List<WatchlistItem>> {
        return safeApiCall { api.getWatchlist(query, tingkatBahaya, statusAktif) }
    }

    suspend fun createWatchlist(request: WatchlistRequest): AppResult<WatchlistItem> {
        return safeApiCall { api.createWatchlist(request) }
    }

    suspend fun updateWatchlist(id: Int, request: WatchlistRequest): AppResult<WatchlistItem> {
        return safeApiCall { api.updateWatchlist(id, request) }
    }

    suspend fun deleteWatchlist(id: Int): AppResult<Unit> {
        return safeApiCall { api.deleteWatchlist(id) }
    }

    // --- Users & Profile ---
    suspend fun getProfile(): AppResult<User> {
        val result = safeApiCall { api.getProfile() }
        if (result is AppResult.Success) {
            tokenManager.updateProfileCache(result.data)
        }
        return result
    }

    suspend fun updateProfile(request: UpdateProfileRequest): AppResult<User> {
        val result = safeApiCall { api.updateProfile(request) }
        if (result is AppResult.Success) {
            tokenManager.updateProfileCache(result.data)
        }
        return result
    }

    suspend fun getUsers(query: String? = null, role: String? = null): AppResult<List<User>> {
        return safeApiCall { api.getUsers(query, role) }
    }

    suspend fun createUser(request: AdminUserRequest): AppResult<User> {
        return safeApiCall { api.createUser(request) }
    }

    suspend fun updateUser(id: Int, request: AdminUserRequest): AppResult<User> {
        return safeApiCall { api.updateUser(id, request) }
    }

    suspend fun deleteUser(id: Int): AppResult<Unit> {
        return safeApiCall { api.deleteUser(id) }
    }

    // --- Local File Storage ---
    suspend fun saveReportSummaryLocal(report: ReportDetail): AppResult<String> = withContext(Dispatchers.IO) {
        try {
            val file = localFileStorage.saveReportSummary(report)
            AppResult.Success(file.name, "Ringkasan laporan disimpan: ${file.name}")
        } catch (_: Exception) {
            AppResult.Error("Gagal menyimpan ringkasan laporan ke penyimpanan lokal.")
        }
    }

    suspend fun saveWatchlistSummaryLocal(items: List<WatchlistItem>): AppResult<String> = withContext(Dispatchers.IO) {
        try {
            val file = localFileStorage.saveWatchlistSummary(items)
            AppResult.Success(file.name, "Daftar watchlist disimpan: ${file.name}")
        } catch (_: Exception) {
            AppResult.Error("Gagal menyimpan Threat Watchlist ke penyimpanan lokal.")
        }
    }

    suspend fun listSavedFiles(): List<SavedLocalFile> = withContext(Dispatchers.IO) {
        localFileStorage.listSavedFiles()
    }

    suspend fun deleteSavedFile(fileName: String): Boolean = withContext(Dispatchers.IO) {
        localFileStorage.deleteSavedFile(fileName)
    }
}
