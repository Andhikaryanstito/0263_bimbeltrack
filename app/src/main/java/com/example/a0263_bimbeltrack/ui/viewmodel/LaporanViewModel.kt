package com.example.a0263_bimbeltrack.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0263_bimbeltrack.data.local.SavedPdfFile
import com.example.a0263_bimbeltrack.data.model.LaporanSiswaData
import com.example.a0263_bimbeltrack.data.model.LaporanTentorData
import com.example.a0263_bimbeltrack.domain.repository.LaporanRepositoryContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Kondisi tampilan halaman unduh laporan PDF Siswa dan Tentor
data class LaporanUiState(
    val isLoading: Boolean = false,
    val isDownloading: Boolean = false,
    val laporanSiswa: LaporanSiswaData? = null,
    val laporanTentor: LaporanTentorData? = null,
    val savedPdf: SavedPdfFile? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

// ViewModel MVVM untuk pratinjau ringkasan, unduh PDF, dan membuka kembali berkas PDF lokal
class LaporanViewModel(
    private val repository: LaporanRepositoryContract
) : ViewModel() {

    private val _uiState = MutableStateFlow(LaporanUiState())
    val uiState: StateFlow<LaporanUiState> = _uiState.asStateFlow()

    // Memuat pratinjau ringkasan laporan Siswa saat halaman dibuka
    fun loadPreviewSiswa() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.fetchLaporanSiswa().fold(
                onSuccess = { data ->
                    _uiState.update { it.copy(isLoading = false, laporanSiswa = data) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // Memuat pratinjau ringkasan rekap mengajar Tentor saat halaman dibuka
    fun loadPreviewTentor() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.fetchLaporanTentor().fold(
                onSuccess = { data ->
                    _uiState.update { it.copy(isLoading = false, laporanTentor = data) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // Mengunduh data terbaru Siswa dan menyimpannya sebagai berkas PDF lokal
    fun downloadPdfSiswa() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloading = true, errorMessage = null, successMessage = null) }
            repository.downloadPdfSiswa().fold(
                onSuccess = { (data, file) ->
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            laporanSiswa = data,
                            savedPdf = file,
                            successMessage = "Laporan PDF berhasil disimpan: ${file.displayPath}"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isDownloading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // Mengunduh data terbaru Tentor dan menyimpannya sebagai berkas PDF lokal
    fun downloadPdfTentor() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloading = true, errorMessage = null, successMessage = null) }
            repository.downloadPdfTentor().fold(
                onSuccess = { (data, file) ->
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            laporanTentor = data,
                            savedPdf = file,
                            successMessage = "Rekapitulasi PDF berhasil disimpan: ${file.displayPath}"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isDownloading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // Membuka berkas PDF yang terakhir disimpan menggunakan aplikasi pembaca PDF
    fun openSavedPdf(uri: Uri) {
        repository.openPdf(uri).onFailure { err ->
            _uiState.update { it.copy(errorMessage = err.message) }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    // Mereset ringkasan & berkas PDF tersimpan di memori saat Logout agar bersih untuk akun berikutnya
    fun resetState() {
        _uiState.value = LaporanUiState()
    }

    class Factory(private val repository: LaporanRepositoryContract) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(LaporanViewModel::class.java)) {
                return LaporanViewModel(repository) as T
            }
            throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
