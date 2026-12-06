package com.example.a0263_bimbeltrack.data.model

/**
 * Entitas 1: ProgramBimbel
 * Menyimpan data katalog layanan program bimbingan belajar milik Tentor (sesuai SRS v1.0).
 */
data class ProgramBimbel(
    val id: Int = 0,
    val tentorId: Int,
    val namaProgram: String,
    val kategoriMapel: String,
    val jenjangPendidikan: String,
    val deskripsi: String? = null,
    val jumlahSesi: Int,
    val biaya: Double
)
