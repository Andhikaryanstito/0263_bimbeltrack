package com.example.a0263_bimbeltrack.domain.validator

// Hasil validasi form presensi dan evaluasi sebelum dikirim ke server
data class EvaluasiValidationResult(
    val errorMessage: String? = null,
    val normalizedNilai: Int? = null
)

// Helper validasi lokal untuk aturan kehadiran dan nilai latihan (SRS REQ-17)
object EvaluasiValidator {
    private val validKehadiran = setOf("Hadir", "Izin", "Alpa")

    // Memastikan nilai 0-100 wajib diisi jika Hadir, dan wajib kosong jika Izin atau Alpa
    fun validate(statusKehadiran: String, nilaiText: String): EvaluasiValidationResult {
        if (statusKehadiran !in validKehadiran) {
            return EvaluasiValidationResult(
                errorMessage = "Pilih status kehadiran: Hadir, Izin, atau Alpa."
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
}
