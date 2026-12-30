package com.example.a0263_bimbeltrack.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data profil singkat Siswa pada dokumen laporan perkembangan belajar PDF
@Serializable
data class LaporanSiswaInfo(
    val id: Int = 0,
    @SerialName("nama_lengkap")
    val namaLengkap: String = "",
    val email: String = ""
)

// Ringkasan angka kehadiran dan rata-rata nilai latihan Siswa
@Serializable
data class RingkasanLaporanSiswa(
    @SerialName("total_sesi_selesai")
    val totalSesiSelesai: Int = 0,
    @SerialName("total_hadir")
    val totalHadir: Int = 0,
    @SerialName("total_izin")
    val totalIzin: Int = 0,
    @SerialName("total_alpa")
    val totalAlpa: Int = 0,
    @SerialName("rata_rata_nilai")
    val rataRataNilai: Double? = null
)

// Satu baris rincian sesi pada laporan perkembangan belajar Siswa
@Serializable
data class ItemLaporanSiswa(
    @SerialName("jadwal_sesi_id")
    val jadwalSesiId: Int = 0,
    val tanggal: String = "",
    @SerialName("jam_mulai")
    val jamMulai: String = "",
    @SerialName("jam_selesai")
    val jamSelesai: String = "",
    @SerialName("metode_belajar")
    val metodeBelajar: String = "",
    @SerialName("status_sesi")
    val statusSesi: String = "",
    @SerialName("nama_program")
    val namaProgram: String = "",
    @SerialName("kategori_mapel")
    val kategoriMapel: String = "",
    @SerialName("tentor_id")
    val tentorId: Int = 0,
    @SerialName("nama_tentor")
    val namaTentor: String = "",
    @SerialName("gelar_akademik")
    val gelarAkademik: String? = null,
    @SerialName("keahlian_mapel")
    val keahlianMapel: String? = null,
    @SerialName("status_kehadiran")
    val statusKehadiran: String? = null,
    @SerialName("nilai_latihan")
    val nilaiLatihan: Int? = null,
    @SerialName("catatan_evaluasi")
    val catatanEvaluasi: String? = null,
    @SerialName("tanggal_evaluasi")
    val tanggalEvaluasi: String? = null
)

// Respons utuh endpoint GET /api/laporan/siswa (SRS REQ-21)
@Serializable
data class LaporanSiswaData(
    val siswa: LaporanSiswaInfo = LaporanSiswaInfo(),
    val ringkasan: RingkasanLaporanSiswa = RingkasanLaporanSiswa(),
    val riwayat: List<ItemLaporanSiswa> = emptyList()
)

// Data profil singkat Tentor pada dokumen laporan rekapitulasi mengajar PDF
@Serializable
data class LaporanTentorInfo(
    val id: Int = 0,
    @SerialName("user_id")
    val userId: Int = 0,
    @SerialName("nama_lengkap")
    val namaLengkap: String = "",
    val email: String = "",
    @SerialName("gelar_akademik")
    val gelarAkademik: String = "",
    @SerialName("keahlian_mapel")
    val keahlianMapel: String = "",
    @SerialName("kontak_telepon")
    val kontakTelepon: String = ""
)

// Ringkasan jumlah program, sesi terlaksana, dan Siswa unik milik Tentor
@Serializable
data class RingkasanLaporanTentor(
    @SerialName("total_program")
    val totalProgram: Int = 0,
    @SerialName("total_sesi_terlaksana")
    val totalSesiTerlaksana: Int = 0,
    @SerialName("total_siswa_unik")
    val totalSiswaUnik: Int = 0
)

// Satu baris rincian sesi mengajar pada laporan rekapitulasi Tentor
@Serializable
data class ItemLaporanTentor(
    @SerialName("jadwal_sesi_id")
    val jadwalSesiId: Int = 0,
    val tanggal: String = "",
    @SerialName("jam_mulai")
    val jamMulai: String = "",
    @SerialName("jam_selesai")
    val jamSelesai: String = "",
    @SerialName("metode_belajar")
    val metodeBelajar: String = "",
    @SerialName("status_sesi")
    val statusSesi: String = "",
    @SerialName("nama_program")
    val namaProgram: String = "",
    @SerialName("kategori_mapel")
    val kategoriMapel: String = "",
    @SerialName("siswa_id")
    val siswaId: Int = 0,
    @SerialName("nama_siswa")
    val namaSiswa: String = "",
    @SerialName("email_siswa")
    val emailSiswa: String? = null,
    @SerialName("status_kehadiran")
    val statusKehadiran: String? = null,
    @SerialName("nilai_latihan")
    val nilaiLatihan: Int? = null,
    @SerialName("catatan_evaluasi")
    val catatanEvaluasi: String? = null
)

// Respons utuh endpoint GET /api/laporan/tentor (SRS REQ-22)
@Serializable
data class LaporanTentorData(
    val tentor: LaporanTentorInfo = LaporanTentorInfo(),
    val ringkasan: RingkasanLaporanTentor = RingkasanLaporanTentor(),
    val riwayat: List<ItemLaporanTentor> = emptyList()
)
