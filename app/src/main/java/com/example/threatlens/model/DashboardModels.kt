package com.example.threatlens.model

import com.google.gson.annotations.SerializedName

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
