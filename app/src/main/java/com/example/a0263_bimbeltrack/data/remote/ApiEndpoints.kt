package com.example.a0263_bimbeltrack.data.remote

/**
 * Daftar alamat endpoint REST API BimbelTrack (terhubung ke 0263_API_bimbeltrack).
 * Diselaraskan dengan seluruh Activity Diagram dan kebutuhan fungsional pada SRS v1.0.
 */
object ApiEndpoints {
    // 10.0.2.2 mengarah ke localhost laptop saat pengujian di Android Emulator
    const val BASE_URL = "http://10.0.2.2:3000/api/"

    // Autentikasi JWT
    const val REGISTER = "auth/register"
    const val LOGIN = "auth/login"
    const val REFRESH_TOKEN = "auth/refresh"
    const val LOGOUT = "auth/logout"

    // Profil Tentor & Katalog Program (CRUDS)
    const val PROFIL_TENTOR = "tentor/profil"
    const val PROGRAMS = "programs"
    const val PROGRAMS_ME = "programs/me"

    // Jadwal Sesi (Pemesanan, Reschedule, Pembatalan, Konfirmasi, Slot Terisi)
    const val JADWAL_SESI = "jadwal"
    const val JADWAL_SLOT_TERISI = "jadwal/slot-terisi"
    const val JADWAL_BATAL = "jadwal/{id}/batal"
    const val JADWAL_STATUS = "jadwal/{id}/status"

    // Presensi & Evaluasi Hasil Belajar
    const val CATATAN_EVALUASI = "evaluasi"

    // Data Laporan PDF (Local File Storage)
    const val LAPORAN_SISWA = "laporan/siswa"
    const val LAPORAN_TENTOR = "laporan/tentor"
}
