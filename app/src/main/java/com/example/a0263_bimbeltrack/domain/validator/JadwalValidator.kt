package com.example.a0263_bimbeltrack.domain.validator

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * Validasi lokal masukan jadwal sesi di sisi Android sebelum dikirim ke REST API (SRS REQ-22 & Bab 5.2).
 * Memastikan format tanggal/jam valid, jam selesai > jam mulai pada tanggal yang sama,
 * metode belajar sah, dan waktu mulai berada di masa depan.
 */
object JadwalValidator {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val validMetode = setOf("Tatap Muka", "Online")

    fun validate(
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String,
        now: LocalDateTime = LocalDateTime.now()
    ): String? {
        val tgl = tanggal.trim()
        val mulai = jamMulai.trim()
        val selesai = jamSelesai.trim()

        if (tgl.isEmpty() || mulai.isEmpty() || selesai.isEmpty() || metodeBelajar.isBlank()) {
            return "Tanggal, jam mulai, jam selesai, dan metode belajar wajib diisi."
        }

        if (metodeBelajar !in validMetode) {
            return "Metode belajar harus berupa 'Tatap Muka' atau 'Online'."
        }

        val parsedDate = try {
            LocalDate.parse(tgl, dateFormatter)
        } catch (_: DateTimeParseException) {
            return "Format tanggal harus YYYY-MM-DD (contoh: 2026-12-25)."
        }

        val parsedStart = try {
            LocalTime.parse(mulai, timeFormatter)
        } catch (_: DateTimeParseException) {
            return "Format jam mulai harus HH:MM (contoh: 15:00)."
        }

        val parsedEnd = try {
            LocalTime.parse(selesai, timeFormatter)
        } catch (_: DateTimeParseException) {
            return "Format jam selesai harus HH:MM (contoh: 16:30)."
        }

        if (!parsedEnd.isAfter(parsedStart)) {
            return "Jam selesai harus lebih besar dari jam mulai pada tanggal yang sama."
        }

        val startDateTime = LocalDateTime.of(parsedDate, parsedStart)
        if (!startDateTime.isAfter(now)) {
            return "Waktu mulai jadwal harus berada di masa depan."
        }

        return null
    }
}
