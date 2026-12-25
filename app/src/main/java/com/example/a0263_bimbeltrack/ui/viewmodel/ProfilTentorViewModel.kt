package com.example.a0263_bimbeltrack.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0263_bimbeltrack.data.model.ProfilTentor
import com.example.a0263_bimbeltrack.domain.repository.ProfilTentorRepositoryContract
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

class ProfilTentorViewModel(
    private val repository: ProfilTentorRepositoryContract
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilTentorUiState())
    val uiState: StateFlow<ProfilTentorUiState> = _uiState.asStateFlow()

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

    fun saveProfil(
        gelarAkademik: String,
        keahlianMapel: String,
        jadwalKetersediaan: String,
        kontakTelepon: String
    ) {
        if (gelarAkademik.isBlank() || keahlianMapel.isBlank() || jadwalKetersediaan.isBlank() || kontakTelepon.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = "Seluruh kolom profil tentor wajib diisi.",
                    successMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.upsertProfil(gelarAkademik, keahlianMapel, jadwalKetersediaan, kontakTelepon).fold(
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
