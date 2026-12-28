package com.example.a0263_bimbeltrack.data.model

import com.google.gson.annotations.SerializedName

/**
 * Entitas 2: ProfilTentor
 * Menyimpan informasi keahlian akademik dan panduan jadwal ketersediaan mengajar Tentor.
 */
data class ProfilTentor(
    val id: Int = 0,
    @SerializedName("user_id")
    val userId: Int = 0,
    @SerializedName("nama_lengkap")
    val namaLengkap: String = "",
    val email: String? = null,
    @SerializedName("gelar_akademik")
    val gelarAkademik: String = "",
    @SerializedName("keahlian_mapel")
    val keahlianMapel: String = "",
    @SerializedName("jadwal_ketersediaan")
    val jadwalKetersediaan: String = "",
    @SerializedName("kontak_telepon")
    val kontakTelepon: String = ""
)
