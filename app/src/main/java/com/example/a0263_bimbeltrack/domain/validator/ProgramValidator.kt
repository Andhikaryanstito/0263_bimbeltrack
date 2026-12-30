package com.example.a0263_bimbeltrack.domain.validator

// Validasi data Program Bimbel di sisi Android (constraint DB CHECK biaya >= 0 tetap utuh)
object ProgramValidator {
    val JENJANG_OPTIONS = listOf("SD", "SMP", "SMA", "UTBK/Umum")
    private val JUDUL_REGEX = Regex("^[A-Za-z0-9 \\-&()/\\+]+$")
    private val DESKRIPSI_FORBIDDEN_REGEX = Regex("[<>$%#]")

    const val MIN_SESI = 1
    const val MAX_SESI = 100
    const val MIN_BIAYA = 20_000L
    const val MIN_BIAYA_PER_SESI = 20_000L
    const val MAX_BIAYA = 10_000_000L

    // Format judul program ke Title Case sambil menjaga singkatan seperti SMA/UTBK
    fun normalizeTitleCase(raw: String): String {
        return raw.trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .joinToString(" ") { word ->
                if (word.length >= 2 && word.all { it.isUpperCase() || it.isDigit() }) {
                    word
                } else {
                    word.lowercase().replaceFirstChar { it.uppercaseChar() }
                }
            }
    }

    // Format string digit murni menjadi pemisah ribuan titik untuk tampilan harga (mis. "150000" -> "150.000")
    fun formatThousands(digitsOnly: String): String {
        val clean = digitsOnly.filter { it.isDigit() }.trimStart('0').ifEmpty {
            if (digitsOnly.any { it == '0' }) "0" else ""
        }
        if (clean.isEmpty()) return ""
        val sb = StringBuilder()
        var count = 0
        for (i in clean.length - 1 downTo 0) {
            sb.append(clean[i])
            count++
            if (count % 3 == 0 && i != 0) sb.append('.')
        }
        return sb.reverse().toString()
    }

    fun validate(
        namaProgram: String,
        kategoriMapel: String,
        jenjangPendidikan: String,
        deskripsi: String,
        jumlahSesiText: String,
        biayaText: String,
        allowedSubjects: List<String> = emptyList()
    ): String? {
        val trimmedNama = namaProgram.trim()
        if (trimmedNama.isEmpty() || kategoriMapel.isBlank() || jenjangPendidikan.isBlank() ||
            jumlahSesiText.isBlank() || biayaText.isBlank()
        ) {
            return "Seluruh kolom wajib program harus diisi."
        }
        if (trimmedNama.length !in 5..60) {
            return "Nama program harus antara 5 sampai 60 karakter."
        }
        if (!JUDUL_REGEX.matches(trimmedNama)) {
            return "Nama program hanya boleh berisi huruf, angka, spasi, dan tanda baca wajar (- & ( ) / +)."
        }
        if (trimmedNama.count { it in 'A'..'Z' || it in 'a'..'z' } < 2) {
            return "Nama program wajib mengandung minimal 2 huruf."
        }
        if (allowedSubjects.isNotEmpty() && allowedSubjects.none { it.equals(kategoriMapel.trim(), ignoreCase = true) }) {
            return "Pilih mata pelajaran sesuai keahlian pada Profil Tentor Anda."
        }
        if (jenjangPendidikan.trim() !in JENJANG_OPTIONS) {
            return "Pilih jenjang pendidikan: ${JENJANG_OPTIONS.joinToString(", ")}."
        }
        if (deskripsi.isNotBlank() && DESKRIPSI_FORBIDDEN_REGEX.containsMatchIn(deskripsi)) {
            return "Deskripsi materi tidak boleh mengandung simbol < > $ % #."
        }
        val sesi = jumlahSesiText.filter { it.isDigit() }.toIntOrNull()
        if (sesi == null || sesi !in MIN_SESI..MAX_SESI) {
            return "Jumlah sesi harus berupa angka bulat antara $MIN_SESI sampai $MAX_SESI."
        }
        val biaya = biayaText.filter { it.isDigit() }.toLongOrNull()
        if (biaya == null || biaya !in MIN_BIAYA..MAX_BIAYA) {
            return "Biaya program harus antara Rp 20.000 sampai Rp 10.000.000."
        }
        val minTotalBiaya = sesi.toLong() * MIN_BIAYA_PER_SESI
        if (biaya < minTotalBiaya) {
            return "Biaya minimal Rp ${formatThousands(MIN_BIAYA_PER_SESI.toString())} per pertemuan " +
                "(untuk $sesi pertemuan minimal Rp ${formatThousands(minTotalBiaya.toString())})."
        }
        return null
    }
}
