package com.example.threatlens.model

import com.google.gson.annotations.SerializedName

data class UserSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: Int,
    val nama: String,
    val email: String,
    val role: String
)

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
