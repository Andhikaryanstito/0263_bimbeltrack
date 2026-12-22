package com.example.a0263_bimbeltrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0263_bimbeltrack.data.local.PdfReportGenerator
import com.example.a0263_bimbeltrack.data.local.TokenManager
import com.example.a0263_bimbeltrack.data.remote.RetrofitClient
import com.example.a0263_bimbeltrack.data.repository.AuthRepository
import com.example.a0263_bimbeltrack.data.repository.EvaluasiRepository
import com.example.a0263_bimbeltrack.data.repository.JadwalRepository
import com.example.a0263_bimbeltrack.data.repository.LaporanRepository
import com.example.a0263_bimbeltrack.data.repository.ProfilTentorRepository
import com.example.a0263_bimbeltrack.data.repository.ProgramRepository
import com.example.a0263_bimbeltrack.ui.navigation.BimbelTrackNavHost
import com.example.a0263_bimbeltrack.ui.theme._0263_bimbeltrackTheme
import com.example.a0263_bimbeltrack.ui.viewmodel.AuthViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.EvaluasiViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.JadwalViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.LaporanViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.ProfilTentorViewModel
import com.example.a0263_bimbeltrack.ui.viewmodel.ProgramViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = TokenManager(applicationContext)
        val pdfReportGenerator = PdfReportGenerator(applicationContext)
        val apiService = RetrofitClient.create(tokenManager)

        val authRepository = AuthRepository(apiService, tokenManager)
        val profilTentorRepository = ProfilTentorRepository(apiService)
        val programRepository = ProgramRepository(apiService)
        val jadwalRepository = JadwalRepository(apiService)
        val evaluasiRepository = EvaluasiRepository(apiService)
        val laporanRepository = LaporanRepository(apiService, pdfReportGenerator)

        setContent {
            _0263_bimbeltrackTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory(authRepository)
                )
                val profilTentorViewModel: ProfilTentorViewModel = viewModel(
                    factory = ProfilTentorViewModel.Factory(profilTentorRepository)
                )
                val programViewModel: ProgramViewModel = viewModel(
                    factory = ProgramViewModel.Factory(programRepository)
                )
                val jadwalViewModel: JadwalViewModel = viewModel(
                    factory = JadwalViewModel.Factory(jadwalRepository)
                )
                val evaluasiViewModel: EvaluasiViewModel = viewModel(
                    factory = EvaluasiViewModel.Factory(evaluasiRepository)
                )
                val laporanViewModel: LaporanViewModel = viewModel(
                    factory = LaporanViewModel.Factory(laporanRepository)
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
