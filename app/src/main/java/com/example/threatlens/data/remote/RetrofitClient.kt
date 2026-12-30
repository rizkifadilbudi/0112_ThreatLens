package com.example.threatlens.data.remote

import com.example.threatlens.BuildConfig
import com.example.threatlens.data.local.TokenManager
import com.example.threatlens.model.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath

        // Do not attach bearer token to login, register, or refresh
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) {
            return chain.proceed(original)
        }

        val token = runBlocking { tokenManager.getAccessToken() }
        val requestBuilder = original.newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }
        return chain.proceed(requestBuilder.build())
    }
}

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: ThreatLensApi
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Avoid infinite retry loops
        if (responseCount(response) >= 2) {
            runBlocking { tokenManager.clearSession() }
            return null
        }

        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) {
            return null
        }

        synchronized(this) {
            val currentRefreshToken = runBlocking { tokenManager.getRefreshToken() }
            if (currentRefreshToken.isNullOrBlank()) {
                runBlocking { tokenManager.clearSession() }
                return null
            }

            return try {
                val refreshResponse = refreshApi.refreshSync(RefreshRequest(currentRefreshToken)).execute()
                val body = refreshResponse.body()
                if (refreshResponse.isSuccessful && body?.success == true && body.data != null) {
                    val newAccess = body.data.accessToken
                    val newRefresh = body.data.refreshToken
                    runBlocking { tokenManager.updateTokens(newAccess, newRefresh) }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer $newAccess")
                        .build()
                } else {
                    runBlocking { tokenManager.clearSession() }
                    null
                }
            } catch (_: Exception) {
                runBlocking { tokenManager.clearSession() }
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}

object RetrofitClient {
    @Volatile
    private var apiInstance: ThreatLensApi? = null

    fun getApi(tokenManager: TokenManager): ThreatLensApi {
        return apiInstance ?: synchronized(this) {
            apiInstance ?: buildApi(tokenManager).also { apiInstance = it }
        }
    }

    private fun buildApi(tokenManager: TokenManager): ThreatLensApi {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        // Plain Retrofit instance used exclusively for token refresh
        val refreshClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        val refreshApi = Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ThreatLensApi::class.java)

        val mainClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenManager))
            .authenticator(TokenAuthenticator(tokenManager, refreshApi))
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(mainClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ThreatLensApi::class.java)
    }

    fun buildMediaUrl(path: String?): String? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        val base = BuildConfig.BASE_URL.trimEnd('/')
        val cleanPath = if (path.startsWith("/")) path else "/$path"
        return "$base$cleanPath"
    }
}
