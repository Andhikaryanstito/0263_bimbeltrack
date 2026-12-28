package com.example.a0263_bimbeltrack.domain.validator

import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

// Hasil parsing kolom jadwal_ketersediaan teks menjadi pilihan Chips Hari + Jam Mulai/Selesai
data class ParsedAvailability(
    val days: Set<String> = emptySet(),
    val startTime: String = "15:00",
    val endTime: String = "17:00"
)

// Aturan linearitas Gelar Akademik <-> Mapel, format string eksisting (zero schema change), dan validasi Profil Tentor
object ProfilTentorValidator {
    private val GELAR_REGEX = Regex("^[A-Za-z., ]+$")
    private val CUSTOM_MAPEL_REGEX = Regex("^[A-Za-z ]+$")
    private val TELEPON_REGEX = Regex("^(08|62)[0-9]{8,13}$")
    private val TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm")
    private val TIME_PAIR_REGEX = Regex("(\\d{2}[:.]\\d{2})\\s*-\\s*(\\d{2}[:.]\\d{2})")

    const val LAINNYA_OPTION = "Lainnya"

    val GELAR_PRESETS = listOf(
        "S.Pd.",
        "M.Pd.",
        "S.Si.",
        "M.Si.",
        "M.Sc.",
        "S.Kom.",
        "M.Kom.",
        "S.T.",
        "S.E.",
        "S.S.",
        "Dr.",
        LAINNYA_OPTION
    )

    val DAYS_OF_WEEK = listOf(
        "Senin",
        "Selasa",
        "Rabu",
        "Kamis",
        "Jumat",
        "Sabtu",
        "Minggu"
    )

    val ALL_SUBJECTS = listOf(
        "Tematik SD",
        "Matematika",
        "IPA",
        "IPS",
        "Fisika",
        "Kimia",
        "Biologi",
        "B. Indonesia",
        "B. Inggris",
        "Sejarah",
        "Sosiologi",
        "Ekonomi",
        "Akuntansi",
        "Informatika/TIK",
        "Algoritma & Pemrograman"
    )

    // Mengembalikan daftar mata pelajaran yang linear dengan rumpun gelar akademik terpilih
    fun getAllowedSubjects(gelar: String): List<String> {
        return when (gelar.trim()) {
            "S.Pd.", "M.Pd." -> listOf(
                "Tematik SD",
                "Matematika",
                "IPA",
                "IPS",
                "Fisika",
                "Kimia",
                "Biologi",
                "B. Indonesia",
                "B. Inggris",
                "Sejarah",
                "Sosiologi",
                "Ekonomi",
                "Informatika/TIK"
            )
            "S.Kom.", "M.Kom." -> listOf(
                "Informatika/TIK",
                "Algoritma & Pemrograman",
                "Matematika"
            )
            "S.Si.", "M.Si.", "M.Sc." -> listOf(
                "Matematika",
                "Fisika",
                "Kimia",
                "Biologi",
                "IPA"
            )
            "S.T." -> listOf(
                "Matematika",
                "Fisika",
                "Kimia",
                "Informatika/TIK"
            )
            "S.E." -> listOf(
                "Ekonomi",
                "Akuntansi",
                "Matematika"
            )
            "S.S." -> listOf(
                "B. Indonesia",
                "B. Inggris",
                "Sejarah",
                "Sosiologi"
            )
            else -> ALL_SUBJECTS
        }
    }

    // Format pilihan hari dan jam menjadi string standar untuk disimpan di kolom teks eksisting
    fun formatAvailability(days: Set<String>, startTime: String, endTime: String): String {
        val orderedDays = DAYS_OF_WEEK.filter { it in days }
        return "${orderedDays.joinToString(", ")} | ${startTime.trim()} - ${endTime.trim()} WIB"
    }

    // Parse string ketersediaan kembali ke Chips Hari + Jam (mendukung format baru & format lama seed.js)
    fun parseAvailability(raw: String): ParsedAvailability {
        if (raw.isBlank()) return ParsedAvailability()

        val selectedDays = mutableSetOf<String>()
        val rangeRegex = Regex("(Senin|Selasa|Rabu|Kamis|Jumat|Sabtu|Minggu)\\s*-\\s*(Senin|Selasa|Rabu|Kamis|Jumat|Sabtu|Minggu)", RegexOption.IGNORE_CASE)
        val rangeMatch = rangeRegex.find(raw)
        if (rangeMatch != null) {
            val startIdx = DAYS_OF_WEEK.indexOfFirst { it.equals(rangeMatch.groupValues[1], ignoreCase = true) }
            val endIdx = DAYS_OF_WEEK.indexOfFirst { it.equals(rangeMatch.groupValues[2], ignoreCase = true) }
            if (startIdx != -1 && endIdx != -1 && startIdx <= endIdx) {
                for (i in startIdx..endIdx) {
                    selectedDays.add(DAYS_OF_WEEK[i])
                }
            }
        }
        for (day in DAYS_OF_WEEK) {
            if (raw.contains(day, ignoreCase = true)) {
                selectedDays.add(day)
            }
        }

        val timeMatch = TIME_PAIR_REGEX.find(raw)
        val start = timeMatch?.groupValues?.get(1)?.replace('.', ':') ?: "15:00"
        val end = timeMatch?.groupValues?.get(2)?.replace('.', ':') ?: "17:00"

        return ParsedAvailability(days = selectedDays, startTime = start, endTime = end)
    }

