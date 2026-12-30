package com.example.a0263_bimbeltrack.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Entitas 2: ProfilTentor
 * Menyimpan informasi keahlian akademik dan panduan jadwal ketersediaan mengajar Tentor.
 */
@Serializable
data class ProfilTentor(
    val id: Int = 0,
    @SerialName("user_id")
    val userId: Int = 0,
    @SerialName("nama_lengkap")
    val namaLengkap: String = "",
    val email: String? = null,
    @SerialName("gelar_akademik")
    val gelarAkademik: String = "",
    @SerialName("keahlian_mapel")
    val keahlianMapel: String = "",
    @SerialName("jadwal_ketersediaan")
    val jadwalKetersediaan: String = "",
    @SerialName("kontak_telepon")
    val kontakTelepon: String = ""
)
