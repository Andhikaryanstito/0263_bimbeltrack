package com.example.a0263_bimbeltrack.domain.repository

import com.example.a0263_bimbeltrack.data.model.AuthResponse
import com.example.a0263_bimbeltrack.data.model.User

// Kontrak repository autentikasi untuk memisahkan logika UI (ViewModel) dari detail API dan Keystore
interface AuthRepositoryContract {
    suspend fun login(email: String, password: String): Result<AuthResponse>
    suspend fun register(namaLengkap: String, email: String, password: String, role: String): Result<User>
    suspend fun logout(): Result<Unit>
    fun isLoggedIn(): Boolean
    fun getSavedRole(): String?
    fun getSavedUserId(): Int
    fun getSavedUserName(): String
    fun getSavedUserEmail(): String
    fun getRememberedEmail(): String
    fun saveRememberedEmail(email: String)
    fun clearRememberedEmail()
}
