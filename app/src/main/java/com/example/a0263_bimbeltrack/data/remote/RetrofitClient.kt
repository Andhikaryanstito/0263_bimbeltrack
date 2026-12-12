package com.example.a0263_bimbeltrack.data.remote

import com.example.a0263_bimbeltrack.data.local.TokenManager
import com.example.a0263_bimbeltrack.data.model.RefreshTokenRequest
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

/**
 * Factory RetrofitClient dengan AuthInterceptor (header Authorization Bearer)
 * dan TokenAuthenticator otomatis saat Access Token kedaluwarsa (SRS REQ-3 & 4.4).
 */
object RetrofitClient {

    fun create(tokenManager: TokenManager): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Klien terpisah khusus untuk panggilan refresh token agar tidak memicu loop autentikator
        val refreshRetrofit = Retrofit.Builder()
            .baseUrl(ApiEndpoints.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val refreshService = refreshRetrofit.create(ApiService::class.java)

        val authInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()
            val path = originalRequest.url.encodedPath
            val isPublicAuthRoute = path.endsWith("/auth/login") ||
                path.endsWith("/auth/register") ||
                path.endsWith("/auth/refresh")

            val token = tokenManager.getAccessToken()
            val requestBuilder = originalRequest.newBuilder()
            if (!isPublicAuthRoute && !token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
            chain.proceed(requestBuilder.build())
        }

        val tokenAuthenticator = object : Authenticator {
            override fun authenticate(route: Route?, response: Response): Request? {
                if (responseCount(response) >= 2) {
                    tokenManager.clearSession()
                    return null
                }

                val refreshToken = tokenManager.getRefreshToken() ?: return null
                synchronized(this) {
                    val currentToken = tokenManager.getAccessToken()
                    val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")
                    if (!currentToken.isNullOrBlank() && currentToken != requestToken) {
                        return response.request.newBuilder()
                            .header("Authorization", "Bearer $currentToken")
                            .build()
                    }

                    val refreshCall = refreshService.refreshTokenSync(RefreshTokenRequest(refreshToken))
                    val refreshResponse = try {
                        refreshCall.execute()
                    } catch (_: Exception) {
                        return null
                    }

                    val newAccessToken = refreshResponse.body()?.data?.accessToken
                    return if (refreshResponse.isSuccessful && !newAccessToken.isNullOrBlank()) {
                        tokenManager.updateAccessToken(newAccessToken)
                        response.request.newBuilder()
                            .header("Authorization", "Bearer $newAccessToken")
                            .build()
                    } else {
                        tokenManager.clearSession()
                        null
                    }
                }
            }
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator(tokenAuthenticator)
            .build()

        return Retrofit.Builder()
            .baseUrl(ApiEndpoints.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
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
