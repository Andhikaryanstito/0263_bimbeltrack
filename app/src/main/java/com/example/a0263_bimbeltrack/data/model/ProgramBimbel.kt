package com.example.a0263_bimbeltrack.data.model

import com.example.a0263_bimbeltrack.data.remote.FlexibleDoubleSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Entitas 1: ProgramBimbel
 * Menyimpan data katalog layanan program bimbingan belajar milik Tentor beserta rincian profil pengampu.
 */
@Serializable
data class ProgramBimbel(
    val id: Int = 0,
    @SerialName("tentor_id")
    val tentorId: Int = 0,
    @SerialName("nama_program")
    val namaProgram: String = "",
    @SerialName("kategori_mapel")
    val kategoriMapel: String = "",
    @SerialName("jenjang_pendidikan")
    val jenjangPendidikan: String = "",
    val deskripsi: String? = null,
    @SerialName("jumlah_sesi")
    val jumlahSesi: Int = 1,
    @Serializable(with = FlexibleDoubleSerializer::class)
    val biaya: Double = 0.0,
    @SerialName("nama_tentor")
    val namaTentor: String? = null,
    @SerialName("gelar_akademik")
    val gelarAkademik: String? = null,
    @SerialName("keahlian_mapel")
    val keahlianMapel: String? = null,
    @SerialName("jadwal_ketersediaan")
    val jadwalKetersediaan: String? = null,
    @SerialName("kontak_telepon")
    val kontakTelepon: String? = null
)
