package com.example.threatlens.model

import com.google.gson.annotations.SerializedName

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
