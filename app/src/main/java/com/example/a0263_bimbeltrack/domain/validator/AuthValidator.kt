package com.example.a0263_bimbeltrack.domain.validator

// Validasi ketat untuk alur Daftar dan Masuk di sisi Android (selaras dengan backend Node.js Express)
object AuthValidator {
    private val EMAIL_REGEX = Regex("^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")
    private val NAMA_REGEX = Regex("^[A-Za-z.']+(?: [A-Za-z.']+)*$")
    private val PASSWORD_ALLOWED_REGEX = Regex("^[\\x21-\\x7E]+$")

    // Normalisasi email menjadi huruf kecil dan tanpa spasi di awal/akhir
    fun normalizeEmail(rawEmail: String): String = rawEmail.trim().lowercase()

    // Mengubah nama lengkap menjadi format Title Case yang rapi
    fun normalizeNamaTitleCase(rawNama: String): String {
        return rawNama
            .trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .joinToString(" ") { word ->
                val result = StringBuilder()
                var capitalizeNext = true
                for (ch in word) {
                    if (ch == '.' || ch == '\'') {
                        result.append(ch)
                        capitalizeNext = true
                    } else {
                        result.append(if (capitalizeNext) ch.uppercaseChar() else ch.lowercaseChar())
                        capitalizeNext = false
                    }
                }
                result.toString()
            }
    }

    // Validasi alamat email ketat (tolak spasi, dua titik berurutan, emoji, dan simbol ilegal)
    fun validateEmail(rawEmail: String): String? {
        val email = normalizeEmail(rawEmail)
        if (email.isEmpty()) {
            return "Alamat email wajib diisi."
        }
        if (email.length > 100) {
            return "Alamat email maksimal 100 karakter."
        }
        if (email.any { it.isWhitespace() } || email.contains("..") || !EMAIL_REGEX.matches(email)) {
            return "Format email tidak valid. Hindari spasi, titik berurutan, emoji, atau simbol ilegal."
        }
        val parts = email.split("@")
        if (parts.size != 2) {
            return "Format email tidak valid."
        }
        val local = parts[0]
        val domain = parts[1]
        if (local.startsWith('.') || local.endsWith('.') ||
            domain.startsWith('.') || domain.endsWith('.') ||
            domain.startsWith('-') || domain.endsWith('-')
        ) {
            return "Format email tidak valid. Periksa bagian sebelum dan sesudah tanda @."
        }
        return null
    }

    // Validasi nama lengkap (3-60 karakter, hanya huruf, spasi tunggal, titik, dan apostrof)
    fun validateNama(rawNama: String): String? {
        val trimmed = rawNama.trim()
        if (trimmed.isEmpty()) {
            return "Nama lengkap wajib diisi."
        }
        if (trimmed.length !in 3..60) {
            return "Nama lengkap harus antara 3 sampai 60 karakter."
        }
        if (trimmed.contains("..") || trimmed.contains("''") || !NAMA_REGEX.matches(trimmed)) {
            return "Nama lengkap hanya boleh berisi huruf, spasi tunggal, titik (.), dan apostrof (')."
        }
        val letterCount = trimmed.count { it in 'A'..'Z' || it in 'a'..'z' }
        if (letterCount < 3) {
            return "Nama lengkap minimal mengandung 3 huruf."
        }
        return null
    }

    // Validasi kekuatan kata sandi khusus saat registrasi akun baru (Login tetap menerima akun lama/seed)
    fun validatePasswordRegister(password: String): String? {
        if (password.isEmpty()) {
            return "Kata sandi wajib diisi."
        }
        if (password.any { it.isWhitespace() }) {
            return "Kata sandi tidak boleh mengandung spasi."
        }
        if (password.length < 8) {
            return "Kata sandi minimal 8 karakter."
        }
        if (password.length > 72) {
            return "Kata sandi maksimal 72 karakter."
        }
        if (!PASSWORD_ALLOWED_REGEX.matches(password)) {
            return "Kata sandi tidak boleh mengandung emoji atau karakter khusus tidak valid."
        }
        val hasUpper = password.any { it in 'A'..'Z' }
        val hasLower = password.any { it in 'a'..'z' }
        val hasDigit = password.any { it in '0'..'9' }
        if (!hasUpper || !hasLower || !hasDigit) {
            return "Kata sandi wajib mengandung minimal 1 huruf kapital, 1 huruf kecil, dan 1 angka."
        }
        return null
    }

    // Validasi kecocokan konfirmasi kata sandi di UI/ViewModel (tidak dikirim atau disimpan ke database)
    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        if (confirmPassword.isEmpty()) {
            return "Konfirmasi kata sandi wajib diisi."
        }
        if (password != confirmPassword) {
            return "Konfirmasi kata sandi tidak sama dengan kata sandi."
        }
        return null
    }
}
