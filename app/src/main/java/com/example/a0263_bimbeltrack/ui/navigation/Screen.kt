package com.example.a0263_bimbeltrack.ui.navigation

/**
 * Definisi rute navigasi aplikasi BimbelTrack berbasis Navigation Compose.
 * Diselaraskan dengan seluruh halaman Autentikasi, Siswa, dan Tentor pada SRS v1.0 Bab 4.1.
 */
sealed class Screen(val route: String) {
    // Autentikasi
    object Login : Screen("login")
    object Register : Screen("register")

    // Role Siswa
    object HomeSiswa : Screen("siswa_home")
    object KatalogProgram : Screen("siswa_katalog")
    object DetailProgram : Screen("siswa_program/{programId}") {
        fun createRoute(programId: Int) = "siswa_program/$programId"
    }
    object BookingSesi : Screen("siswa_booking/{programId}") {
        fun createRoute(programId: Int) = "siswa_booking/$programId"
    }
    object DaftarJadwalSiswa : Screen("siswa_jadwal")
    object RescheduleJadwal : Screen("siswa_reschedule/{jadwalId}") {
        fun createRoute(jadwalId: Int) = "siswa_reschedule/$jadwalId"
    }
    object RaporSiswa : Screen("siswa_rapor")
    object LaporanPdfSiswa : Screen("siswa_laporan_pdf")

    // Role Tentor
    object HomeTentor : Screen("tentor_home")
    object ProfilTentor : Screen("tentor_profil")
    object KelolaProgram : Screen("tentor_program")
    object FormProgram : Screen("tentor_program_form?programId={programId}") {
        fun createRoute(programId: Int? = null) =
            if (programId != null) "tentor_program_form?programId=$programId" else "tentor_program_form"
    }
    object JadwalMasukTentor : Screen("tentor_jadwal")
    object InputPresensiNilai : Screen("tentor_presensi/{jadwalId}?evaluasiId={evaluasiId}") {
        fun createRoute(jadwalId: Int, evaluasiId: Int? = null) =
            if (evaluasiId != null) {
                "tentor_presensi/$jadwalId?evaluasiId=$evaluasiId"
            } else {
                "tentor_presensi/$jadwalId"
            }
    }
    object RekapTentor : Screen("tentor_rekap")
    object LaporanPdfTentor : Screen("tentor_laporan_pdf")
}
