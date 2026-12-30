package com.example.a0263_bimbeltrack.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a0263_bimbeltrack.domain.repository.AuthRepositoryContract
import com.example.a0263_bimbeltrack.domain.validator.AuthValidator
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
    val loggedInUserId: Int = 0,
    val loggedInName: String = "",
    val loggedInEmail: String = "",
    val rememberedEmail: String = "",
    val prefilledEmail: String? = null,
    val registerSuccess: Boolean = false
)

/**
 * ViewModel MVVM untuk alur Login, Register, dan Logout (sesuai SRS REQ-1 s.d. REQ-6).
 */
class AuthViewModel(
    private val authRepository: AuthRepositoryContract
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            loggedInRole = if (authRepository.isLoggedIn()) authRepository.getSavedRole() else null,
            loggedInUserId = if (authRepository.isLoggedIn()) authRepository.getSavedUserId() else 0,
            loggedInName = authRepository.getSavedUserName(),
            loggedInEmail = authRepository.getSavedUserEmail(),
            rememberedEmail = authRepository.getRememberedEmail()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Login tetap menerima akun lama/seed (mis. bimbel123) tanpa syarat kompleksitas registrasi baru
    fun login(email: String, password: String, rememberEmail: Boolean = true) {
        val normalizedEmail = AuthValidator.normalizeEmail(email)
        if (normalizedEmail.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email dan kata sandi wajib diisi.") }
            return
        }
        val emailError = AuthValidator.validateEmail(normalizedEmail)
        if (emailError != null) {
            _uiState.update { it.copy(errorMessage = emailError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val result = authRepository.login(normalizedEmail, password)
            result.fold(
                onSuccess = { auth ->
                    if (rememberEmail) {
                        authRepository.saveRememberedEmail(normalizedEmail)
                    } else {
                        authRepository.clearRememberedEmail()
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            loggedInRole = auth.user.role,
                            loggedInUserId = auth.user.id,
                            loggedInName = auth.user.namaLengkap,
                            loggedInEmail = auth.user.email,
                            rememberedEmail = if (rememberEmail) normalizedEmail else "",
                            prefilledEmail = null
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

    // Registrasi dengan validasi ketat nama (Title Case), email, sandi min. 8 karakter, dan konfirmasi sandi
    fun register(
        namaLengkap: String,
        email: String,
        password: String,
        confirmPassword: String,
        role: String
    ) {
        val namaError = AuthValidator.validateNama(namaLengkap)
        if (namaError != null) {
            _uiState.update { it.copy(errorMessage = namaError) }
            return
        }
        val normalizedEmail = AuthValidator.normalizeEmail(email)
        val emailError = AuthValidator.validateEmail(normalizedEmail)
        if (emailError != null) {
            _uiState.update { it.copy(errorMessage = emailError) }
            return
        }
        val passwordError = AuthValidator.validatePasswordRegister(password)
        if (passwordError != null) {
            _uiState.update { it.copy(errorMessage = passwordError) }
            return
        }
        val confirmError = AuthValidator.validateConfirmPassword(password, confirmPassword)
        if (confirmError != null) {
            _uiState.update { it.copy(errorMessage = confirmError) }
            return
        }
        if (role != "siswa" && role != "tentor") {
            _uiState.update { it.copy(errorMessage = "Pilih peran sebagai Siswa atau Tentor.") }
            return
        }

        val normalizedNama = AuthValidator.normalizeNamaTitleCase(namaLengkap)

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, infoMessage = null, registerSuccess = false)
            }
            val result = authRepository.register(normalizedNama, normalizedEmail, password, role)
            result.fold(
                onSuccess = {
                    authRepository.saveRememberedEmail(normalizedEmail)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            infoMessage = "Registrasi berhasil. Silakan masuk dengan akun Anda.",
                            rememberedEmail = normalizedEmail,
                            prefilledEmail = normalizedEmail,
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

    // Menghapus sesi di server & lokal lalu mereset state sambil mempertahankan email terakhir bila diaktifkan
    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.logout()
            val savedEmail = authRepository.getRememberedEmail()
            _uiState.value = AuthUiState(rememberedEmail = savedEmail)
            onComplete()
        }
    }

    // Menandai email hasil registrasi sudah disalin ke kolom Login agar tidak menimpa ketikan ulang
    fun consumePrefilledEmail() {
        _uiState.update { it.copy(prefilledEmail = null) }
    }

    // Membersihkan pesan error/info sementara saat berpindah layar
    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null, registerSuccess = false) }
    }

    // Factory untuk menyuntikkan AuthRepositoryContract ke dalam AuthViewModel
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
