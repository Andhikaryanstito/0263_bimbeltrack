package com.example.a0263_bimbeltrack.domain.validator

import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * Validasi lokal masukan jadwal sesi di sisi Android sesuai SRS REQ-13, REQ-14, REQ-16.
 * Memastikan format tanggal/jam valid, jam selesai > jam mulai pada tanggal yang sama,
 * metode belajar sah, waktu mulai di masa depan, dan tanggal maksimal 90 hari ke depan.
 */
object JadwalValidator {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val validMetode = setOf("Tatap Muka", "Online")
    const val MAX_BOOKING_DAYS_AHEAD = 90L

    val STATUS_OPTIONS = listOf("Menunggu", "Terjadwal", "Ditolak", "Dibatalkan", "Selesai")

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

        if (parsedDate.isBefore(now.toLocalDate())) {
            return "Tanggal jadwal tidak boleh di masa lampau."
        }

        if (parsedDate.isAfter(now.toLocalDate().plusDays(MAX_BOOKING_DAYS_AHEAD))) {
            return "Tanggal jadwal maksimal $MAX_BOOKING_DAYS_AHEAD hari ke depan."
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

    // Mengurutkan jadwal: Menunggu aktif teratas, lalu Terjadwal terdekat, lalu riwayat/status final
    fun sortPrioritas(list: List<JadwalSesi>): List<JadwalSesi> {
        return list.sortedWith(
            compareBy<JadwalSesi> {
                when {
                    it.statusSesi == "Menunggu" && !it.isExpired -> 0
                    it.statusSesi == "Terjadwal" -> 1
                    else -> 2
                }
            }.thenBy { it.tanggal }.thenBy { it.jamMulai }
        )
    }
}
