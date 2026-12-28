package com.example.a0263_bimbeltrack.data.model

import com.google.gson.annotations.SerializedName

// Data profil singkat Siswa pada dokumen laporan perkembangan belajar PDF
data class LaporanSiswaInfo(
    val id: Int = 0,
    @SerializedName("nama_lengkap")
    val namaLengkap: String = "",
    val email: String = ""
)

// Ringkasan angka kehadiran dan rata-rata nilai latihan Siswa
data class RingkasanLaporanSiswa(
    @SerializedName("total_sesi_selesai")
    val totalSesiSelesai: Int = 0,
    @SerializedName("total_hadir")
    val totalHadir: Int = 0,
    @SerializedName("total_izin")
    val totalIzin: Int = 0,
    @SerializedName("total_alpa")
    val totalAlpa: Int = 0,
    @SerializedName("rata_rata_nilai")
    val rataRataNilai: Double? = null
)

// Satu baris rincian sesi pada laporan perkembangan belajar Siswa
data class ItemLaporanSiswa(
    @SerializedName("jadwal_sesi_id")
    val jadwalSesiId: Int = 0,
    val tanggal: String = "",
    @SerializedName("jam_mulai")
    val jamMulai: String = "",
    @SerializedName("jam_selesai")
    val jamSelesai: String = "",
    @SerializedName("metode_belajar")
    val metodeBelajar: String = "",
    @SerializedName("status_sesi")
    val statusSesi: String = "",
    @SerializedName("nama_program")
    val namaProgram: String = "",
    @SerializedName("kategori_mapel")
    val kategoriMapel: String = "",
    @SerializedName("tentor_id")
    val tentorId: Int = 0,
    @SerializedName("nama_tentor")
    val namaTentor: String = "",
    @SerializedName("gelar_akademik")
    val gelarAkademik: String? = null,
    @SerializedName("keahlian_mapel")
    val keahlianMapel: String? = null,
    @SerializedName("status_kehadiran")
    val statusKehadiran: String? = null,
    @SerializedName("nilai_latihan")
    val nilaiLatihan: Int? = null,
    @SerializedName("catatan_evaluasi")
    val catatanEvaluasi: String? = null,
    @SerializedName("tanggal_evaluasi")
    val tanggalEvaluasi: String? = null
)

// Respons utuh endpoint GET /api/laporan/siswa (SRS REQ-19)
data class LaporanSiswaData(
    val siswa: LaporanSiswaInfo = LaporanSiswaInfo(),
    val ringkasan: RingkasanLaporanSiswa = RingkasanLaporanSiswa(),
    val riwayat: List<ItemLaporanSiswa> = emptyList()
)

// Data profil singkat Tentor pada dokumen laporan rekapitulasi mengajar PDF
data class LaporanTentorInfo(
    val id: Int = 0,
    @SerializedName("user_id")
    val userId: Int = 0,
    @SerializedName("nama_lengkap")
    val namaLengkap: String = "",
    val email: String = "",
    @SerializedName("gelar_akademik")
    val gelarAkademik: String = "",
    @SerializedName("keahlian_mapel")
    val keahlianMapel: String = "",
    @SerializedName("kontak_telepon")
    val kontakTelepon: String = ""
)

// Ringkasan jumlah program, sesi terlaksana, dan Siswa unik milik Tentor
data class RingkasanLaporanTentor(
    @SerializedName("total_program")
    val totalProgram: Int = 0,
    @SerializedName("total_sesi_terlaksana")
    val totalSesiTerlaksana: Int = 0,
    @SerializedName("total_siswa_unik")
    val totalSiswaUnik: Int = 0
)

// Satu baris rincian sesi mengajar pada laporan rekapitulasi Tentor
data class ItemLaporanTentor(
    @SerializedName("jadwal_sesi_id")
    val jadwalSesiId: Int = 0,
    val tanggal: String = "",
    @SerializedName("jam_mulai")
    val jamMulai: String = "",
    @SerializedName("jam_selesai")
    val jamSelesai: String = "",
    @SerializedName("metode_belajar")
    val metodeBelajar: String = "",
    @SerializedName("status_sesi")
    val statusSesi: String = "",
    @SerializedName("nama_program")
    val namaProgram: String = "",
    @SerializedName("kategori_mapel")
    val kategoriMapel: String = "",
    @SerializedName("siswa_id")
    val siswaId: Int = 0,
    @SerializedName("nama_siswa")
    val namaSiswa: String = "",
    @SerializedName("email_siswa")
    val emailSiswa: String? = null,
    @SerializedName("status_kehadiran")
    val statusKehadiran: String? = null,
    @SerializedName("nilai_latihan")
    val nilaiLatihan: Int? = null,
    @SerializedName("catatan_evaluasi")
    val catatanEvaluasi: String? = null
)

// Respons utuh endpoint GET /api/laporan/tentor (SRS REQ-20)
data class LaporanTentorData(
    val tentor: LaporanTentorInfo = LaporanTentorInfo(),
    val ringkasan: RingkasanLaporanTentor = RingkasanLaporanTentor(),
    val riwayat: List<ItemLaporanTentor> = emptyList()
)
