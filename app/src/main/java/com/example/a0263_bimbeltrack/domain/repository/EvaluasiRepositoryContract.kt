package com.example.a0263_bimbeltrack.domain.repository

import com.example.a0263_bimbeltrack.data.model.CatatanEvaluasi

// Kontrak repository pencatatan, pembaruan, dan pencarian riwayat presensi evaluasi
interface EvaluasiRepositoryContract {
    suspend fun getEvaluasi(query: String? = null): Result<List<CatatanEvaluasi>>
    suspend fun createEvaluasi(
        jadwalSesiId: Int,
        statusKehadiran: String,
        nilaiLatihan: Int?,
        catatanEvaluasi: String?
    ): Result<CatatanEvaluasi>
    suspend fun updateEvaluasi(
        evaluasiId: Int,
        statusKehadiran: String,
        nilaiLatihan: Int?,
        catatanEvaluasi: String?
    ): Result<CatatanEvaluasi>
}
