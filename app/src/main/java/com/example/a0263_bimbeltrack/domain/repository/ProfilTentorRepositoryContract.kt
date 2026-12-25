package com.example.a0263_bimbeltrack.domain.repository

import com.example.a0263_bimbeltrack.data.model.ProfilTentor

// Kontrak repository pengelolaan profil dan ketersediaan mengajar Tentor
interface ProfilTentorRepositoryContract {
    suspend fun getProfil(): Result<ProfilTentor?>
    suspend fun upsertProfil(
        gelarAkademik: String,
        keahlianMapel: String,
        jadwalKetersediaan: String,
        kontakTelepon: String
    ): Result<ProfilTentor>
}
