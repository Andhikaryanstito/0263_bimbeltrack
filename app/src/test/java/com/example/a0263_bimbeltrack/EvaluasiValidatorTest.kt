package com.example.a0263_bimbeltrack

import com.example.a0263_bimbeltrack.domain.validator.EvaluasiValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Pengujian otomatis aturan kesesuaian kehadiran dan nilai latihan (SRS REQ-17)
class EvaluasiValidatorTest {

    @Test
    fun hadirDenganNilaiValid_diterima() {
        val result = EvaluasiValidator.validate("Hadir", "85")
        assertNull(result.errorMessage)
        assertEquals(85, result.normalizedNilai)
    }

    @Test
    fun hadirTanpaNilai_ditolak() {
        val result = EvaluasiValidator.validate("Hadir", "")
        assertNotNull(result.errorMessage)
    }

    @Test
    fun hadirNilaiDiLuarRentang_ditolak() {
        val result = EvaluasiValidator.validate("Hadir", "105")
        assertNotNull(result.errorMessage)
    }

    @Test
    fun izinDanAlpa_otomatisMenjadiNull() {
        val izinResult = EvaluasiValidator.validate("Izin", "90")
        assertNull(izinResult.errorMessage)
        assertNull(izinResult.normalizedNilai)

        val alpaResult = EvaluasiValidator.validate("Alpa", "70")
        assertNull(alpaResult.errorMessage)
        assertNull(alpaResult.normalizedNilai)
    }

    @Test
    fun statusKehadiranTidakValid_ditolak() {
        val result = EvaluasiValidator.validate("Sakit", "")
        assertNotNull(result.errorMessage)
    }

    @Test
    fun catatanDenganSimbolIlegalAtauEmoji_ditolak() {
        assertNotNull(EvaluasiValidator.validate("Hadir", "85", "Bagus <script>").errorMessage)
        assertNotNull(EvaluasiValidator.validate("Hadir", "85", "Mantap 😀").errorMessage)
        assertNull(EvaluasiValidator.validate("Hadir", "85", "Bagus sekali, tingkatkan latihan soal!").errorMessage)
    }

    @Test
    fun nilaiMengandungNonDigit_ditolak() {
        assertNotNull(EvaluasiValidator.validate("Hadir", "-10").errorMessage)
        assertNotNull(EvaluasiValidator.validate("Hadir", "85.5").errorMessage)
    }
}
