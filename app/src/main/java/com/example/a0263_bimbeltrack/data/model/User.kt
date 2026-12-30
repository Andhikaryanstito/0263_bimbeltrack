package com.example.a0263_bimbeltrack.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Model akun pengguna untuk autentikasi JWT dan pemisahan peran (Siswa / Tentor).
 */
@Serializable
data class User(
    val id: Int = 0,
    @SerialName("nama_lengkap")
    val namaLengkap: String = "",
    val email: String = "",
    val role: String = "" // "siswa" atau "tentor"
)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: User
)
