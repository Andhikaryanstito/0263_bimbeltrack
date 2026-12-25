package com.example.a0263_bimbeltrack.data.repository

import com.example.a0263_bimbeltrack.data.model.ApiResponse
import com.example.a0263_bimbeltrack.data.model.ProgramBimbel
import com.example.a0263_bimbeltrack.data.model.ProgramRequest
import com.example.a0263_bimbeltrack.data.remote.ApiService
import com.example.a0263_bimbeltrack.domain.repository.ProgramRepositoryContract
import com.google.gson.Gson
import java.io.IOException

/**
 * Repository CRUDS Program Bimbel (Create, Read, Update, Delete, Search - SRS REQ-6 s.d. REQ-10).
 */
class ProgramRepository(
    private val apiService: ApiService
) : ProgramRepositoryContract {
    private val gson = Gson()

    override suspend fun getPrograms(query: String?, mine: Boolean?): Result<List<ProgramBimbel>> {
        return try {
            val response = apiService.getPrograms(
                query = query?.trim()?.takeIf { it.isNotEmpty() },
                mine = mine
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat daftar program.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memuat program."))
        }
    }

    override suspend fun getProgramById(id: Int): Result<ProgramBimbel> {
        return try {
            val response = apiService.getProgramById(id)
            if (response.isSuccessful) {
                val item = response.body()?.data
                if (item != null) Result.success(item)
                else Result.failure(Exception("Detail program tidak ditemukan."))
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat detail program.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memuat detail program."))
        }
    }

    override suspend fun createProgram(request: ProgramRequest): Result<ProgramBimbel> {
        return try {
            val response = apiService.createProgram(request)
            if (response.isSuccessful) {
                val created = response.body()?.data
                if (created != null) Result.success(created)
                else Result.failure(Exception("Respons penambahan program kosong."))
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menambahkan program.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat menambahkan program."))
        }
    }

    override suspend fun updateProgram(id: Int, request: ProgramRequest): Result<ProgramBimbel> {
        return try {
            val response = apiService.updateProgram(id, request)
            if (response.isSuccessful) {
                val updated = response.body()?.data
                if (updated != null) Result.success(updated)
                else Result.failure(Exception("Respons pembaruan program kosong."))
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui program.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memperbarui program."))
        }
    }

    override suspend fun deleteProgram(id: Int): Result<String> {
        return try {
            val response = apiService.deleteProgram(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Program berhasil dihapus.")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menghapus program.")))
            }
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan saat menghapus program."))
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
