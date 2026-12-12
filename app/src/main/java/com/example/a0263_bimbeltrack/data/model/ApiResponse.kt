package com.example.a0263_bimbeltrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Pembungkus respons JSON standar dari backend REST API 0263_API_bimbeltrack.
 */
data class ApiResponse<T>(
    val status: String,
    val message: String? = null,
    val data: T? = null
)

data class RegisterRequest(
    @SerializedName("nama_lengkap")
    val namaLengkap: String,
    val email: String,
    val password: String,
    val role: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class RefreshTokenData(
    val accessToken: String
)
