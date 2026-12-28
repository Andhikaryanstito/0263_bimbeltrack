package com.example.a0263_bimbeltrack.data.repository

import com.example.a0263_bimbeltrack.data.local.TokenManager
import com.example.a0263_bimbeltrack.data.model.ApiResponse
import com.example.a0263_bimbeltrack.data.model.AuthResponse
import com.example.a0263_bimbeltrack.data.model.LoginRequest
import com.example.a0263_bimbeltrack.data.model.RegisterRequest
import com.example.a0263_bimbeltrack.data.model.User
import com.example.a0263_bimbeltrack.data.remote.ApiService
import com.example.a0263_bimbeltrack.domain.repository.AuthRepositoryContract
import com.google.gson.Gson
import java.io.IOException

/**
 * Repository autentikasi penghubung antara ViewModel, Retrofit REST API, dan TokenManager terenkripsi.
 */
class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : AuthRepositoryContract {
    private val gson = Gson()

    override suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim().lowercase(), password))
            if (response.isSuccessful) {
                val authData = response.body()?.data
                if (authData != null) {
                    tokenManager.saveSession(
                        accessToken = authData.accessToken,
                        refreshToken = authData.refreshToken,
                        userId = authData.user.id,
                        namaLengkap = authData.user.namaLengkap,
                        email = authData.user.email,
                        role = authData.user.role
                    )
                    Result.success(authData)
                } else {
                    Result.failure(Exception("Respons login dari server kosong."))
                }
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string(), "Gagal login. Periksa email dan kata sandi.")
                Result.failure(Exception(errMsg))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan tidak terduga saat login."))
        }
    }

    override suspend fun register(
        namaLengkap: String,
        email: String,
        password: String,
        role: String
    ): Result<User> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    namaLengkap = namaLengkap.trim(),
                    email = email.trim().lowercase(),
                    password = password,
                    role = role
                )
            )
            if (response.isSuccessful) {
                val createdUser = response.body()?.data
                if (createdUser != null) {
                    Result.success(createdUser)
                } else {
                    Result.failure(Exception("Respons registrasi dari server kosong."))
                }
            } else {
                val errMsg = parseErrorMessage(response.errorBody()?.string(), "Registrasi gagal. Periksa kembali isian Anda.")
                Result.failure(Exception(errMsg))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan tidak terduga saat registrasi."))
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            runCatching { apiService.logout() }
            tokenManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            tokenManager.clearSession()
            Result.failure(e)
        }
    }

    override fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    override fun getSavedRole(): String? = tokenManager.getUserRole()

    override fun getSavedUserId(): Int = tokenManager.getUserId()

    override fun getSavedUserName(): String = tokenManager.getUserName()

    override fun getSavedUserEmail(): String = tokenManager.getUserEmail()

    override fun getRememberedEmail(): String = tokenManager.getRememberedEmail()

    override fun saveRememberedEmail(email: String) = tokenManager.saveRememberedEmail(email)

    override fun clearRememberedEmail() = tokenManager.clearRememberedEmail()

    private fun parseErrorMessage(rawBody: String?, fallback: String): String {
        if (rawBody.isNullOrBlank()) return fallback
        return try {
            val parsed = gson.fromJson(rawBody, ApiResponse::class.java)
            parsed?.message?.takeIf { it.isNotBlank() } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
