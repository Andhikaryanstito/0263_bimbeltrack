package com.example.a0263_bimbeltrack.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Pembungkus respons JSON standar dan DTO permintaan ke backend REST API 0263_API_bimbeltrack
 * menggunakan Kotlinx Serialization (@Serializable).
 */
@Serializable
data class ApiResponse<T>(
    val status: String = "",
    val message: String? = null,
    val data: T? = null
)

@Serializable
data class ErrorResponse(
    val status: String = "",
    val message: String? = null
)

@Serializable
data class RegisterRequest(
    @SerialName("nama_lengkap")
    val namaLengkap: String,
    val email: String,
    val password: String,
    val role: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String
)

@Serializable
data class RefreshTokenData(
    val accessToken: String
)

@Serializable
data class ProfilTentorRequest(
    @SerialName("gelar_akademik")
    val gelarAkademik: String,
    @SerialName("keahlian_mapel")
    val keahlianMapel: String,
    @SerialName("jadwal_ketersediaan")
    val jadwalKetersediaan: String,
    @SerialName("kontak_telepon")
    val kontakTelepon: String
)

@Serializable
data class ProgramRequest(
    @SerialName("nama_program")
    val namaProgram: String,
    @SerialName("kategori_mapel")
    val kategoriMapel: String,
    @SerialName("jenjang_pendidikan")
    val jenjangPendidikan: String,
    val deskripsi: String?,
    @SerialName("jumlah_sesi")
    val jumlahSesi: Int,
    val biaya: Double
)

@Serializable
data class CreateJadwalRequest(
    @SerialName("program_id")
    val programId: Int,
    val tanggal: String,
    @SerialName("jam_mulai")
    val jamMulai: String,
    @SerialName("jam_selesai")
    val jamSelesai: String,
    @SerialName("metode_belajar")
    val metodeBelajar: String
)

@Serializable
data class RescheduleJadwalRequest(
    val tanggal: String,
    @SerialName("jam_mulai")
    val jamMulai: String,
    @SerialName("jam_selesai")
    val jamSelesai: String,
    @SerialName("metode_belajar")
    val metodeBelajar: String
)

@Serializable
data class UpdateStatusJadwalRequest(
    @SerialName("status_sesi")
    val statusSesi: String
)

// DTO permintaan untuk mencatat presensi dan evaluasi pertama kali oleh Tentor
@Serializable
data class CreateEvaluasiRequest(
    @SerialName("jadwal_sesi_id")
    val jadwalSesiId: Int,
    @SerialName("status_kehadiran")
    val statusKehadiran: String,
    @SerialName("nilai_latihan")
    val nilaiLatihan: Int?,
    @SerialName("catatan_evaluasi")
    val catatanEvaluasi: String?
)

// DTO permintaan untuk memperbarui data evaluasi pada sesi yang sudah Selesai
@Serializable
data class UpdateEvaluasiRequest(
    @SerialName("status_kehadiran")
    val statusKehadiran: String,
    @SerialName("nilai_latihan")
    val nilaiLatihan: Int?,
    @SerialName("catatan_evaluasi")
    val catatanEvaluasi: String?
)
