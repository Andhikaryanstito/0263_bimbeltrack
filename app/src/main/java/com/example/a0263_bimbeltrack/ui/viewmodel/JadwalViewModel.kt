package com.example.a0263_bimbeltrack.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import com.example.a0263_bimbeltrack.data.model.SlotTerisi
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
    val bookedSlots: List<SlotTerisi> = emptyList(),
    val isLoadingSlots: Boolean = false,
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

    // Memuat daftar jadwal dari API sesuai peran (Siswa: miliknya; Tentor: program ajarnya + pencarian ?q=)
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

    // Pengajuan booking baru oleh Siswa (validasi durasi 30-180 mnt, masa depan, & ketersediaan Tentor)
    fun pesanJadwal(
        programId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String,
        jadwalKetersediaan: String? = null
    ) {
        val validationError = JadwalValidator.validate(
            tanggal = tanggal,
            jamMulai = jamMulai,
            jamSelesai = jamSelesai,
            metodeBelajar = metodeBelajar,
            jadwalKetersediaan = jadwalKetersediaan
        )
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

    // Ubah waktu/metode jadwal oleh Siswa (validasi ulang & status dikembalikan ke Menunggu)
    fun rescheduleJadwal(
        jadwalId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String,
        jadwalKetersediaan: String? = null
    ) {
        val validationError = JadwalValidator.validate(
            tanggal = tanggal,
            jamMulai = jamMulai,
            jamSelesai = jamSelesai,
            metodeBelajar = metodeBelajar,
            jadwalKetersediaan = jadwalKetersediaan
        )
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

    // Membatalkan sesi aktif (soft-cancel: status diubah ke Dibatalkan tanpa menghapus riwayat)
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

    // Konfirmasi pengajuan jadwal oleh Tentor (Setujui -> Terjadwal dengan cek ulang bentrok, Tolak -> Ditolak)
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

    // Memuat slot jam aktif milik Tentor pada tanggal yang dipilih (tanpa identitas Siswa lain)
    fun loadBookedSlots(tentorId: Int, tanggal: String, excludeJadwalId: Int? = null) {
        if (tentorId <= 0 || tanggal.isBlank()) {
            _uiState.update { it.copy(bookedSlots = emptyList(), isLoadingSlots = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSlots = true, bookedSlots = emptyList()) }
            repository.getSlotTerisi(tentorId, tanggal, excludeJadwalId).fold(
                onSuccess = { slots ->
                    _uiState.update { it.copy(isLoadingSlots = false, bookedSlots = slots) }
                },
                onFailure = {
                    _uiState.update { it.copy(isLoadingSlots = false, bookedSlots = emptyList()) }
                }
            )
        }
    }

    fun clearBookedSlots() {
        _uiState.update { it.copy(bookedSlots = emptyList(), isLoadingSlots = false) }
    }

    fun findJadwalById(jadwalId: Int): JadwalSesi? =
        _uiState.value.jadwalList.firstOrNull { it.id == jadwalId }

    fun clearStatus() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null,
                actionCompleted = false,
                bookedSlots = emptyList(),
                isLoadingSlots = false
            )
        }
    }

    // Mereset seluruh state jadwal di memori saat Logout agar tidak terbawa ke akun berikutnya
    fun resetState() {
        _uiState.value = JadwalUiState()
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
