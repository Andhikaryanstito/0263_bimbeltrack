package com.example.a0263_bimbeltrack.data.repository

import com.example.a0263_bimbeltrack.data.model.ApiResponse
import com.example.a0263_bimbeltrack.data.model.ProfilTentor
import com.example.a0263_bimbeltrack.data.model.ProfilTentorRequest
import com.example.a0263_bimbeltrack.data.remote.ApiService
import com.example.a0263_bimbeltrack.domain.repository.ProfilTentorRepositoryContract
import com.google.gson.Gson
import java.io.IOException

/**
 * Repository pengelolaan profil dan panduan ketersediaan mengajar Tentor (SRS REQ-8).
 */
class ProfilTentorRepository(
    private val apiService: ApiService
) : ProfilTentorRepositoryContract {
    private val gson = Gson()

    override suspend fun getProfil(): Result<ProfilTentor?> {
        return try {
            val response = apiService.getProfilTentor()
            if (response.isSuccessful) {
                Result.success(response.body()?.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat profil tentor.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memuat profil tentor."))
        }
    }

    override suspend fun upsertProfil(
        gelarAkademik: String,
        keahlianMapel: String,
        jadwalKetersediaan: String,
        kontakTelepon: String
    ): Result<ProfilTentor> {
        return try {
            val response = apiService.upsertProfilTentor(
                ProfilTentorRequest(
                    gelarAkademik = gelarAkademik.trim(),
                    keahlianMapel = keahlianMapel.trim(),
                    jadwalKetersediaan = jadwalKetersediaan.trim(),
                    kontakTelepon = kontakTelepon.trim()
                )
            )
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception("Respons penyimpanan profil kosong."))
                }
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menyimpan profil tentor.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat menyimpan profil tentor."))
        }
    }

    private fun parseError(rawBody: String?, fallback: String): String {
        if (rawBody.isNullOrBlank()) return fallback
        return try {
            gson.fromJson(rawBody, ApiResponse::class.java)?.message?.takeIf { it.isNotBlank() } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
