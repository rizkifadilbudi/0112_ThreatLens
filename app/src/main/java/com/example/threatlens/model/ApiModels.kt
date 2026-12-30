package com.example.threatlens.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

data class UserSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: Int,
    val nama: String,
    val email: String,
    val role: String
)

// Auth DTOs
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class LoginData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: User
)

data class RefreshData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)

// Entities
data class User(
    @SerializedName("id_user") val idUser: Int,
    val nama: String,
    val email: String,
    val role: String,
    @SerializedName("created_at") val createdAt: String? = null
)

data class UpdateProfileRequest(
    val nama: String,
    val email: String,
    val password: String? = null
)

data class AdminUserRequest(
    val nama: String,
    val email: String,
    val role: String,
    val password: String? = null
)

data class ThreatCategory(
    @SerializedName("id_category") val idCategory: Int,
    @SerializedName("nama_kategori") val namaKategori: String,
    val deskripsi: String? = null,
    @SerializedName("tingkat_risiko") val tingkatRisiko: String
)

data class CategoryRequest(
    @SerializedName("nama_kategori") val namaKategori: String,
    val deskripsi: String? = null,
    @SerializedName("tingkat_risiko") val tingkatRisiko: String
)

data class Report(
    @SerializedName("id_report") val idReport: Int,
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("pelapor_nama") val pelaporNama: String? = null,
    @SerializedName("pelapor_email") val pelaporEmail: String? = null,
    @SerializedName("id_category") val idCategory: Int,
    @SerializedName("nama_kategori") val namaKategori: String? = null,
    @SerializedName("tingkat_risiko") val tingkatRisiko: String? = null,
    val judul: String,
    @SerializedName("target_ancaman") val targetAncaman: String,
    val deskripsi: String,
    @SerializedName("bukti_file_path") val buktiFilePath: String? = null,
    val status: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("latest_note") val latestNote: String? = null,
    @SerializedName("latest_keputusan") val latestKeputusan: String? = null,
    @SerializedName("latest_verified_at") val latestVerifiedAt: String? = null,
    @SerializedName("latest_admin_nama") val latestAdminNama: String? = null
)

data class ReportDetail(
    @SerializedName("id_report") val idReport: Int,
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("pelapor_nama") val pelaporNama: String? = null,
    @SerializedName("pelapor_email") val pelaporEmail: String? = null,
    @SerializedName("id_category") val idCategory: Int,
    @SerializedName("nama_kategori") val namaKategori: String? = null,
    @SerializedName("tingkat_risiko") val tingkatRisiko: String? = null,
    val judul: String,
    @SerializedName("target_ancaman") val targetAncaman: String,
    val deskripsi: String,
    @SerializedName("bukti_file_path") val buktiFilePath: String? = null,
    val status: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    val notes: List<ReportNote> = emptyList(),
    @SerializedName("watchlist_entry") val watchlistEntry: WatchlistItem? = null
)

data class UpdateReportRequest(
    @SerializedName("id_category") val idCategory: Int,
    val judul: String,
    @SerializedName("target_ancaman") val targetAncaman: String,
    val deskripsi: String,
    val keterangan: String? = null
)

data class ModerateReportRequest(
    val status: String,
    val keterangan: String,
    @SerializedName("add_to_watchlist") val addToWatchlist: Boolean = false,
    @SerializedName("jenis_indikator") val jenisIndikator: String = "URL",
    @SerializedName("tingkat_bahaya") val tingkatBahaya: String = "tinggi"
)

data class ReportNote(
    @SerializedName("id_note") val idNote: Int,
    @SerializedName("id_report") val idReport: Int,
    @SerializedName("report_judul") val reportJudul: String? = null,
    @SerializedName("report_target") val reportTarget: String? = null,
    @SerializedName("id_admin") val idAdmin: Int,
    @SerializedName("admin_nama") val adminNama: String? = null,
    val keterangan: String,
    val keputusan: String,
    @SerializedName("tanggal_verifikasi") val tanggalVerifikasi: String? = null
)

data class CreateNoteRequest(
    @SerializedName("id_report") val idReport: Int,
    val keterangan: String,
    val keputusan: String
)

data class UpdateNoteRequest(
    val keterangan: String,
    val keputusan: String
)

data class WatchlistItem(
    @SerializedName("id_watchlist") val idWatchlist: Int,
    @SerializedName("id_report") val idReport: Int? = null,
    @SerializedName("report_judul") val reportJudul: String? = null,
    @SerializedName("indikator_ancaman") val indikatorAncaman: String,
    @SerializedName("jenis_indikator") val jenisIndikator: String,
    @SerializedName("tingkat_bahaya") val tingkatBahaya: String,
    @SerializedName("status_aktif") val statusAktif: Boolean = true,
    @SerializedName("created_at") val createdAt: String? = null
)

data class WatchlistRequest(
    @SerializedName("id_report") val idReport: Int? = null,
    @SerializedName("indikator_ancaman") val indikatorAncaman: String,
    @SerializedName("jenis_indikator") val jenisIndikator: String,
    @SerializedName("tingkat_bahaya") val tingkatBahaya: String,
    @SerializedName("status_aktif") val statusAktif: Boolean = true
)

data class DashboardStats(
    @SerializedName("total_reports") val totalReports: Int = 0,
    @SerializedName("pending_reports") val pendingReports: Int = 0,
    @SerializedName("approved_reports") val approvedReports: Int = 0,
    @SerializedName("rejected_reports") val rejectedReports: Int = 0,
    @SerializedName("total_watchlist") val totalWatchlist: Int = 0,
    @SerializedName("active_watchlist") val activeWatchlist: Int = 0,
    @SerializedName("total_categories") val totalCategories: Int = 0,
    @SerializedName("total_users") val totalUsers: Int = 0
)

data class SavedLocalFile(
    val fileName: String,
    val lastModified: Long,
    val sizeBytes: Long,
    val content: String
)
