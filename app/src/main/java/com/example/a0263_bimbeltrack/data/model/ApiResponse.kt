package com.example.a0263_bimbeltrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Pembungkus respons JSON standar dan DTO permintaan ke backend REST API 0263_API_bimbeltrack.
 */
data class ApiResponse<T>(
    val status: String,
    val message: String? = null,
    val data: T? = null
)

data class RegisterRequest(
    @SerializedName("nama_lengkap")
    val namaLengkap: String,
    val email: String,
    val password: String,
    val role: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class RefreshTokenData(
    val accessToken: String
)

data class ProfilTentorRequest(
    @SerializedName("gelar_akademik")
    val gelarAkademik: String,
    @SerializedName("keahlian_mapel")
    val keahlianMapel: String,
    @SerializedName("jadwal_ketersediaan")
    val jadwalKetersediaan: String,
    @SerializedName("kontak_telepon")
    val kontakTelepon: String
)

data class ProgramRequest(
    @SerializedName("nama_program")
    val namaProgram: String,
    @SerializedName("kategori_mapel")
    val kategoriMapel: String,
    @SerializedName("jenjang_pendidikan")
    val jenjangPendidikan: String,
    val deskripsi: String?,
    @SerializedName("jumlah_sesi")
    val jumlahSesi: Int,
    val biaya: Double
)

data class CreateJadwalRequest(
    @SerializedName("program_id")
    val programId: Int,
    val tanggal: String,
    @SerializedName("jam_mulai")
    val jamMulai: String,
    @SerializedName("jam_selesai")
    val jamSelesai: String,
    @SerializedName("metode_belajar")
    val metodeBelajar: String
)

data class RescheduleJadwalRequest(
    val tanggal: String,
    @SerializedName("jam_mulai")
    val jamMulai: String,
    @SerializedName("jam_selesai")
    val jamSelesai: String,
    @SerializedName("metode_belajar")
    val metodeBelajar: String
)

data class UpdateStatusJadwalRequest(
    @SerializedName("status_sesi")
    val statusSesi: String
)

// DTO permintaan untuk mencatat presensi dan evaluasi pertama kali oleh Tentor
data class CreateEvaluasiRequest(
    @SerializedName("jadwal_sesi_id")
    val jadwalSesiId: Int,
    @SerializedName("status_kehadiran")
    val statusKehadiran: String,
    @SerializedName("nilai_latihan")
    val nilaiLatihan: Int?,
    @SerializedName("catatan_evaluasi")
    val catatanEvaluasi: String?
)

// DTO permintaan untuk memperbarui data evaluasi pada sesi yang sudah Selesai
data class UpdateEvaluasiRequest(
    @SerializedName("status_kehadiran")
    val statusKehadiran: String,
    @SerializedName("nilai_latihan")
    val nilaiLatihan: Int?,
    @SerializedName("catatan_evaluasi")
    val catatanEvaluasi: String?
)
