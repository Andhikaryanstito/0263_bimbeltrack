package com.example.a0263_bimbeltrack.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a0263_bimbeltrack.ui.components.MainNavTab
import com.example.a0263_bimbeltrack.ui.screens.auth.LoginScreen
import com.example.a0263_bimbeltrack.ui.screens.auth.RegisterScreen
import com.example.a0263_bimbeltrack.ui.screens.home.RoleHomeScreen
import com.example.a0263_bimbeltrack.ui.screens.siswa.DaftarJadwalSiswaScreen
import com.example.a0263_bimbeltrack.ui.screens.siswa.DetailProgramScreen
import com.example.a0263_bimbeltrack.ui.screens.siswa.KatalogProgramScreen
import com.example.a0263_bimbeltrack.ui.screens.siswa.LaporanPdfSiswaScreen
import com.example.a0263_bimbeltrack.ui.screens.siswa.PesanJadwalScreen
import com.example.a0263_bimbeltrack.ui.screens.siswa.RescheduleJadwalScreen
import com.example.a0263_bimbeltrack.ui.screens.siswa.RiwayatEvaluasiSiswaScreen
import com.example.a0263_bimbeltrack.ui.screens.tentor.DaftarJadwalTentorScreen
import com.example.a0263_bimbeltrack.ui.screens.tentor.FormEvaluasiScreen
import com.example.a0263_bimbeltrack.ui.screens.tentor.FormProgramScreen
import com.example.a0263_bimbeltrack.ui.screens.tentor.KelolaProgramScreen
import com.example.a0263_bimbeltrack.ui.screens.tentor.LaporanPdfTentorScreen
import com.example.a0263_bimbeltrack.ui.screens.tentor.ProfilTentorScreen
import com.example.a0263_bimbeltrack.ui.screens.tentor.RiwayatEvaluasiTentorScreen
import com.example.a0263_bimbeltrack.ui.theme.RoleColorTheme
import com.example.a0263_bimbeltrack.ui.viewmodel.AuthViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.EvaluasiViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.JadwalViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.LaporanViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.ProfilTentorViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.ProgramViewModel

/**
 * Graph navigasi utama Navigation Compose dengan pemisahan otomatis beranda Siswa dan Tentor.
 */
