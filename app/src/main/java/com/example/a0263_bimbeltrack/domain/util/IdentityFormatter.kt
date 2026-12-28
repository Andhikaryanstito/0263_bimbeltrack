package com.example.a0263_bimbeltrack.domain.util

import java.util.Locale

// Helper untuk membuat kode identitas dinamis (SIS-XXXX / TNT-XXXX) dari id dan role tanpa mengubah skema database
object IdentityFormatter {
    fun formatUserCode(id: Int, role: String): String {
        val safeId = if (id < 0) 0 else id
        val prefix = if (role.equals("tentor", ignoreCase = true)) "TNT" else "SIS"
        return String.format(Locale.US, "%s-%04d", prefix, safeId)
    }

    fun formatSiswaCode(userId: Int): String = formatUserCode(userId, "siswa")

    fun formatTentorCode(tentorId: Int): String = formatUserCode(tentorId, "tentor")
}
