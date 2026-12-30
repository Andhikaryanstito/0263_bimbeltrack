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
    fun durasiKurangDari30Menit_ditolak() {
        val error = JadwalValidator.validate(
            tanggal = "2026-12-26",
            jamMulai = "15:00",
            jamSelesai = "15:15",
            metodeBelajar = "Online",
            now = fixedNow
        )
        assertNotNull(error)
    }

    @Test
    fun durasiTepat30Menit_diterima() {
        val error = JadwalValidator.validate(
            tanggal = "2026-12-26",
            jamMulai = "15:00",
            jamSelesai = "15:30",
            metodeBelajar = "Online",
            now = fixedNow
        )
        assertNull(error)
    }

    @Test
    fun durasiLebihDari3Jam_ditolak() {
        val error = JadwalValidator.validate(
            tanggal = "2026-12-26",
            jamMulai = "13:00",
            jamSelesai = "16:30",
            metodeBelajar = "Tatap Muka",
            now = fixedNow
        )
        assertNotNull(error)
    }

    @Test
    fun durasiTepat3Jam_diterima() {
        val error = JadwalValidator.validate(
            tanggal = "2026-12-26",
            jamMulai = "13:00",
            jamSelesai = "16:00",
            metodeBelajar = "Tatap Muka",
            now = fixedNow
        )
        assertNull(error)
    }

    @Test
    fun bookingDiLuarHariKetersediaan_ditolak() {
        // 2026-12-27 adalah hari Minggu
        val error = JadwalValidator.validate(
            tanggal = "2026-12-27",
            jamMulai = "16:00",
            jamSelesai = "17:00",
            metodeBelajar = "Online",
            now = fixedNow,
            jadwalKetersediaan = "Senin - Jumat, 15:00 - 20:00 WIB"
        )
        assertNotNull(error)
    }

    @Test
    fun bookingMelebihiJamKetersediaan_ditolak() {
        // 2026-12-28 adalah hari Senin; tentor hanya 16:00 - 17:30 WIB
        val error = JadwalValidator.validate(
            tanggal = "2026-12-28",
            jamMulai = "16:00",
            jamSelesai = "19:00",
            metodeBelajar = "Online",
            now = fixedNow,
            jadwalKetersediaan = "Senin, Rabu | 16:00 - 17:30 WIB"
        )
        assertNotNull(error)
    }

    @Test
    fun bookingDalamRentangKetersediaan_diterima() {
        // 2026-12-28 adalah hari Senin; tentor buka 16:00 - 17:30 WIB
        val error = JadwalValidator.validate(
            tanggal = "2026-12-28",
            jamMulai = "16:00",
            jamSelesai = "17:30",
            metodeBelajar = "Online",
            now = fixedNow,
            jadwalKetersediaan = "Senin, Rabu | 16:00 - 17:30 WIB"
        )
        assertNull(error)
    }

    @Test
    fun computeAvailableRanges_memotongSlotTerisiDanMenyaringCelahKecil() {
        // Senin 2026-12-28, Tentor buka 12:00-20:00; slot 13:00-14:00 terisi & 19:45-20:00 hanya 15 menit (diabaikan)
        val slots = listOf(
            com.example.a0263_bimbeltrack.data.model.SlotTerisi("13:00", "14:00", "Terjadwal"),
            com.example.a0263_bimbeltrack.data.model.SlotTerisi("19:45", "20:00", "Menunggu")
        )
        val free = JadwalValidator.computeAvailableRanges(
            jadwalKetersediaan = "Senin, Selasa | 12:00 - 20:00 WIB",
            tanggal = "2026-12-28",
            bookedSlots = slots
        )
        org.junit.Assert.assertEquals(
            listOf("12:00" to "13:00", "14:00" to "19:45"),
            free
        )
    }

    @Test
    fun computeAvailableRanges_hariTidakTersedia_kosong() {
        // 2026-12-27 adalah hari Minggu
        val free = JadwalValidator.computeAvailableRanges(
            jadwalKetersediaan = "Senin, Selasa | 12:00 - 20:00 WIB",
            tanggal = "2026-12-27",
            bookedSlots = emptyList()
        )
        org.junit.Assert.assertTrue(free.isEmpty())
    }

    @Test
    fun durasiBukanKelipatan30Menit_ditolak() {
        val error = JadwalValidator.validate(
            tanggal = "2026-12-26",
            jamMulai = "12:00",
            jamSelesai = "12:32",
            metodeBelajar = "Online",
            now = fixedNow
        )
        assertNotNull(error)
    }

    @Test
    fun addMinutesToTime_menghitungJamSelesaiDenganBenar() {
        org.junit.Assert.assertEquals("13:00", JadwalValidator.addMinutesToTime("12:00", 60))
        org.junit.Assert.assertEquals("13:30", JadwalValidator.addMinutesToTime("12:00", 90))
        assertNull(JadwalValidator.addMinutesToTime("23:00", 90))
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
