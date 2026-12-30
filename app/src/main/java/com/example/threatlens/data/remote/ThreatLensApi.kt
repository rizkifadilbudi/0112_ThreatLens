package com.example.threatlens.data.remote

import com.example.threatlens.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ThreatLensApi {

    // Auth
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<User>>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("api/auth/refresh")
    fun refreshSync(@Body request: RefreshRequest): Call<ApiResponse<RefreshData>>

    @POST("api/auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    // Dashboard
    @GET("api/dashboard/stats")
    suspend fun getDashboardStats(): Response<ApiResponse<DashboardStats>>

    // Reports
    @GET("api/reports")
    suspend fun getReports(
        @Query("q") query: String? = null,
        @Query("status") status: String? = null,
        @Query("category_id") categoryId: Int? = null,
        @Query("mine") mine: Boolean? = null
    ): Response<ApiResponse<List<Report>>>

    @GET("api/reports/{id}")
    suspend fun getReportDetail(@Path("id") id: Int): Response<ApiResponse<ReportDetail>>

    @Multipart
    @POST("api/reports")
    suspend fun createReport(
        @Part("id_category") idCategory: RequestBody,
        @Part("judul") judul: RequestBody,
        @Part("target_ancaman") targetAncaman: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part bukti: MultipartBody.Part? = null
    ): Response<ApiResponse<Report>>

    @PUT("api/reports/{id}")
    suspend fun updateReport(
        @Path("id") id: Int,
        @Body request: UpdateReportRequest
    ): Response<ApiResponse<Report>>

    @PATCH("api/reports/{id}/moderate")
    suspend fun moderateReport(
        @Path("id") id: Int,
        @Body request: ModerateReportRequest
    ): Response<ApiResponse<Map<String, Any>>>

    @DELETE("api/reports/{id}")
    suspend fun deleteReport(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Report Notes
    @GET("api/report-notes")
    suspend fun getReportNotes(
        @Query("q") query: String? = null,
        @Query("keputusan") keputusan: String? = null,
        @Query("id_report") idReport: Int? = null
    ): Response<ApiResponse<List<ReportNote>>>

    @POST("api/report-notes")
    suspend fun createReportNote(@Body request: CreateNoteRequest): Response<ApiResponse<ReportNote>>

    @PUT("api/report-notes/{id}")
    suspend fun updateReportNote(
        @Path("id") id: Int,
        @Body request: UpdateNoteRequest
    ): Response<ApiResponse<ReportNote>>

    @DELETE("api/report-notes/{id}")
    suspend fun deleteReportNote(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Categories
    @GET("api/categories")
    suspend fun getCategories(@Query("q") query: String? = null): Response<ApiResponse<List<ThreatCategory>>>

    @POST("api/categories")
    suspend fun createCategory(@Body request: CategoryRequest): Response<ApiResponse<ThreatCategory>>

    @PUT("api/categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: Int,
        @Body request: CategoryRequest
    ): Response<ApiResponse<ThreatCategory>>

    @DELETE("api/categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Threat Watchlist
    @GET("api/watchlist")
    suspend fun getWatchlist(
        @Query("q") query: String? = null,
        @Query("tingkat_bahaya") tingkatBahaya: String? = null,
        @Query("status_aktif") statusAktif: Boolean? = null
    ): Response<ApiResponse<List<WatchlistItem>>>

    @POST("api/watchlist")
    suspend fun createWatchlist(@Body request: WatchlistRequest): Response<ApiResponse<WatchlistItem>>

    @PUT("api/watchlist/{id}")
    suspend fun updateWatchlist(
        @Path("id") id: Int,
        @Body request: WatchlistRequest
    ): Response<ApiResponse<WatchlistItem>>

    @DELETE("api/watchlist/{id}")
    suspend fun deleteWatchlist(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Users & Profile
    @GET("api/users/profile")
    suspend fun getProfile(): Response<ApiResponse<User>>

    @PUT("api/users/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<User>>

    @GET("api/users")
    suspend fun getUsers(
        @Query("q") query: String? = null,
        @Query("role") role: String? = null
    ): Response<ApiResponse<List<User>>>

    @POST("api/users")
    suspend fun createUser(@Body request: AdminUserRequest): Response<ApiResponse<User>>

    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body request: AdminUserRequest
    ): Response<ApiResponse<User>>

    @DELETE("api/users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): Response<ApiResponse<Unit>>
}
