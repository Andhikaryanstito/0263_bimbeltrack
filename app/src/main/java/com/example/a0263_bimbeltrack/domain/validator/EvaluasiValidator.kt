package com.example.a0263_bimbeltrack.domain.validator

// Hasil validasi form presensi dan evaluasi sebelum dikirim ke server
data class EvaluasiValidationResult(
    val errorMessage: String? = null,
    val normalizedNilai: Int? = null
)

// Helper validasi lokal untuk aturan kehadiran, nilai latihan, dan sanitasi catatan evaluasi (SRS REQ-19)
object EvaluasiValidator {
    private val validKehadiran = setOf("Hadir", "Izin", "Alpa")
    private val forbiddenCharsRegex = Regex("[<>$%#]")

    // Memastikan nilai 0-100 wajib diisi jika Hadir, wajib kosong jika Izin/Alpa, dan catatan bebas simbol ilegal/emoji
    fun validate(
        statusKehadiran: String,
        nilaiText: String,
        catatanEvaluasi: String = ""
    ): EvaluasiValidationResult {
        if (statusKehadiran !in validKehadiran) {
            return EvaluasiValidationResult(
                errorMessage = "Pilih status kehadiran: Hadir, Izin, atau Alpa."
            )
        }

        val cleanCatatan = catatanEvaluasi.trim()
        if (cleanCatatan.length > 500) {
            return EvaluasiValidationResult(
                errorMessage = "Catatan evaluasi maksimal 500 karakter."
            )
        }
        if (cleanCatatan.isNotEmpty() && (forbiddenCharsRegex.containsMatchIn(cleanCatatan) || containsEmoji(cleanCatatan))) {
            return EvaluasiValidationResult(
                errorMessage = "Catatan evaluasi tidak boleh mengandung emoji atau simbol ilegal (< > $ % #)."
            )
        }

        // Jika Siswa hadir, nilai latihan wajib angka bulat 0 sampai 100
        if (statusKehadiran == "Hadir") {
            val trimmed = nilaiText.trim()
            if (trimmed.isEmpty()) {
                return EvaluasiValidationResult(
                    errorMessage = "Nilai latihan wajib diisi (0-100) saat Siswa berstatus Hadir."
                )
            }
            if (!trimmed.all { it.isDigit() }) {
                return EvaluasiValidationResult(
                    errorMessage = "Nilai latihan hanya boleh berupa angka bulat 0 sampai 100."
                )
            }
            val parsed = trimmed.toIntOrNull()
            if (parsed == null || parsed !in 0..100) {
                return EvaluasiValidationResult(
                    errorMessage = "Nilai latihan harus berupa angka bulat antara 0 sampai 100."
                )
            }
            return EvaluasiValidationResult(normalizedNilai = parsed)
        }

        // Jika Izin atau Alpa, nilai latihan otomatis dikosongkan (null)
        return EvaluasiValidationResult(normalizedNilai = null)
    }

    private fun containsEmoji(text: String): Boolean {
        return text.codePoints().anyMatch { cp ->
            cp in 0x1F000..0x1FAFF || cp in 0x2600..0x27BF
        }
    }
}
