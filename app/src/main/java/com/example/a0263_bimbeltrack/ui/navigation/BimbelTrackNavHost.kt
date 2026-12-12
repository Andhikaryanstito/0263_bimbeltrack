package com.example.a0263_bimbeltrack.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a0263_bimbeltrack.ui.screens.auth.LoginScreen
import com.example.a0263_bimbeltrack.ui.screens.auth.RegisterScreen
import com.example.a0263_bimbeltrack.ui.screens.home.RoleHomeScreen
import com.example.a0263_bimbeltrack.ui.viewmodel.AuthViewModel

/**
 * Graph navigasi utama Navigation Compose dengan pemisahan otomatis beranda Siswa dan Tentor.
 */
@Composable
fun BimbelTrackNavHost(
    authViewModel: AuthViewModel
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()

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

        composable(Screen.HomeSiswa.route) {
            RoleHomeScreen(
                role = "siswa",
                userName = authState.loggedInName,
                onLogoutClick = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.HomeTentor.route) {
            RoleHomeScreen(
                role = "tentor",
                userName = authState.loggedInName,
                onLogoutClick = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}
