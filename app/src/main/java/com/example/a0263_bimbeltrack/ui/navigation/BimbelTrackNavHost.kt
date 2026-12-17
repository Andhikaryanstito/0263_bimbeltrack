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
import com.example.a0263_bimbeltrack.ui.screens.auth.LoginScreen
import com.example.a0263_bimbeltrack.ui.screens.auth.RegisterScreen
import com.example.a0263_bimbeltrack.ui.screens.home.RoleHomeScreen
import com.example.a0263_bimbeltrack.ui.screens.siswa.DetailProgramScreen
import com.example.a0263_bimbeltrack.ui.screens.siswa.KatalogProgramScreen
import com.example.a0263_bimbeltrack.ui.screens.tentor.FormProgramScreen
import com.example.a0263_bimbeltrack.ui.screens.tentor.KelolaProgramScreen
import com.example.a0263_bimbeltrack.ui.screens.tentor.ProfilTentorScreen
import com.example.a0263_bimbeltrack.ui.viewmodel.AuthViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.ProfilTentorViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.ProgramViewModel

/**
 * Graph navigasi utama Navigation Compose dengan pemisahan otomatis beranda Siswa dan Tentor.
 */
@Composable
fun BimbelTrackNavHost(
    authViewModel: AuthViewModel,
    profilTentorViewModel: ProfilTentorViewModel,
    programViewModel: ProgramViewModel
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()
    val profilState by profilTentorViewModel.uiState.collectAsState()
    val programState by programViewModel.uiState.collectAsState()

    val startDestination = remember {
        when (authState.loggedInRole) {
            "tentor" -> Screen.HomeTentor.route
            "siswa" -> Screen.HomeSiswa.route
            else -> Screen.Login.route
        }
    }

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
                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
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
                onRegisterClick = { nama, email, password, role ->
                    authViewModel.register(nama, email, password, role)
                },
                onNavigateToLogin = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        // --- Alur Peran Siswa ---
        composable(Screen.HomeSiswa.route) {
            RoleHomeScreen(
                role = "siswa",
                userName = authState.loggedInName,
                onOpenKatalogProgram = {
                    programViewModel.clearStatus()
                    navController.navigate(Screen.KatalogProgram.route)
                },
                onLogoutClick = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.KatalogProgram.route) {
            KatalogProgramScreen(
                uiState = programState,
                onLoadCatalog = { q -> programViewModel.loadCatalog(q) },
                onProgramClick = { programId ->
                    navController.navigate(Screen.DetailProgram.createRoute(programId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.DetailProgram.route,
            arguments = listOf(navArgument("programId") { type = NavType.IntType })
        ) { backStackEntry ->
            val programId = backStackEntry.arguments?.getInt("programId") ?: 0
            DetailProgramScreen(
                programId = programId,
                uiState = programState,
                onLoadDetail = { id -> programViewModel.loadProgramDetail(id) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // --- Alur Peran Tentor ---
        composable(Screen.HomeTentor.route) {
            RoleHomeScreen(
                role = "tentor",
                userName = authState.loggedInName,
                onOpenProfilTentor = {
                    navController.navigate(Screen.ProfilTentor.route)
                },
                onOpenKelolaProgram = {
                    programViewModel.clearStatus()
                    navController.navigate(Screen.KelolaProgram.route)
                },
                onLogoutClick = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.ProfilTentor.route) {
            ProfilTentorScreen(
                uiState = profilState,
                onLoadProfil = { profilTentorViewModel.loadProfil() },
                onSaveProfil = { gelar, keahlian, ketersediaan, kontak ->
                    profilTentorViewModel.saveProfil(gelar, keahlian, ketersediaan, kontak)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.KelolaProgram.route) {
            KelolaProgramScreen(
                uiState = programState,
                onLoadMyPrograms = { programViewModel.loadMyPrograms() },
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
                onBackClick = { navController.popBackStack() }
            )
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
            FormProgramScreen(
                editingProgramId = editingId,
                uiState = programState,
                onLoadProgram = { id -> programViewModel.loadProgramDetail(id) },
                onSubmit = { nama, kategori, jenjang, deskripsi, sesi, biaya ->
                    programViewModel.saveProgram(
                        editingProgramId = editingId,
                        namaProgram = nama,
                        kategoriMapel = kategori,
                        jenjangPendidikan = jenjang,
                        deskripsi = deskripsi,
                        jumlahSesiText = sesi,
                        biayaText = biaya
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
