package com.example.a0263_bimbeltrack.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0263_bimbeltrack.data.model.ProgramBimbel
import com.example.a0263_bimbeltrack.data.model.ProgramRequest
import com.example.a0263_bimbeltrack.domain.repository.ProgramRepositoryContract
import com.example.a0263_bimbeltrack.domain.validator.ProgramValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProgramUiState(
    val isLoading: Boolean = false,
    val programs: List<ProgramBimbel> = emptyList(),
    val selectedProgram: ProgramBimbel? = null,
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val formSaved: Boolean = false
)

// ViewModel MVVM untuk katalog program Siswa serta operasi CRUDS program milik Tentor
class ProgramViewModel(
    private val repository: ProgramRepositoryContract
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgramUiState())
    val uiState: StateFlow<ProgramUiState> = _uiState.asStateFlow()

    // Memuat katalog seluruh program untuk Siswa (mendukung pencarian kata kunci)
    fun loadCatalog(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, searchQuery = query, errorMessage = null) }
            repository.getPrograms(query = query, mine = false).fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, programs = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // Memuat daftar program milik Tentor yang sedang login (?mine=true)
    fun loadMyPrograms() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getPrograms(mine = true).fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, programs = list) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // Memuat detail 1 program beserta profil Tentor pengampunya
    fun loadProgramDetail(programId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedProgram = null) }
            repository.getProgramById(programId).fold(
                onSuccess = { item ->
                    _uiState.update { it.copy(isLoading = false, selectedProgram = item) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    // Validasi lokal (judul, mapel linear profil, min. Rp 20.000/pertemuan) lalu simpan atau perbarui program
    fun saveProgram(
        editingProgramId: Int?,
        namaProgram: String,
        kategoriMapel: String,
        jenjangPendidikan: String,
        deskripsi: String,
        jumlahSesiText: String,
        biayaText: String,
        allowedSubjects: List<String> = emptyList()
    ) {
        val validationError = ProgramValidator.validate(
            namaProgram = namaProgram,
            kategoriMapel = kategoriMapel,
            jenjangPendidikan = jenjangPendidikan,
            deskripsi = deskripsi,
            jumlahSesiText = jumlahSesiText,
            biayaText = biayaText,
            allowedSubjects = allowedSubjects
        )
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, successMessage = null) }
            return
        }

        val jumlahSesi = jumlahSesiText.filter { it.isDigit() }.toInt()
        val biaya = biayaText.filter { it.isDigit() }.toDouble()

        val request = ProgramRequest(
            namaProgram = ProgramValidator.normalizeTitleCase(namaProgram),
            kategoriMapel = kategoriMapel.trim(),
            jenjangPendidikan = jenjangPendidikan.trim(),
            deskripsi = deskripsi.trim().takeIf { it.isNotEmpty() },
            jumlahSesi = jumlahSesi,
            biaya = biaya
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null, formSaved = false) }
            val result = if (editingProgramId == null) {
                repository.createProgram(request)
            } else {
                repository.updateProgram(editingProgramId, request)
            }
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = if (editingProgramId == null) "Program berhasil ditambahkan." else "Program berhasil diperbarui.",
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

    fun deleteProgram(programId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.deleteProgram(programId).fold(
                onSuccess = { msg ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            programs = it.programs.filterNot { p -> p.id == programId },
                            successMessage = msg
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
            )
        }
    }

    fun clearStatus() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null, formSaved = false) }
    }

    // Mereset seluruh state program di memori saat Logout agar tidak terbawa ke akun berikutnya
    fun resetState() {
        _uiState.value = ProgramUiState()
    }

    class Factory(private val repository: ProgramRepositoryContract) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProgramViewModel::class.java)) {
                return ProgramViewModel(repository) as T
            }
            throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
