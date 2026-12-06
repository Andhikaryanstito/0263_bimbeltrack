package com.example.a0263_bimbeltrack.data.model

/**
 * Entitas 3: JadwalSesi
 * Menyimpan data pemesanan jadwal sesi privat 1-on-1 antara Siswa dan program milik Tentor.
 * Tentor pengampu diturunkan melalui programId -> program_bimbel.tentor_id (sesuai SRS v1.0).
 */
data class JadwalSesi(
    val id: Int = 0,
    val programId: Int,
    val siswaId: Int,
    val tanggal: String,
    val jamMulai: String,
    val jamSelesai: String,
    val metodeBelajar: String,           // "Tatap Muka" atau "Online"
    val statusSesi: String = "Menunggu"  // "Menunggu", "Terjadwal", "Ditolak", "Dibatalkan", "Selesai"
)
