package com.example.a0263_bimbeltrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Entitas 1: ProgramBimbel
 * Menyimpan data katalog layanan program bimbingan belajar milik Tentor beserta rincian profil pengampu.
 */
data class ProgramBimbel(
    val id: Int = 0,
    @SerializedName("tentor_id")
    val tentorId: Int = 0,
    @SerializedName("nama_program")
    val namaProgram: String = "",
    @SerializedName("kategori_mapel")
    val kategoriMapel: String = "",
    @SerializedName("jenjang_pendidikan")
    val jenjangPendidikan: String = "",
    val deskripsi: String? = null,
    @SerializedName("jumlah_sesi")
    val jumlahSesi: Int = 1,
    val biaya: Double = 0.0,
    @SerializedName("nama_tentor")
    val namaTentor: String? = null,
    @SerializedName("gelar_akademik")
    val gelarAkademik: String? = null,
    @SerializedName("keahlian_mapel")
    val keahlianMapel: String? = null,
    @SerializedName("jadwal_ketersediaan")
    val jadwalKetersediaan: String? = null,
    @SerializedName("kontak_telepon")
    val kontakTelepon: String? = null
)
