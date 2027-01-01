package com.example.a0263_bimbeltrack.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0263_bimbeltrack.data.model.ProfilTentor
import com.example.a0263_bimbeltrack.domain.repository.ProfilTentorRepositoryContract
import com.example.a0263_bimbeltrack.domain.validator.ProfilTentorValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilTentorUiState(
    val isLoading: Boolean = false,
    val profil: ProfilTentor? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

// ViewModel MVVM untuk memuat dan menyimpan (upsert) profil akademik serta ketersediaan mengajar Tentor
class ProfilTentorViewModel(
    private val repository: ProfilTentorRepositoryContract
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilTentorUiState())
    val uiState: StateFlow<ProfilTentorUiState> = _uiState.asStateFlow()

    // Mengambil profil mengajar Tentor yang sedang login (null jika belum pernah dilengkapi)
    fun loadProfil() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.getProfil().fold(
                onSuccess = { data ->
                    _uiState.update { it.copy(isLoading = false, profil = data) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // Validasi gelar, linearitas mapel, jadwal ketersediaan, & nomor WA sebelum dikirim ke backend
    fun saveProfil(
        gelarAkademik: String,
        keahlianMapel: String,
        jadwalKetersediaan: String,
        kontakTelepon: String
    ) {
        val validationError = ProfilTentorValidator.validateFormattedAll(
            gelarAkademik = gelarAkademik,
            keahlianMapel = keahlianMapel,
            jadwalKetersediaan = jadwalKetersediaan,
            kontakTelepon = kontakTelepon
        )
        if (validationError != null) {
            _uiState.update {
                it.copy(
                    errorMessage = validationError,
                    successMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.upsertProfil(
                gelarAkademik.trim(),
                keahlianMapel.trim(),
                jadwalKetersediaan.trim(),
                kontakTelepon.trim()
            ).fold(
                onSuccess = { saved ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            profil = saved,
                            successMessage = "Profil tentor berhasil disimpan."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun showValidationError(message: String) {
        _uiState.update { it.copy(errorMessage = message, successMessage = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    // Mereset seluruh state profil di memori saat Logout agar tidak terbawa ke akun berikutnya
    fun resetState() {
        _uiState.value = ProfilTentorUiState()
    }

    class Factory(private val repository: ProfilTentorRepositoryContract) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProfilTentorViewModel::class.java)) {
                return ProfilTentorViewModel(repository) as T
            }
            throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
