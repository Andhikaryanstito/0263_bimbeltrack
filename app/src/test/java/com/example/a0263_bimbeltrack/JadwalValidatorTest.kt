package com.example.a0263_bimbeltrack

import com.example.a0263_bimbeltrack.domain.validator.JadwalValidator
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

// Pengujian otomatis aturan validasi lokal jadwal sesi (SRS REQ-22)
class JadwalValidatorTest {

    private val fixedNow = LocalDateTime.of(2026, 12, 25, 10, 0)

    @Test
    fun jadwalValid_mengembalikanNull() {
        val error = JadwalValidator.validate(
            tanggal = "2026-12-26",
            jamMulai = "15:00",
            jamSelesai = "16:30",
            metodeBelajar = "Online",
            now = fixedNow
        )
        assertNull(error)
    }

    @Test
    fun jamSelesaiTidakLebihBesarDariJamMulai_ditolak() {
        val error = JadwalValidator.validate(
            tanggal = "2026-12-26",
            jamMulai = "16:00",
            jamSelesai = "15:00",
            metodeBelajar = "Tatap Muka",
            now = fixedNow
        )
        assertNotNull(error)
    }

    @Test
    fun waktuMulaiDiMasaLalu_ditolak() {
        val error = JadwalValidator.validate(
            tanggal = "2026-12-25",
            jamMulai = "09:00",
            jamSelesai = "10:30",
            metodeBelajar = "Online",
            now = fixedNow
        )
        assertNotNull(error)
    }

    @Test
    fun metodeBelajarTidakValid_ditolak() {
        val error = JadwalValidator.validate(
            tanggal = "2026-12-26",
            jamMulai = "15:00",
            jamSelesai = "16:00",
            metodeBelajar = "Zoom",
            now = fixedNow
        )
        assertNotNull(error)
    }

    @Test
    fun formatTanggalSalah_ditolak() {
        val error = JadwalValidator.validate(
            tanggal = "26-12-2026",
            jamMulai = "15:00",
            jamSelesai = "16:00",
            metodeBelajar = "Online",
            now = fixedNow
        )
        assertNotNull(error)
    }

    @Test
    fun tanggalLebihDari90Hari_ditolak() {
        val error = JadwalValidator.validate(
            tanggal = "2027-04-01",
            jamMulai = "15:00",
            jamSelesai = "16:00",
            metodeBelajar = "Online",
            now = fixedNow
        )
        assertNotNull(error)
    }

    @Test
    fun sortPrioritas_menungguAktifDiAtas() {
        val list = listOf(
            com.example.a0263_bimbeltrack.data.model.JadwalSesi(id = 1, tanggal = "2026-12-24", jamMulai = "10:00", statusSesi = "Selesai"),
            com.example.a0263_bimbeltrack.data.model.JadwalSesi(id = 2, tanggal = "2026-12-27", jamMulai = "15:00", statusSesi = "Terjadwal"),
            com.example.a0263_bimbeltrack.data.model.JadwalSesi(id = 3, tanggal = "2026-12-28", jamMulai = "09:00", statusSesi = "Menunggu", isExpired = false)
        )
        val sorted = JadwalValidator.sortPrioritas(list)
        org.junit.Assert.assertEquals(listOf(3, 2, 1), sorted.map { it.id })
    }
}
