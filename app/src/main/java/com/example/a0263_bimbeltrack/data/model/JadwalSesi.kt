package com.example.a0263_bimbeltrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Entitas 3: JadwalSesi
 * Menyimpan data pemesanan jadwal sesi privat 1-on-1 antara Siswa dan program milik Tentor.
 */
data class JadwalSesi(
    val id: Int = 0,
    @SerializedName("program_id")
    val programId: Int = 0,
    @SerializedName("siswa_id")
    val siswaId: Int = 0,
    @SerializedName("tentor_id")
    val tentorId: Int = 0,
    val tanggal: String = "",
    @SerializedName("jam_mulai")
    val jamMulai: String = "",
    @SerializedName("jam_selesai")
    val jamSelesai: String = "",
    @SerializedName("metode_belajar")
    val metodeBelajar: String = "Online",      // "Tatap Muka" atau "Online"
    @SerializedName("status_sesi")
    val statusSesi: String = "Menunggu",       // "Menunggu", "Terjadwal", "Ditolak", "Dibatalkan", "Selesai"
    @SerializedName("nama_program")
    val namaProgram: String? = null,
    @SerializedName("kategori_mapel")
    val kategoriMapel: String? = null,
    @SerializedName("jenjang_pendidikan")
    val jenjangPendidikan: String? = null,
    @SerializedName("nama_tentor")
    val namaTentor: String? = null,
    @SerializedName("gelar_akademik")
    val gelarAkademik: String? = null,
    @SerializedName("keahlian_mapel")
    val keahlianMapel: String? = null,
    @SerializedName("nama_siswa")
    val namaSiswa: String? = null,
    @SerializedName("email_siswa")
    val emailSiswa: String? = null,
    @SerializedName("is_expired")
    val isExpired: Boolean = false,
    @SerializedName("has_ended")
    val hasEnded: Boolean = false
)
