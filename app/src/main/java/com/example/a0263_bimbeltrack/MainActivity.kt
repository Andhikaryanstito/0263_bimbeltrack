package com.example.a0263_bimbeltrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0263_bimbeltrack.di.AppContainer
import com.example.a0263_bimbeltrack.ui.navigation.BimbelTrackNavHost
import com.example.a0263_bimbeltrack.ui.theme._0263_bimbeltrackTheme
import com.example.a0263_bimbeltrack.ui.viewmodel.AuthViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.EvaluasiViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.JadwalViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.LaporanViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.ProfilTentorViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.ProgramViewModel

// Titik masuk utama aplikasi BimbelTrack yang menyiapkan AppContainer dan navigasi Compose
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Ambil seluruh dependency repository dari satu wadah AppContainer
        val container = AppContainer(applicationContext)

        setContent {
            _0263_bimbeltrackTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory(container.authRepository)
                )
                val profilTentorViewModel: ProfilTentorViewModel = viewModel(
                    factory = ProfilTentorViewModel.Factory(container.profilTentorRepository)
                )
                val programViewModel: ProgramViewModel = viewModel(
                    factory = ProgramViewModel.Factory(container.programRepository)
                )
                val jadwalViewModel: JadwalViewModel = viewModel(
                    factory = JadwalViewModel.Factory(container.jadwalRepository)
                )
                val evaluasiViewModel: EvaluasiViewModel = viewModel(
                    factory = EvaluasiViewModel.Factory(container.evaluasiRepository)
                )
                val laporanViewModel: LaporanViewModel = viewModel(
                    factory = LaporanViewModel.Factory(container.laporanRepository)
                )
                BimbelTrackNavHost(
                    authViewModel = authViewModel,
                    profilTentorViewModel = profilTentorViewModel,
                    programViewModel = programViewModel,
                    jadwalViewModel = jadwalViewModel,
                    evaluasiViewModel = evaluasiViewModel,
                    laporanViewModel = laporanViewModel
                )
            }
        }
    }
}
