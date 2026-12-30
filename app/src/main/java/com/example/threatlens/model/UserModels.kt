package com.example.threatlens.model

import com.google.gson.annotations.SerializedName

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