@Composable
fun BimbelTrackNavHost(
    authViewModel: AuthViewModel,
    profilTentorViewModel: ProfilTentorViewModel,
    programViewModel: ProgramViewModel,
    jadwalViewModel: JadwalViewModel,
    evaluasiViewModel: EvaluasiViewModel,
    laporanViewModel: LaporanViewModel
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()
    val profilState by profilTentorViewModel.uiState.collectAsState()
    val programState by programViewModel.uiState.collectAsState()
    val jadwalState by jadwalViewModel.uiState.collectAsState()
    val evaluasiState by evaluasiViewModel.uiState.collectAsState()
    val laporanState by laporanViewModel.uiState.collectAsState()

    // Jumlah badge merah pada tab Jadwal (Tentor: pengajuan Menunggu aktif; Siswa: sesi aktif)
    val tentorPendingBadge = remember(jadwalState.jadwalList) {
        jadwalState.jadwalList.count { it.statusSesi == "Menunggu" && !it.isExpired }
    }
    val siswaActiveBadge = remember(jadwalState.jadwalList) {
        jadwalState.jadwalList.count {
            (it.statusSesi == "Menunggu" && !it.isExpired) ||
                (it.statusSesi == "Terjadwal" && !it.hasEnded)
        }
    }

    // Membersihkan seluruh state ViewModel di memori saat pengguna keluar (Logout) agar pindah akun 100% bersih
    fun resetAllFeatureStates() {
        profilTentorViewModel.resetState()
        programViewModel.resetState()
        jadwalViewModel.resetState()
        evaluasiViewModel.resetState()
        laporanViewModel.resetState()
    }

    // Helper navigasi Bottom Navigation agar tidak menumpuk duplikat layar di back stack
    fun navigateMainTab(isTentor: Boolean, currentTab: MainNavTab, targetTab: MainNavTab) {
        if (targetTab == currentTab) return
        val homeRoute = if (isTentor) Screen.HomeTentor.route else Screen.HomeSiswa.route
        val targetRoute = when (targetTab) {
            MainNavTab.BERANDA -> homeRoute
            MainNavTab.PROGRAM -> {
                programViewModel.clearStatus()
                if (isTentor) Screen.KelolaProgram.route else Screen.KatalogProgram.route
            }
            MainNavTab.JADWAL -> {
                jadwalViewModel.clearStatus()
                if (isTentor) Screen.JadwalMasukTentor.route else Screen.DaftarJadwalSiswa.route
            }
            MainNavTab.EVALUASI -> {
                evaluasiViewModel.clearStatus()
                if (isTentor) Screen.RekapTentor.route else Screen.RaporSiswa.route
            }
        }
        if (targetTab == MainNavTab.BERANDA) {
            navController.navigate(homeRoute) {
                popUpTo(homeRoute) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            navController.navigate(targetRoute) {
                popUpTo(homeRoute) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    // Tentukan layar awal berdasarkan sesi JWT tersimpan (auto-redirect sesuai peran)
    val startDestination = remember {
        when (authState.loggedInRole) {
            "tentor" -> Screen.HomeTentor.route
            "siswa" -> Screen.HomeSiswa.route
            else -> Screen.Login.route
        }
    }

    // Setelah login berhasil, arahkan ke beranda sesuai peran dan hapus layar Login dari back stack
    LaunchedEffect(authState.loggedInRole) {
        when (authState.loggedInRole) {
            "tentor" -> {
                navController.navigate(Screen.HomeTentor.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
            "siswa" -> {
                navController.navigate(Screen.HomeSiswa.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    LaunchedEffect(authState.registerSuccess) {
        if (authState.registerSuccess) {
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Register.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                uiState = authState,
                onLoginClick = { email, password, rememberEmail ->
                    authViewModel.login(email, password, rememberEmail)
                },
                onPrefillConsumed = {
                    authViewModel.consumePrefilledEmail()
                },
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                uiState = authState,
                onRegisterClick = { nama, email, password, confirmPassword, role ->
                    authViewModel.register(nama, email, password, confirmPassword, role)
                },
                onNavigateToLogin = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        // --- Alur Peran Siswa ---
        composable(Screen.HomeSiswa.route) {
            LaunchedEffect(Unit) {
                jadwalViewModel.loadJadwal("")
                evaluasiViewModel.loadEvaluasi("")
                programViewModel.loadCatalog("")
            }
            RoleColorTheme(isTentor = false) {
                RoleHomeScreen(
                    role = "siswa",
                    userId = authState.loggedInUserId,
                    userName = authState.loggedInName,
                    jadwalList = jadwalState.jadwalList,
                    evaluasiList = evaluasiState.evaluasiList,
                    programCount = programState.programs.size,
                    onOpenKatalogProgram = {
                        programViewModel.clearStatus()
                        navController.navigate(Screen.KatalogProgram.route)
                    },
                    onOpenDaftarJadwalSiswa = {
                        jadwalViewModel.clearStatus()
                        navController.navigate(Screen.DaftarJadwalSiswa.route)
                    },
                    onOpenRiwayatEvaluasiSiswa = {
                        evaluasiViewModel.clearStatus()
                        navController.navigate(Screen.RaporSiswa.route)
                    },
                    onOpenLaporanPdfSiswa = {
                        laporanViewModel.clearMessages()
                        navController.navigate(Screen.LaporanPdfSiswa.route)
                    },
                    onLogoutClick = {
                        authViewModel.logout {
                            resetAllFeatureStates()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }
        }

        composable(Screen.KatalogProgram.route) {
            RoleColorTheme(isTentor = false) {
                KatalogProgramScreen(
                    uiState = programState,
                    jadwalBadgeCount = siswaActiveBadge,
                    onLoadCatalog = { q -> programViewModel.loadCatalog(q) },
                    onProgramClick = { programId ->
                        navController.navigate(Screen.DetailProgram.createRoute(programId))
                    },
                    onSelectTab = { tab -> navigateMainTab(false, MainNavTab.PROGRAM, tab) },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = Screen.DetailProgram.route,
            arguments = listOf(navArgument("programId") { type = NavType.IntType })
        ) { backStackEntry ->
            val programId = backStackEntry.arguments?.getInt("programId") ?: 0
            RoleColorTheme(isTentor = false) {
                DetailProgramScreen(
                    programId = programId,
                    uiState = programState,
                    onLoadDetail = { id -> programViewModel.loadProgramDetail(id) },
                    onPesanSesiClick = { id ->
                        jadwalViewModel.clearStatus()
                        navController.navigate(Screen.BookingSesi.createRoute(id))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = Screen.BookingSesi.route,
            arguments = listOf(navArgument("programId") { type = NavType.IntType })
        ) { backStackEntry ->
            val programId = backStackEntry.arguments?.getInt("programId") ?: 0
            val selectedProgram = programState.selectedProgram?.takeIf { it.id == programId }
            val programName = selectedProgram?.namaProgram
            val tentorId = selectedProgram?.tentorId ?: 0
            val jadwalKetersediaan = selectedProgram?.jadwalKetersediaan
            RoleColorTheme(isTentor = false) {
                PesanJadwalScreen(
                    programId = programId,
                    programName = programName,
                    tentorId = tentorId,
                    jadwalKetersediaan = jadwalKetersediaan,
                    uiState = jadwalState,
                    onLoadBookedSlots = { tId, tgl ->
                        jadwalViewModel.loadBookedSlots(tId, tgl)
                    },
                    onSubmitPesan = { id, tanggal, jamMulai, jamSelesai, metode ->
                        jadwalViewModel.pesanJadwal(id, tanggal, jamMulai, jamSelesai, metode, jadwalKetersediaan)
                    },
                    onBookingSuccess = {
                        jadwalViewModel.clearStatus()
                        navController.navigate(Screen.DaftarJadwalSiswa.route) {
                            popUpTo(Screen.HomeSiswa.route) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onBackClick = {
                        jadwalViewModel.clearStatus()
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(Screen.DaftarJadwalSiswa.route) {
            RoleColorTheme(isTentor = false) {
                DaftarJadwalSiswaScreen(
                    uiState = jadwalState,
                    onLoadJadwal = { jadwalViewModel.loadJadwal() },
                    onRescheduleClick = { jadwalId ->
                        jadwalViewModel.clearStatus()
                        navController.navigate(Screen.RescheduleJadwal.createRoute(jadwalId))
                    },
                    onBatalConfirm = { jadwalId ->
                        jadwalViewModel.batalJadwal(jadwalId)
                    },
                    onSelectTab = { tab -> navigateMainTab(false, MainNavTab.JADWAL, tab) },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = Screen.RescheduleJadwal.route,
            arguments = listOf(navArgument("jadwalId") { type = NavType.IntType })
        ) { backStackEntry ->
            val jadwalId = backStackEntry.arguments?.getInt("jadwalId") ?: 0
            val initialJadwal = jadwalViewModel.findJadwalById(jadwalId)
            RoleColorTheme(isTentor = false) {
                RescheduleJadwalScreen(
                    jadwalId = jadwalId,
                    initialJadwal = initialJadwal,
                    uiState = jadwalState,
                    onLoadBookedSlots = { tId, tgl, excludeId ->
                        jadwalViewModel.loadBookedSlots(tId, tgl, excludeId)
                    },
                    onSubmitReschedule = { id, tanggal, jamMulai, jamSelesai, metode ->
                        jadwalViewModel.rescheduleJadwal(
                            id,
                            tanggal,
                            jamMulai,
                            jamSelesai,
                            metode,
                            initialJadwal?.jadwalKetersediaan
                        )
                    },
                    onRescheduleSuccess = {
                        jadwalViewModel.clearStatus()
                        navController.popBackStack()
                    },
                    onBackClick = {
                        jadwalViewModel.clearStatus()
                        navController.popBackStack()
                    }
                )
            }
        }

        // Layar baca-saja untuk Siswa melihat dan mencari riwayat evaluasinya
        composable(Screen.RaporSiswa.route) {
            RoleColorTheme(isTentor = false) {
                RiwayatEvaluasiSiswaScreen(
                    uiState = evaluasiState,
                    jadwalBadgeCount = siswaActiveBadge,
                    onLoadEvaluasi = { query -> evaluasiViewModel.loadEvaluasi(query) },
                    onOpenPdfClick = {
                        laporanViewModel.clearMessages()
                        navController.navigate(Screen.LaporanPdfSiswa.route)
                    },
                    onSelectTab = { tab -> navigateMainTab(false, MainNavTab.EVALUASI, tab) },
                    onBackClick = {
                        evaluasiViewModel.clearStatus()
                        navController.popBackStack()
                    }
                )
            }
        }

        // Layar Siswa untuk mengunduh dan membuka Laporan Perkembangan Belajar PDF
        composable(Screen.LaporanPdfSiswa.route) {
            RoleColorTheme(isTentor = false) {
                LaporanPdfSiswaScreen(
                    uiState = laporanState,
                    onLoadPreview = { laporanViewModel.loadPreviewSiswa() },
                    onDownloadPdf = { laporanViewModel.downloadPdfSiswa() },
                    onOpenPdf = { uri -> laporanViewModel.openSavedPdf(uri) },
                    onBackClick = {
                        laporanViewModel.clearMessages()
                        navController.popBackStack()
                    }
                )
            }
        }

        // --- Alur Peran Tentor ---
        composable(Screen.HomeTentor.route) {
            LaunchedEffect(Unit) {
                profilTentorViewModel.loadProfil()
                programViewModel.loadMyPrograms()
                jadwalViewModel.loadJadwal("")
                evaluasiViewModel.loadEvaluasi("")
            }
            RoleColorTheme(isTentor = true) {
                RoleHomeScreen(
                    role = "tentor",
                    userId = authState.loggedInUserId,
                    userName = authState.loggedInName,
                    tentorProfilId = profilState.profil?.id ?: 0,
                    isProfilComplete = profilState.profil != null,
                    jadwalList = jadwalState.jadwalList,
                    evaluasiList = evaluasiState.evaluasiList,
                    programCount = programState.programs.size,
                    onOpenProfilTentor = {
                        navController.navigate(Screen.ProfilTentor.route)
                    },
                    onOpenKelolaProgram = {
                        programViewModel.clearStatus()
                        navController.navigate(Screen.KelolaProgram.route)
                    },
                    onOpenJadwalMasukTentor = {
                        jadwalViewModel.clearStatus()
                        navController.navigate(Screen.JadwalMasukTentor.route)
                    },
                    onOpenRiwayatEvaluasiTentor = {
                        evaluasiViewModel.clearStatus()
                        navController.navigate(Screen.RekapTentor.route)
                    },
                    onOpenLaporanPdfTentor = {
                        laporanViewModel.clearMessages()
                        navController.navigate(Screen.LaporanPdfTentor.route)
                    },
                    onLogoutClick = {
                        authViewModel.logout {
                            resetAllFeatureStates()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }
        }

        composable(Screen.ProfilTentor.route) {
            RoleColorTheme(isTentor = true) {
                ProfilTentorScreen(
                    uiState = profilState,
                    userId = authState.loggedInUserId,
                    userName = authState.loggedInName,
                    userEmail = authState.loggedInEmail,
                    onLoadProfil = { profilTentorViewModel.loadProfil() },
                    onSaveProfil = { gelar, keahlian, ketersediaan, kontak ->
                        profilTentorViewModel.saveProfil(gelar, keahlian, ketersediaan, kontak)
                    },
                    onValidationError = { msg -> profilTentorViewModel.showValidationError(msg) },
                    onClearMessages = { profilTentorViewModel.clearMessages() },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        // Layar Tentor untuk melihat, mencari, menyetujui/menolak, dan membatalkan jadwal
        composable(Screen.JadwalMasukTentor.route) {
            RoleColorTheme(isTentor = true) {
                DaftarJadwalTentorScreen(
                    uiState = jadwalState,
                    onLoadJadwal = { query -> jadwalViewModel.loadJadwal(query) },
                    onKonfirmasiStatus = { jadwalId, statusBaru ->
                        jadwalViewModel.konfirmasiJadwal(jadwalId, statusBaru)
                    },
                    onBatalkanSesi = { jadwalId ->
                        jadwalViewModel.batalJadwal(jadwalId)
                    },
                    onCatatEvaluasiClick = { jadwalId ->
                        evaluasiViewModel.clearStatus()
                        navController.navigate(Screen.InputPresensiNilai.createRoute(jadwalId))
                    },
                    onSelectTab = { tab -> navigateMainTab(true, MainNavTab.JADWAL, tab) },
                    onBackClick = {
                        jadwalViewModel.clearStatus()
                        navController.popBackStack()
                    }
                )
            }
        }

        // Layar Tentor untuk melihat, mencari, dan memperbarui riwayat evaluasi mengajar
        composable(Screen.RekapTentor.route) {
            RoleColorTheme(isTentor = true) {
                RiwayatEvaluasiTentorScreen(
                    uiState = evaluasiState,
                    jadwalBadgeCount = tentorPendingBadge,
                    onLoadEvaluasi = { query -> evaluasiViewModel.loadEvaluasi(query) },
                    onEditEvaluasiClick = { jadwalId, evaluasiId ->
                        evaluasiViewModel.clearStatus()
                        navController.navigate(Screen.InputPresensiNilai.createRoute(jadwalId, evaluasiId))
                    },
                    onOpenPdfClick = {
                        laporanViewModel.clearMessages()
                        navController.navigate(Screen.LaporanPdfTentor.route)
                    },
                    onSelectTab = { tab -> navigateMainTab(true, MainNavTab.EVALUASI, tab) },
                    onBackClick = {
                        evaluasiViewModel.clearStatus()
                        navController.popBackStack()
                    }
                )
            }
        }

        // Layar Tentor untuk mengunduh dan membuka Laporan Rekapitulasi Mengajar PDF
        composable(Screen.LaporanPdfTentor.route) {
            RoleColorTheme(isTentor = true) {
                LaporanPdfTentorScreen(
                    uiState = laporanState,
                    onLoadPreview = { laporanViewModel.loadPreviewTentor() },
                    onDownloadPdf = { laporanViewModel.downloadPdfTentor() },
                    onOpenPdf = { uri -> laporanViewModel.openSavedPdf(uri) },
                    onBackClick = {
                        laporanViewModel.clearMessages()
                        navController.popBackStack()
                    }
                )
            }
        }

        // Layar Tentor untuk mencatat presensi & nilai baru atau mengedit evaluasi selesai
        composable(
            route = Screen.InputPresensiNilai.route,
            arguments = listOf(
                navArgument("jadwalId") { type = NavType.IntType },
                navArgument("evaluasiId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val jadwalId = backStackEntry.arguments?.getInt("jadwalId") ?: 0
            val rawEvaluasiId = backStackEntry.arguments?.getInt("evaluasiId") ?: -1
            val initialEvaluasi = rawEvaluasiId
                .takeIf { it > 0 }
                ?.let { evaluasiViewModel.findEvaluasiById(it) }

            RoleColorTheme(isTentor = true) {
                FormEvaluasiScreen(
                    jadwalSesiId = jadwalId,
                    initialEvaluasi = initialEvaluasi,
                    uiState = evaluasiState,
                    onSubmitEvaluasi = { editingId, sesiId, kehadiran, nilaiText, catatan ->
                        evaluasiViewModel.saveEvaluasi(editingId, sesiId, kehadiran, nilaiText, catatan)
                    },
                    onSavedSuccess = {
                        evaluasiViewModel.clearStatus()
                        navController.popBackStack()
                    },
                    onBackClick = {
                        evaluasiViewModel.clearStatus()
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(Screen.KelolaProgram.route) {
            LaunchedEffect(Unit) {
                profilTentorViewModel.loadProfil()
            }
            RoleColorTheme(isTentor = true) {
                KelolaProgramScreen(
                    uiState = programState,
                    profilTentor = profilState.profil,
                    jadwalBadgeCount = tentorPendingBadge,
                    onLoadMyPrograms = { programViewModel.loadMyPrograms() },
                    onOpenProfilTentor = {
                        navController.navigate(Screen.ProfilTentor.route)
                    },
                    onAddClick = {
                        programViewModel.clearStatus()
                        navController.navigate(Screen.FormProgram.createRoute(null))
                    },
                    onEditClick = { programId ->
                        programViewModel.clearStatus()
                        navController.navigate(Screen.FormProgram.createRoute(programId))
                    },
                    onDeleteConfirm = { programId ->
                        programViewModel.deleteProgram(programId)
                    },
                    onSelectTab = { tab -> navigateMainTab(true, MainNavTab.PROGRAM, tab) },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = Screen.FormProgram.route,
            arguments = listOf(
                navArgument("programId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("programId") ?: -1
            val editingId = rawId.takeIf { it > 0 }
            LaunchedEffect(Unit) {
                if (profilState.profil == null) {
                    profilTentorViewModel.loadProfil()
                }
            }
            RoleColorTheme(isTentor = true) {
                FormProgramScreen(
                    editingProgramId = editingId,
                    profilTentor = profilState.profil,
                    uiState = programState,
                    onLoadProgram = { id -> programViewModel.loadProgramDetail(id) },
                    onOpenProfilTentor = {
                        navController.navigate(Screen.ProfilTentor.route)
                    },
                    onSubmit = { nama, kategori, jenjang, deskripsi, sesi, biaya, allowedSubjects ->
                        programViewModel.saveProgram(
                            editingProgramId = editingId,
                            namaProgram = nama,
                            kategoriMapel = kategori,
                            jenjangPendidikan = jenjang,
                            deskripsi = deskripsi,
                            jumlahSesiText = sesi,
                            biayaText = biaya,
                            allowedSubjects = allowedSubjects
                        )
                    },
                    onSavedNavigateBack = {
                        programViewModel.clearStatus()
                        navController.popBackStack()
                    },
                    onBackClick = {
                        programViewModel.clearStatus()
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
