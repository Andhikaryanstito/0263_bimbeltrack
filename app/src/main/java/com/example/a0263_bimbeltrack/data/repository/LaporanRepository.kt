package com.example.a0263_bimbeltrack.data.repository

import android.net.Uri
import com.example.a0263_bimbeltrack.data.local.PdfReportGenerator
import com.example.a0263_bimbeltrack.data.local.SavedPdfFile
import com.example.a0263_bimbeltrack.data.model.ApiResponse
import com.example.a0263_bimbeltrack.data.model.LaporanSiswaData
import com.example.a0263_bimbeltrack.data.model.LaporanTentorData
import com.example.a0263_bimbeltrack.data.remote.ApiService
import com.example.a0263_bimbeltrack.domain.repository.LaporanRepositoryContract
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

// Repository penghubung REST API laporan dan penyimpanan PDF lokal di perangkat (SRS REQ-19 s.d. REQ-21)
class LaporanRepository(
    private val apiService: ApiService,
    private val pdfGenerator: PdfReportGenerator
) : LaporanRepositoryContract {
    private val gson = Gson()

    // Mengambil data ringkasan dan riwayat laporan belajar Siswa dari server
    override suspend fun fetchLaporanSiswa(): Result<LaporanSiswaData> {
        return try {
            val response = apiService.getLaporanSiswa()
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Result.success(data)
                else Result.failure(Exception("Data laporan Siswa dari server kosong."))
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat data laporan Siswa.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memuat laporan Siswa."))
        }
    }

    // Mengambil data rekapitulasi kegiatan mengajar Tentor dari server
    override suspend fun fetchLaporanTentor(): Result<LaporanTentorData> {
        return try {
            val response = apiService.getLaporanTentor()
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) Result.success(data)
                else Result.failure(Exception("Data laporan Tentor dari server kosong."))
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat data laporan Tentor.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memuat laporan Tentor."))
        }
    }

    // Mengambil data terbaru Siswa lalu menyusunnya menjadi berkas PDF lokal
    override suspend fun downloadPdfSiswa(): Result<Pair<LaporanSiswaData, SavedPdfFile>> {
        val dataResult = fetchLaporanSiswa()
        val data = dataResult.getOrElse { return Result.failure(it) }
        return try {
            val savedFile = withContext(Dispatchers.IO) {
                pdfGenerator.generateLaporanSiswa(data)
            }
            Result.success(data to savedFile)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan berkas PDF: ${e.message}"))
        }
    }

    // Mengambil data terbaru Tentor lalu menyusunnya menjadi berkas PDF lokal
    override suspend fun downloadPdfTentor(): Result<Pair<LaporanTentorData, SavedPdfFile>> {
        val dataResult = fetchLaporanTentor()
        val data = dataResult.getOrElse { return Result.failure(it) }
        return try {
            val savedFile = withContext(Dispatchers.IO) {
                pdfGenerator.generateLaporanTentor(data)
            }
            Result.success(data to savedFile)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan berkas PDF: ${e.message}"))
        }
    }

    // Membuka berkas PDF yang telah disimpan menggunakan aplikasi pembaca PDF
    override fun openPdf(uri: Uri): Result<Unit> = pdfGenerator.openPdf(uri)

    private fun parseError(rawBody: String?, fallback: String): String {
        if (rawBody.isNullOrBlank()) return fallback
        return try {
            gson.fromJson(rawBody, ApiResponse::class.java)?.message?.takeIf { it.isNotBlank() } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
