package com.example.a0263_bimbeltrack.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import com.example.a0263_bimbeltrack.domain.validator.JadwalValidator
import com.example.a0263_bimbeltrack.domain.repository.JadwalRepositoryContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JadwalUiState(
    val isLoading: Boolean = false,
    val jadwalList: List<JadwalSesi> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val actionCompleted: Boolean = false
)

/**
 * ViewModel MVVM untuk seluruh alur penjadwalan Siswa dan Tentor.
 */
class JadwalViewModel(
    private val repository: JadwalRepositoryContract
) : ViewModel() {

    private val _uiState = MutableStateFlow(JadwalUiState())
    val uiState: StateFlow<JadwalUiState> = _uiState.asStateFlow()

    fun loadJadwal(query: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, searchQuery = query, errorMessage = null) }
            repository.getJadwal(query).fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, jadwalList = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun pesanJadwal(
        programId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String
    ) {
        val validationError = JadwalValidator.validate(tanggal, jamMulai, jamSelesai, metodeBelajar)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, successMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null, actionCompleted = false)
            }
            repository.createJadwal(programId, tanggal, jamMulai, jamSelesai, metodeBelajar).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Pengajuan jadwal sesi berhasil dikirim dan menunggu konfirmasi Tentor.",
                            actionCompleted = true
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun rescheduleJadwal(
        jadwalId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String
    ) {
        val validationError = JadwalValidator.validate(tanggal, jamMulai, jamSelesai, metodeBelajar)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, successMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null, actionCompleted = false)
            }
            repository.rescheduleJadwal(jadwalId, tanggal, jamMulai, jamSelesai, metodeBelajar).fold(
                onSuccess = { updated ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            jadwalList = state.jadwalList.map { if (it.id == updated.id) it.copy(
                                tanggal = updated.tanggal,
                                jamMulai = updated.jamMulai,
                                jamSelesai = updated.jamSelesai,
                                metodeBelajar = updated.metodeBelajar,
                                statusSesi = updated.statusSesi,
                                isExpired = false
                            ) else it },
                            successMessage = "Jadwal berhasil diubah dan kembali berstatus Menunggu.",
                            actionCompleted = true
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun batalJadwal(jadwalId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.batalJadwal(jadwalId).fold(
                onSuccess = { updated ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            jadwalList = state.jadwalList.map {
                                if (it.id == updated.id) it.copy(statusSesi = updated.statusSesi) else it
                            },
                            successMessage = "Jadwal sesi berhasil dibatalkan."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun konfirmasiJadwal(jadwalId: Int, statusBaru: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.updateStatusJadwal(jadwalId, statusBaru).fold(
                onSuccess = { updated ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            jadwalList = state.jadwalList.map {
                                if (it.id == updated.id) it.copy(statusSesi = updated.statusSesi) else it
                            },
                            successMessage = if (statusBaru == "Terjadwal") {
                                "Pengajuan jadwal berhasil disetujui."
                            } else {
                                "Pengajuan jadwal telah ditolak."
                            }
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun findJadwalById(jadwalId: Int): JadwalSesi? =
        _uiState.value.jadwalList.firstOrNull { it.id == jadwalId }

    fun clearStatus() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null, actionCompleted = false) }
    }

    class Factory(private val repository: JadwalRepositoryContract) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(JadwalViewModel::class.java)) {
                return JadwalViewModel(repository) as T
            }
            throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
