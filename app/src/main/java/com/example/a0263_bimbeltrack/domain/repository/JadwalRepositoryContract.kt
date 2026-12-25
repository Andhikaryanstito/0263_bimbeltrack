package com.example.a0263_bimbeltrack.domain.repository

import com.example.a0263_bimbeltrack.data.model.JadwalSesi

// Kontrak repository pemesanan, perubahan (reschedule), pembatalan, dan konfirmasi jadwal sesi
interface JadwalRepositoryContract {
    suspend fun getJadwal(query: String? = null): Result<List<JadwalSesi>>
    suspend fun createJadwal(
        programId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String
    ): Result<JadwalSesi>
    suspend fun rescheduleJadwal(
        jadwalId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String
    ): Result<JadwalSesi>
    suspend fun updateStatusJadwal(jadwalId: Int, statusSesi: String): Result<JadwalSesi>
    suspend fun batalJadwal(jadwalId: Int): Result<JadwalSesi>
}
