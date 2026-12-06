package com.example.a0263_bimbeltrack.data.model

/**
 * Entitas 4: CatatanEvaluasi
 * Menyimpan data presensi kehadiran dan hasil evaluasi belajar per sesi (relasi 1:1 dengan JadwalSesi).
 * nilaiLatihan wajib 0-100 jika Hadir, dan null jika Izin atau Alpa (sesuai SRS v1.0).
 */
data class CatatanEvaluasi(
    val id: Int = 0,
    val jadwalSesiId: Int,
    val statusKehadiran: String,         // "Hadir", "Izin", "Alpa"
    val nilaiLatihan: Int? = null,       // 0-100 jika Hadir, null jika Izin/Alpa
    val catatanEvaluasi: String? = null,
    val tanggalEvaluasi: String = ""
)
