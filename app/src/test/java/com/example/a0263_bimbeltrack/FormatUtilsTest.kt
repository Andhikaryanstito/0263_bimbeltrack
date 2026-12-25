package com.example.a0263_bimbeltrack

import com.example.a0263_bimbeltrack.ui.components.formatRupiah
import org.junit.Assert.assertEquals
import org.junit.Test

// Pengujian otomatis pemformatan mata uang Rupiah pada kartu program
class FormatUtilsTest {

    @Test
    fun formatRatusanRibu_sesuaiFormatIndonesia() {
        assertEquals("Rp 150.000", formatRupiah(150000.0))
    }

    @Test
    fun formatGratisNolRupiah_benar() {
        assertEquals("Rp 0", formatRupiah(0.0))
    }

    @Test
    fun formatJutaan_pakaiPemisahTitik() {
        assertEquals("Rp 1.250.000", formatRupiah(1250000.0))
    }
}
