package com.example.a0263_bimbeltrack.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Mengelola penyimpanan terenkripsi Access Token, Refresh Token (JWT), dan profil sesi
 * di penyimpanan privat aplikasi menggunakan kunci Android Keystore (sesuai SRS 2.5 & 5.3).
 */
class TokenManager(context: Context) {

    // Membuat kunci master AES-256 yang diamankan oleh Android Keystore perangkat
    private val masterKey: MasterKey = MasterKey.Builder(context.applicationContext)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    // SharedPreferences terenkripsi agar JWT & data sesi tidak tersimpan sebagai teks biasa
    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context.applicationContext,
        PREFS_FILE_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    // Menyimpan seluruh sesi login (Access Token, Refresh Token, dan identitas akun)
    fun saveSession(
        accessToken: String,
        refreshToken: String,
        userId: Int,
        namaLengkap: String,
        email: String,
        role: String
    ) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_USER_NAME, namaLengkap)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_ROLE, role)
            .apply()
    }

    // Memperbarui Access Token saja setelah proses auto-refresh berhasil
    fun updateAccessToken(accessToken: String) {
        prefs.edit().putString(KEY_ACCESS_TOKEN, accessToken).apply()
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, 0)

    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "") ?: ""

    fun getUserEmail(): String = prefs.getString(KEY_USER_EMAIL, "") ?: ""

    fun getUserRole(): String? = prefs.getString(KEY_USER_ROLE, null)

    // Mengecek apakah sesi masih ada agar pengguna tidak perlu login ulang saat membuka aplikasi
    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank() && !getUserRole().isNullOrBlank()

    // Menghapus seluruh data sesi JWT saat Logout atau saat Refresh Token kedaluwarsa
    fun clearSession() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_ROLE)
            .apply()
    }

    // Menyimpan hanya email terakhir untuk kemudahan Login (kata sandi TIDAK pernah disimpan manual)
    fun saveRememberedEmail(email: String) {
        prefs.edit().putString(KEY_REMEMBERED_EMAIL, email.trim().lowercase()).apply()
    }

    fun getRememberedEmail(): String = prefs.getString(KEY_REMEMBERED_EMAIL, "") ?: ""

    fun clearRememberedEmail() {
        prefs.edit().remove(KEY_REMEMBERED_EMAIL).apply()
    }

    companion object {
        private const val PREFS_FILE_NAME = "bimbeltrack_secure_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_REMEMBERED_EMAIL = "remembered_email"
    }
}
