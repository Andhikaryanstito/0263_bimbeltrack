package com.example.a0263_bimbeltrack.domain.validator

import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import com.example.a0263_bimbeltrack.data.model.SlotTerisi
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * Validasi lokal masukan jadwal sesi di sisi Android sesuai SRS REQ-13, REQ-14, REQ-16.
 * Memastikan format tanggal/jam valid, durasi sesi minimal 30 menit dan maksimal 3 jam,
 * sesuai jadwal ketersediaan Tentor (bila tersedia), metode belajar sah, waktu mulai
 * di masa depan, dan tanggal maksimal 90 hari ke depan.
 */
object JadwalValidator {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val validMetode = setOf("Tatap Muka", "Online")
    const val MAX_BOOKING_DAYS_AHEAD = 90L
    const val MIN_DURATION_MINUTES = 30L
    const val MAX_DURATION_MINUTES = 180L

    val STATUS_OPTIONS = listOf("Menunggu", "Terjadwal", "Ditolak", "Dibatalkan", "Selesai")

    private fun dayOfWeekToIndonesian(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "Senin"
        DayOfWeek.TUESDAY -> "Selasa"
        DayOfWeek.WEDNESDAY -> "Rabu"
        DayOfWeek.THURSDAY -> "Kamis"
        DayOfWeek.FRIDAY -> "Jumat"
        DayOfWeek.SATURDAY -> "Sabtu"
        DayOfWeek.SUNDAY -> "Minggu"
    }

    // Validasi hari & rentang jam booking terhadap jadwal_ketersediaan Tentor (mendukung format baru & lama seed.js)
    fun validateAgainstAvailability(
        jadwalKetersediaan: String?,
        parsedDate: LocalDate,
        parsedStart: LocalTime,
        parsedEnd: LocalTime
    ): String? {
        if (jadwalKetersediaan.isNullOrBlank()) return null
        val avail = ProfilTentorValidator.parseAvailability(jadwalKetersediaan)
        if (avail.days.isEmpty()) return null

        val availStart = try {
            LocalTime.parse(avail.startTime.padStart(5, '0'), timeFormatter)
        } catch (_: DateTimeParseException) {
            return null
        }
        val availEnd = try {
            LocalTime.parse(avail.endTime.padStart(5, '0'), timeFormatter)
        } catch (_: DateTimeParseException) {
            return null
        }
        if (!availEnd.isAfter(availStart)) return null

        val dayName = dayOfWeekToIndonesian(parsedDate.dayOfWeek)
        if (dayName !in avail.days) {
            val orderedDays = ProfilTentorValidator.DAYS_OF_WEEK.filter { it in avail.days }.joinToString(", ")
            return "Tentor tidak tersedia pada hari $dayName. Pilih hari sesuai ketersediaan Tentor ($orderedDays)."
        }

        if (parsedStart.isBefore(availStart) || parsedEnd.isAfter(availEnd)) {
            return "Jam sesi harus berada dalam rentang ketersediaan Tentor (${avail.startTime} - ${avail.endTime} WIB)."
        }

        return null
    }

    // Menghitung sisa rentang jam tersedia (>= 30 menit) dari ketersediaan Tentor dikurangi slot yang sudah terisi
    fun computeAvailableRanges(
        jadwalKetersediaan: String?,
        tanggal: String,
        bookedSlots: List<SlotTerisi>
    ): List<Pair<String, String>> {
        if (jadwalKetersediaan.isNullOrBlank() || tanggal.isBlank()) return emptyList()
        val parsedDate = try {
            LocalDate.parse(tanggal.trim(), dateFormatter)
        } catch (_: DateTimeParseException) {
            return emptyList()
        }
        val avail = ProfilTentorValidator.parseAvailability(jadwalKetersediaan)
        if (avail.days.isEmpty()) return emptyList()

        val dayName = dayOfWeekToIndonesian(parsedDate.dayOfWeek)
        if (dayName !in avail.days) return emptyList()

        val availStart = try {
            LocalTime.parse(avail.startTime.padStart(5, '0'), timeFormatter)
        } catch (_: DateTimeParseException) {
            return emptyList()
        }
        val availEnd = try {
            LocalTime.parse(avail.endTime.padStart(5, '0'), timeFormatter)
        } catch (_: DateTimeParseException) {
            return emptyList()
        }
        if (!availEnd.isAfter(availStart)) return emptyList()

        val winStart = availStart.hour * 60 + availStart.minute
        val winEnd = availEnd.hour * 60 + availEnd.minute

        // Potong & gabungkan interval booking yang berada di dalam jendela ketersediaan Tentor
        val busyIntervals = bookedSlots.mapNotNull { slot ->
            val s = try { LocalTime.parse(slot.jamMulai.trim().take(5), timeFormatter) } catch (_: Exception) { return@mapNotNull null }
            val e = try { LocalTime.parse(slot.jamSelesai.trim().take(5), timeFormatter) } catch (_: Exception) { return@mapNotNull null }
            val startMin = (s.hour * 60 + s.minute).coerceIn(winStart, winEnd)
            val endMin = (e.hour * 60 + e.minute).coerceIn(winStart, winEnd)
            if (endMin > startMin) startMin to endMin else null
        }.sortedBy { it.first }

        val mergedBusy = mutableListOf<Pair<Int, Int>>()
        for (interval in busyIntervals) {
            if (mergedBusy.isEmpty() || interval.first > mergedBusy.last().second) {
                mergedBusy.add(interval)
            } else {
                val prev = mergedBusy.removeAt(mergedBusy.lastIndex)
                mergedBusy.add(prev.first to maxOf(prev.second, interval.second))
            }
        }

        val freeRanges = mutableListOf<Pair<String, String>>()
        var cursor = winStart
        for ((bStart, bEnd) in mergedBusy) {
            if (bStart - cursor >= MIN_DURATION_MINUTES) {
                freeRanges.add(formatMinutes(cursor) to formatMinutes(bStart))
            }
            cursor = maxOf(cursor, bEnd)
        }
        if (winEnd - cursor >= MIN_DURATION_MINUTES) {
            freeRanges.add(formatMinutes(cursor) to formatMinutes(winEnd))
        }
        return freeRanges
    }

