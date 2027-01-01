package com.example.a0263_bimbeltrack.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Entitas 3: JadwalSesi
 * Menyimpan data pemesanan jadwal sesi privat 1-on-1 antara Siswa dan program milik Tentor.
 */
@Serializable
data class JadwalSesi(
    val id: Int = 0,
    @SerialName("program_id")
    val programId: Int = 0,
    @SerialName("siswa_id")
    val siswaId: Int = 0,
    @SerialName("tentor_id")
    val tentorId: Int = 0,
    val tanggal: String = "",
    @SerialName("jam_mulai")
    val jamMulai: String = "",
    @SerialName("jam_selesai")
    val jamSelesai: String = "",
    @SerialName("metode_belajar")
    val metodeBelajar: String = "Online",      // "Tatap Muka" atau "Online"
    @SerialName("status_sesi")
    val statusSesi: String = "Menunggu",       // "Menunggu", "Terjadwal", "Ditolak", "Dibatalkan", "Selesai"
    @SerialName("nama_program")
    val namaProgram: String? = null,
    @SerialName("kategori_mapel")
    val kategoriMapel: String? = null,
    @SerialName("jenjang_pendidikan")
    val jenjangPendidikan: String? = null,
    @SerialName("nama_tentor")
    val namaTentor: String? = null,
    @SerialName("gelar_akademik")
    val gelarAkademik: String? = null,
    @SerialName("keahlian_mapel")
    val keahlianMapel: String? = null,
    @SerialName("jadwal_ketersediaan")
    val jadwalKetersediaan: String? = null,
    @SerialName("nama_siswa")
    val namaSiswa: String? = null,
    @SerialName("email_siswa")
    val emailSiswa: String? = null,
    @SerialName("is_expired")
    val isExpired: Boolean = false,
    @SerialName("has_started")
    val hasStarted: Boolean = false,
    @SerialName("has_ended")
    val hasEnded: Boolean = false
)

// Slot jam yang sudah terisi milik Tentor pada tanggal tertentu (tanpa identitas Siswa lain demi privasi)
@Serializable
data class SlotTerisi(
    @SerialName("jam_mulai")
    val jamMulai: String = "",
    @SerialName("jam_selesai")
    val jamSelesai: String = "",
    @SerialName("status_sesi")
    val statusSesi: String = "Terjadwal"
)
