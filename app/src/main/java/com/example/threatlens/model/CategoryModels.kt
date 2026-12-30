package com.example.threatlens.model

import com.google.gson.annotations.SerializedName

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