    // Parse string keahlian_mapel kembali ke daftar mapel (aman untuk "Algoritma & Pemrograman" dan format lama "Matematika & Fisika")
    fun parseSubjects(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        val commaParts = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val result = mutableListOf<String>()
        for (part in commaParts) {
            if (part.equals("Algoritma & Pemrograman", ignoreCase = true)) {
                result.add("Algoritma & Pemrograman")
            } else if (part.contains(" & ")) {
                part.split(" & ").map { it.trim() }.filter { it.isNotEmpty() }.forEach { result.add(it) }
            } else {
                result.add(part)
            }
        }
        return result.distinct().take(5)
    }

    fun formatSubjects(subjects: List<String>): String =
        subjects.map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(", ")

    fun validateGelar(rawGelar: String): String? {
        val gelar = rawGelar.trim()
        if (gelar.isEmpty()) return "Gelar akademik wajib dipilih atau diisi."
        if (gelar.length !in 2..40 || gelar.contains("..") || !GELAR_REGEX.matches(gelar)) {
            return "Gelar akademik hanya boleh berisi huruf, titik, koma, dan spasi (2-40 karakter)."
        }
        if (gelar.count { it in 'A'..'Z' || it in 'a'..'z' } < 2) {
            return "Gelar akademik wajib mengandung minimal 2 huruf."
        }
        return null
    }

    fun validateCustomSubject(rawSubject: String): String? {
        val subject = rawSubject.trim()
        if (subject.length !in 3..30 || !CUSTOM_MAPEL_REGEX.matches(subject)) {
            return "Mata pelajaran tambahan hanya boleh berisi huruf dan spasi (3-30 karakter)."
        }
        return null
    }

    fun validateSubjects(subjects: List<String>): String? {
        val cleaned = subjects.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (cleaned.isEmpty()) return "Pilih minimal 1 keahlian mata pelajaran."
        if (cleaned.size > 5) return "Maksimal 5 keahlian mata pelajaran."
        val formatted = formatSubjects(cleaned)
        if (formatted.length > 100) {
            return "Gabungan nama keahlian mata pelajaran terlalu panjang (maks. 100 karakter)."
        }
        return null
    }

    fun validateAvailability(days: Set<String>, startTime: String, endTime: String): String? {
        if (days.isEmpty()) {
            return "Pilih minimal 1 hari ketersediaan mengajar."
        }
        val parsedStart = try {
            LocalTime.parse(startTime.trim(), TIME_FORMATTER)
        } catch (_: DateTimeParseException) {
            return "Pilih jam mulai ketersediaan yang valid."
        }
        val parsedEnd = try {
            LocalTime.parse(endTime.trim(), TIME_FORMATTER)
        } catch (_: DateTimeParseException) {
            return "Pilih jam selesai ketersediaan yang valid."
        }
        val startMinutes = parsedStart.hour * 60 + parsedStart.minute
        val endMinutes = parsedEnd.hour * 60 + parsedEnd.minute
        if (endMinutes - startMinutes < 60) {
            return "Jam selesai harus lebih besar dari jam mulai minimal 1 jam."
        }
        return null
    }

    fun validateTelepon(rawTelepon: String): String? {
        val phone = rawTelepon.trim()
        if (phone.isEmpty()) return "Nomor telepon / WhatsApp wajib diisi."
        if (!TELEPON_REGEX.matches(phone)) {
            return "Nomor telepon/WA harus 10-15 digit angka dan diawali 08 atau 62."
        }
        return null
    }

    fun validateFormattedAll(
        gelarAkademik: String,
        keahlianMapel: String,
        jadwalKetersediaan: String,
        kontakTelepon: String
    ): String? {
        validateGelar(gelarAkademik)?.let { return it }
        val subjects = parseSubjects(keahlianMapel)
        validateSubjects(subjects)?.let { return it }
        val parsedAvail = parseAvailability(jadwalKetersediaan)
        validateAvailability(parsedAvail.days, parsedAvail.startTime, parsedAvail.endTime)?.let { return it }
        validateTelepon(kontakTelepon)?.let { return it }
        return null
    }
}
