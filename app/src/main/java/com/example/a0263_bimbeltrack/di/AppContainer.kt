package com.example.a0263_bimbeltrack.di

import android.content.Context
import com.example.a0263_bimbeltrack.data.local.PdfReportGenerator
import com.example.a0263_bimbeltrack.data.local.TokenManager
import com.example.a0263_bimbeltrack.data.remote.ApiService
import com.example.a0263_bimbeltrack.data.remote.RetrofitClient
import com.example.a0263_bimbeltrack.data.repository.AuthRepository
import com.example.a0263_bimbeltrack.data.repository.EvaluasiRepository
import com.example.a0263_bimbeltrack.data.repository.JadwalRepository
import com.example.a0263_bimbeltrack.data.repository.LaporanRepository
import com.example.a0263_bimbeltrack.data.repository.ProfilTentorRepository
import com.example.a0263_bimbeltrack.data.repository.ProgramRepository
import com.example.a0263_bimbeltrack.domain.repository.AuthRepositoryContract
import com.example.a0263_bimbeltrack.domain.repository.EvaluasiRepositoryContract
import com.example.a0263_bimbeltrack.domain.repository.JadwalRepositoryContract
import com.example.a0263_bimbeltrack.domain.repository.LaporanRepositoryContract
import com.example.a0263_bimbeltrack.domain.repository.ProfilTentorRepositoryContract
import com.example.a0263_bimbeltrack.domain.repository.ProgramRepositoryContract

// Wadah tunggal (Manual Dependency Injection) untuk merakit seluruh repository aplikasi
class AppContainer(context: Context) {

    // Lapisan penyimpanan lokal dan klien jaringan REST API
    private val tokenManager = TokenManager(context.applicationContext)
    private val pdfReportGenerator = PdfReportGenerator(context.applicationContext)
    private val apiService: ApiService = RetrofitClient.create(tokenManager)

    // Ekspos seluruh repository melalui kontrak interface layer domain
    val authRepository: AuthRepositoryContract = AuthRepository(apiService, tokenManager)
    val profilTentorRepository: ProfilTentorRepositoryContract = ProfilTentorRepository(apiService)
    val programRepository: ProgramRepositoryContract = ProgramRepository(apiService)
    val jadwalRepository: JadwalRepositoryContract = JadwalRepository(apiService)
    val evaluasiRepository: EvaluasiRepositoryContract = EvaluasiRepository(apiService)
    val laporanRepository: LaporanRepositoryContract = LaporanRepository(apiService, pdfReportGenerator)
}