    // Menghitung jam selesai otomatis dari jam mulai + durasi menit (null jika melewati 23:59)
    fun addMinutesToTime(startTime: String, minutesToAdd: Int): String? {
        val parsed = try {
            LocalTime.parse(startTime.trim().take(5), timeFormatter)
        } catch (_: DateTimeParseException) {
            return null
        }
        val total = parsed.hour * 60 + parsed.minute + minutesToAdd
        if (total > 23 * 60 + 59) return null
        return formatMinutes(total)
    }

    // Menghitung durasi dalam menit antara dua jam HH:MM (null jika format tidak valid)
    fun durationBetweenMinutes(startTime: String, endTime: String): Long? {
        return try {
            val s = LocalTime.parse(startTime.trim().take(5), timeFormatter)
            val e = LocalTime.parse(endTime.trim().take(5), timeFormatter)
            Duration.between(s, e).toMinutes()
        } catch (_: DateTimeParseException) {
            null
        }
    }

    private fun formatMinutes(totalMinutes: Int): String {
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return String.format("%02d:%02d", h, m)
    }

    // Mengembalikan nama hari Indonesia jika format tanggal valid
    fun getIndonesianDayName(tanggal: String): String? {
        return try {
            dayOfWeekToIndonesian(LocalDate.parse(tanggal.trim(), dateFormatter).dayOfWeek)
        } catch (_: DateTimeParseException) {
            null
        }
    }

    // Mengembalikan true bila tanggal termasuk hari ketersediaan Tentor (atau ketersediaan tak ter-parse)
    fun isDayAvailable(jadwalKetersediaan: String?, tanggal: String): Boolean {
        if (jadwalKetersediaan.isNullOrBlank() || tanggal.isBlank()) return true
        val parsedDate = try {
            LocalDate.parse(tanggal.trim(), dateFormatter)
        } catch (_: DateTimeParseException) {
            return true
        }
        val avail = ProfilTentorValidator.parseAvailability(jadwalKetersediaan)
        if (avail.days.isEmpty()) return true
        return dayOfWeekToIndonesian(parsedDate.dayOfWeek) in avail.days
    }

    fun validate(
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String,
        now: LocalDateTime = LocalDateTime.now(),
        jadwalKetersediaan: String? = null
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

        val durationMinutes = Duration.between(parsedStart, parsedEnd).toMinutes()
        if (durationMinutes < MIN_DURATION_MINUTES) {
            return "Durasi sesi minimal $MIN_DURATION_MINUTES menit."
        }
        if (durationMinutes > MAX_DURATION_MINUTES) {
            return "Durasi sesi maksimal ${MAX_DURATION_MINUTES / 60} jam (${MAX_DURATION_MINUTES} menit)."
        }
        if (durationMinutes % 30L != 0L) {
            return "Durasi sesi harus kelipatan 30 menit (30, 60, 90, 120, 150, atau 180 menit)."
        }

        val startDateTime = LocalDateTime.of(parsedDate, parsedStart)
        if (!startDateTime.isAfter(now)) {
            return "Waktu mulai jadwal harus berada di masa depan."
        }

        val availabilityError = validateAgainstAvailability(
            jadwalKetersediaan = jadwalKetersediaan,
            parsedDate = parsedDate,
            parsedStart = parsedStart,
            parsedEnd = parsedEnd
        )
        if (availabilityError != null) {
            return availabilityError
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
