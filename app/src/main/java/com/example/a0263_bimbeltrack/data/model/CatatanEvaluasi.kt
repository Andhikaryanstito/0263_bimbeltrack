package com.example.a0263_bimbeltrack.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Entitas 4: CatatanEvaluasi
 * Menyimpan data presensi kehadiran dan hasil evaluasi belajar per sesi (relasi 1:1 dengan JadwalSesi).
 */
@Serializable
data class CatatanEvaluasi(
    val id: Int = 0,
    @SerialName("jadwal_sesi_id")
    val jadwalSesiId: Int = 0,
    @SerialName("status_kehadiran")
    val statusKehadiran: String = "Hadir",     // "Hadir", "Izin", "Alpa"
    @SerialName("nilai_latihan")
    val nilaiLatihan: Int? = null,             // 0-100 jika Hadir, null jika Izin/Alpa
    @SerialName("catatan_evaluasi")
    val catatanEvaluasi: String? = null,
    @SerialName("tanggal_evaluasi")
    val tanggalEvaluasi: String = "",
    @SerialName("tanggal_sesi")
    val tanggalSesi: String? = null,
    @SerialName("jam_mulai")
    val jamMulai: String? = null,
    @SerialName("jam_selesai")
    val jamSelesai: String? = null,
    @SerialName("nama_program")
    val namaProgram: String? = null,
    @SerialName("kategori_mapel")
    val kategoriMapel: String? = null,
    @SerialName("tentor_id")
    val tentorId: Int = 0,
    @SerialName("nama_tentor")
    val namaTentor: String? = null,
    @SerialName("gelar_akademik")
    val gelarAkademik: String? = null,
    @SerialName("siswa_id")
    val siswaId: Int = 0,
    @SerialName("nama_siswa")
    val namaSiswa: String? = null,
    @SerialName("email_siswa")
    val emailSiswa: String? = null
)
