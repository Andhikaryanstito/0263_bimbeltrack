package com.example.a0263_bimbeltrack.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0263_bimbeltrack.data.model.CatatanEvaluasi
import com.example.a0263_bimbeltrack.domain.validator.EvaluasiValidator
import com.example.a0263_bimbeltrack.domain.repository.EvaluasiRepositoryContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Kondisi tampilan untuk halaman riwayat dan formulir presensi evaluasi
data class EvaluasiUiState(
    val isLoading: Boolean = false,
    val evaluasiList: List<CatatanEvaluasi> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val formSaved: Boolean = false
)

// ViewModel MVVM untuk alur pencatatan, pembaruan, dan pencarian riwayat evaluasi
class EvaluasiViewModel(
    private val repository: EvaluasiRepositoryContract
) : ViewModel() {

    private val _uiState = MutableStateFlow(EvaluasiUiState())
    val uiState: StateFlow<EvaluasiUiState> = _uiState.asStateFlow()

    // Memuat daftar riwayat evaluasi dari backend dengan kata kunci pencarian opsional
    fun loadEvaluasi(query: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, searchQuery = query, errorMessage = null) }
            repository.getEvaluasi(query).fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, evaluasiList = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // Menyimpan evaluasi baru atau memperbarui evaluasi yang sudah ada setelah validasi lokal
    fun saveEvaluasi(
        editingEvaluasiId: Int?,
        jadwalSesiId: Int,
        statusKehadiran: String,
        nilaiText: String,
        catatanEvaluasi: String
    ) {
        val validation = EvaluasiValidator.validate(statusKehadiran, nilaiText, catatanEvaluasi)
        if (validation.errorMessage != null) {
            _uiState.update { it.copy(errorMessage = validation.errorMessage, successMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null, formSaved = false)
            }
            val result = if (editingEvaluasiId == null) {
                repository.createEvaluasi(
                    jadwalSesiId = jadwalSesiId,
                    statusKehadiran = statusKehadiran,
                    nilaiLatihan = validation.normalizedNilai,
                    catatanEvaluasi = catatanEvaluasi
                )
            } else {
                repository.updateEvaluasi(
                    evaluasiId = editingEvaluasiId,
                    statusKehadiran = statusKehadiran,
                    nilaiLatihan = validation.normalizedNilai,
                    catatanEvaluasi = catatanEvaluasi
                )
            }

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = if (editingEvaluasiId == null) {
                                "Presensi dan evaluasi belajar berhasil dicatat."
                            } else {
                                "Catatan evaluasi berhasil diperbarui."
                            },
                            formSaved = true
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // Mencari data evaluasi tertentu dari daftar yang sudah dimuat berdasarkan ID
    fun findEvaluasiById(evaluasiId: Int): CatatanEvaluasi? =
        _uiState.value.evaluasiList.firstOrNull { it.id == evaluasiId }

    // Menghapus pesan notifikasi dan status selesai form setelah berpindah layar
    fun clearStatus() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null, formSaved = false) }
    }

    // Mereset seluruh state evaluasi di memori saat Logout agar tidak terbawa ke akun berikutnya
    fun resetState() {
        _uiState.value = EvaluasiUiState()
    }

    class Factory(private val repository: EvaluasiRepositoryContract) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(EvaluasiViewModel::class.java)) {
                return EvaluasiViewModel(repository) as T
            }
            throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
