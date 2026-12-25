package com.example.a0263_bimbeltrack.domain.repository

import android.net.Uri
import com.example.a0263_bimbeltrack.data.local.SavedPdfFile
import com.example.a0263_bimbeltrack.data.model.LaporanSiswaData
import com.example.a0263_bimbeltrack.data.model.LaporanTentorData

// Kontrak repository pengambilan data laporan, pembuatan PDF lokal, dan pembukaan berkas PDF
interface LaporanRepositoryContract {
    suspend fun fetchLaporanSiswa(): Result<LaporanSiswaData>
    suspend fun fetchLaporanTentor(): Result<LaporanTentorData>
    suspend fun downloadPdfSiswa(): Result<Pair<LaporanSiswaData, SavedPdfFile>>
    suspend fun downloadPdfTentor(): Result<Pair<LaporanTentorData, SavedPdfFile>>
    fun openPdf(uri: Uri): Result<Unit>
}
