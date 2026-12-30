package com.example.threatlens.model

import com.google.gson.annotations.SerializedName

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
