package com.example.a0263_bimbeltrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Entitas 4: CatatanEvaluasi
 * Menyimpan data presensi kehadiran dan hasil evaluasi belajar per sesi (relasi 1:1 dengan JadwalSesi).
 */
data class CatatanEvaluasi(
    val id: Int = 0,
    @SerializedName("jadwal_sesi_id")
    val jadwalSesiId: Int = 0,
    @SerializedName("status_kehadiran")
    val statusKehadiran: String = "Hadir",     // "Hadir", "Izin", "Alpa"
    @SerializedName("nilai_latihan")
    val nilaiLatihan: Int? = null,             // 0-100 jika Hadir, null jika Izin/Alpa
    @SerializedName("catatan_evaluasi")
    val catatanEvaluasi: String? = null,
    @SerializedName("tanggal_evaluasi")
    val tanggalEvaluasi: String = "",
    @SerializedName("tanggal_sesi")
    val tanggalSesi: String? = null,
    @SerializedName("jam_mulai")
    val jamMulai: String? = null,
    @SerializedName("jam_selesai")
    val jamSelesai: String? = null,
    @SerializedName("nama_program")
    val namaProgram: String? = null,
    @SerializedName("kategori_mapel")
    val kategoriMapel: String? = null,
    @SerializedName("tentor_id")
    val tentorId: Int = 0,
    @SerializedName("nama_tentor")
    val namaTentor: String? = null,
    @SerializedName("gelar_akademik")
    val gelarAkademik: String? = null,
    @SerializedName("siswa_id")
    val siswaId: Int = 0,
    @SerializedName("nama_siswa")
    val namaSiswa: String? = null,
    @SerializedName("email_siswa")
    val emailSiswa: String? = null
)
