package com.example.a0263_bimbeltrack.data.repository

import com.example.a0263_bimbeltrack.data.model.ApiResponse
import com.example.a0263_bimbeltrack.data.model.CatatanEvaluasi
import com.example.a0263_bimbeltrack.data.model.CreateEvaluasiRequest
import com.example.a0263_bimbeltrack.data.model.UpdateEvaluasiRequest
import com.example.a0263_bimbeltrack.data.remote.ApiService
import com.example.a0263_bimbeltrack.domain.repository.EvaluasiRepositoryContract
import com.google.gson.Gson
import java.io.IOException

// Repository penghubung ViewModel dan REST API untuk presensi serta evaluasi belajar
class EvaluasiRepository(
    private val apiService: ApiService
) : EvaluasiRepositoryContract {
    private val gson = Gson()

    // Mengambil dan mencari daftar riwayat evaluasi sesuai peran akun pada JWT
    override suspend fun getEvaluasi(query: String?): Result<List<CatatanEvaluasi>> {
        return try {
            val response = apiService.getEvaluasi(query?.trim()?.takeIf { it.isNotEmpty() })
            if (response.isSuccessful) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat riwayat evaluasi.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memuat riwayat evaluasi."))
        }
    }

    // Mencatat presensi dan evaluasi pertama kali untuk sesi Terjadwal yang sudah selesai
    override suspend fun createEvaluasi(
        jadwalSesiId: Int,
        statusKehadiran: String,
        nilaiLatihan: Int?,
        catatanEvaluasi: String?
    ): Result<CatatanEvaluasi> {
        return try {
            val response = apiService.createEvaluasi(
                CreateEvaluasiRequest(
                    jadwalSesiId = jadwalSesiId,
                    statusKehadiran = statusKehadiran,
                    nilaiLatihan = nilaiLatihan,
                    catatanEvaluasi = catatanEvaluasi?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
            if (response.isSuccessful) {
                val created = response.body()?.data
                if (created != null) Result.success(created)
                else Result.failure(Exception("Respons penyimpanan evaluasi dari server kosong."))
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menyimpan evaluasi.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat menyimpan evaluasi."))
        }
    }

    // Memperbarui data kehadiran, nilai latihan, atau catatan pada evaluasi yang sudah ada
    override suspend fun updateEvaluasi(
        evaluasiId: Int,
        statusKehadiran: String,
        nilaiLatihan: Int?,
        catatanEvaluasi: String?
    ): Result<CatatanEvaluasi> {
        return try {
            val response = apiService.updateEvaluasi(
                id = evaluasiId,
                request = UpdateEvaluasiRequest(
                    statusKehadiran = statusKehadiran,
                    nilaiLatihan = nilaiLatihan,
                    catatanEvaluasi = catatanEvaluasi?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
            if (response.isSuccessful) {
                val updated = response.body()?.data
                if (updated != null) Result.success(updated)
                else Result.failure(Exception("Respons pembaruan evaluasi dari server kosong."))
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui evaluasi.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memperbarui evaluasi."))
        }
    }

    // Mengambil pesan error dari respons JSON backend jika request ditolak server
    private fun parseError(rawBody: String?, fallback: String): String {
        if (rawBody.isNullOrBlank()) return fallback
        return try {
            gson.fromJson(rawBody, ApiResponse::class.java)?.message?.takeIf { it.isNotBlank() } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
