package com.example.threatlens.model

import com.google.gson.annotations.SerializedName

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
