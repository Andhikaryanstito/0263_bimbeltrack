package com.example.a0263_bimbeltrack.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0263_bimbeltrack.domain.repository.AuthRepositoryContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val loggedInRole: String? = null,
    val loggedInName: String = "",
    val registerSuccess: Boolean = false
)

/**
 * ViewModel MVVM untuk alur Login, Register, dan Logout (sesuai SRS REQ-1 s.d. REQ-5).
 */
class AuthViewModel(
    private val authRepository: AuthRepositoryContract
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            loggedInRole = if (authRepository.isLoggedIn()) authRepository.getSavedRole() else null,
            loggedInName = authRepository.getSavedUserName()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email dan kata sandi wajib diisi.") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format alamat email tidak valid.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val result = authRepository.login(trimmedEmail, password)
            result.fold(
                onSuccess = { auth ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            loggedInRole = auth.user.role,
                            loggedInName = auth.user.namaLengkap
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal login."
                        )
                    }
                }
            )
        }
    }

    fun register(namaLengkap: String, email: String, password: String, role: String) {
        val trimmedName = namaLengkap.trim()
        val trimmedEmail = email.trim()

        if (trimmedName.isEmpty() || trimmedEmail.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Seluruh kolom wajib diisi.") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format alamat email tidak valid.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Kata sandi minimal 6 karakter.") }
            return
        }
        if (role != "siswa" && role != "tentor") {
            _uiState.update { it.copy(errorMessage = "Pilih peran sebagai Siswa atau Tentor.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, infoMessage = null, registerSuccess = false)
            }
            val result = authRepository.register(trimmedName, trimmedEmail, password, role)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            infoMessage = "Registrasi berhasil. Silakan masuk dengan akun Anda.",
                            registerSuccess = true
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal mendaftarkan akun."
                        )
                    }
                }
            )
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.logout()
            _uiState.value = AuthUiState()
            onComplete()
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null, registerSuccess = false) }
    }

    class Factory(private val authRepository: AuthRepositoryContract) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                return AuthViewModel(authRepository) as T
            }
            throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
