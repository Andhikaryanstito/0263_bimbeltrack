package com.example.a0263_bimbeltrack.data.repository

import com.example.a0263_bimbeltrack.data.model.ApiResponse
import com.example.a0263_bimbeltrack.data.model.CreateJadwalRequest
import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import com.example.a0263_bimbeltrack.data.model.RescheduleJadwalRequest
import com.example.a0263_bimbeltrack.data.model.SlotTerisi
import com.example.a0263_bimbeltrack.data.model.UpdateStatusJadwalRequest
import com.example.a0263_bimbeltrack.data.remote.ApiService
import com.example.a0263_bimbeltrack.data.remote.parseApiErrorMessage
import com.example.a0263_bimbeltrack.domain.repository.JadwalRepositoryContract
import java.io.IOException

/**
 * Repository pengelolaan jadwal sesi privat 1-on-1 (pemesanan, daftar, pencarian,
 * reschedule, konfirmasi Tentor, dan pembatalan - SRS REQ-11 s.d. REQ-14 & REQ-22).
 */
class JadwalRepository(
    private val apiService: ApiService
) : JadwalRepositoryContract {

    override suspend fun getJadwal(query: String?): Result<List<JadwalSesi>> {
        return try {
            val response = apiService.getJadwal(query?.trim()?.takeIf { it.isNotEmpty() })
            if (response.isSuccessful) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat daftar jadwal sesi.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memuat daftar jadwal."))
        }
    }

    // Mengambil slot jam aktif milik Tentor pada tanggal terpilih tanpa identitas Siswa lain
    override suspend fun getSlotTerisi(
        tentorId: Int,
        tanggal: String,
        excludeId: Int?
    ): Result<List<SlotTerisi>> {
        return try {
            val response = apiService.getSlotTerisi(tentorId, tanggal.trim(), excludeId)
            if (response.isSuccessful) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat slot jam Tentor.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memuat slot jadwal."))
        }
    }

    override suspend fun createJadwal(
        programId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String
    ): Result<JadwalSesi> {
        return try {
            val response = apiService.createJadwal(
                CreateJadwalRequest(
                    programId = programId,
                    tanggal = tanggal.trim(),
                    jamMulai = jamMulai.trim(),
                    jamSelesai = jamSelesai.trim(),
                    metodeBelajar = metodeBelajar
                )
            )
            if (response.isSuccessful) {
                val created = response.body()?.data
                if (created != null) Result.success(created)
                else Result.failure(Exception("Respons pemesanan jadwal dari server kosong."))
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memesan jadwal sesi.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memesan jadwal."))
        }
    }

    override suspend fun rescheduleJadwal(
        jadwalId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String
    ): Result<JadwalSesi> {
        return try {
            val response = apiService.rescheduleJadwal(
                id = jadwalId,
                request = RescheduleJadwalRequest(
                    tanggal = tanggal.trim(),
                    jamMulai = jamMulai.trim(),
                    jamSelesai = jamSelesai.trim(),
                    metodeBelajar = metodeBelajar
                )
            )
            if (response.isSuccessful) {
                val updated = response.body()?.data
                if (updated != null) Result.success(updated)
                else Result.failure(Exception("Respons perubahan jadwal dari server kosong."))
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal mengubah jadwal sesi.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat mengubah jadwal."))
        }
    }

    override suspend fun updateStatusJadwal(jadwalId: Int, statusSesi: String): Result<JadwalSesi> {
        return try {
            val response = apiService.updateStatusJadwal(
                id = jadwalId,
                request = UpdateStatusJadwalRequest(statusSesi = statusSesi)
            )
            if (response.isSuccessful) {
                val updated = response.body()?.data
                if (updated != null) Result.success(updated)
                else Result.failure(Exception("Respons konfirmasi jadwal dari server kosong."))
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui status jadwal.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memproses jadwal."))
        }
    }

    override suspend fun batalJadwal(jadwalId: Int): Result<JadwalSesi> {
        return try {
            val response = apiService.batalJadwal(jadwalId)
            if (response.isSuccessful) {
                val updated = response.body()?.data
                if (updated != null) Result.success(updated)
                else Result.failure(Exception("Respons pembatalan jadwal dari server kosong."))
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal membatalkan jadwal sesi.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat membatalkan jadwal."))
        }
    }

    private fun parseError(rawBody: String?, fallback: String): String =
        parseApiErrorMessage(rawBody, fallback)
}
