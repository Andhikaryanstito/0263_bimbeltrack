package com.example.a0263_bimbeltrack

import com.example.a0263_bimbeltrack.domain.validator.ProgramValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ProgramValidatorTest {

    @Test
    fun formatThousands_addsIndonesianDots() {
        assertEquals("150.000", ProgramValidator.formatThousands("150000"))
        assertEquals("10.000.000", ProgramValidator.formatThousands("10000000"))
        assertEquals("75.000", ProgramValidator.formatThousands("Rp 75.000"))
    }

    @Test
    fun validateProgram_acceptsValidInputAndNormalizesTitle() {
        val err = ProgramValidator.validate(
            namaProgram = "matematika intensif SMA",
            kategoriMapel = "Matematika",
            jenjangPendidikan = "SMA",
            deskripsi = "Fokus ujian sekolah",
            jumlahSesiText = "12",
            biayaText = "750000",
            allowedSubjects = listOf("Matematika", "Fisika")
        )
        assertNull(err)
        assertEquals("Matematika Intensif SMA", ProgramValidator.normalizeTitleCase("matematika intensif SMA"))
    }

    @Test
    fun validateProgram_rejectsInvalidPriceSessionsAndMapel() {
        // Harga per pertemuan < Rp 20.000 ditolak (contoh 10 pertemuan seharga Rp 10.000 = Rp 1.000/pertemuan)
        assertNotNull(
            ProgramValidator.validate("Matematika Dasar", "Matematika", "SMA", "", "10", "10000")
        )
        // Harga per pertemuan tepat Rp 20.000 diterima (contoh 10 pertemuan seharga Rp 200.000)
        assertNull(
            ProgramValidator.validate("Matematika Dasar", "Matematika", "SMA", "", "10", "200000")
        )
        // Harga di bawah Rp 20.000 ditolak validasi aplikasi
        assertNotNull(
            ProgramValidator.validate("Matematika Dasar", "Matematika", "SMA", "", "1", "15000")
        )
        // Harga di atas Rp 10.000.000 ditolak
        assertNotNull(
            ProgramValidator.validate("Matematika Dasar", "Matematika", "SMA", "", "10", "20000000")
        )
        // Jumlah sesi > 100 ditolak
        assertNotNull(
            ProgramValidator.validate("Matematika Dasar", "Matematika", "SMA", "", "101", "100000")
        )
        // Mapel di luar profil tentor ditolak
        assertNotNull(
            ProgramValidator.validate(
                "Biologi Dasar",
                "Biologi",
                "SMA",
                "",
                "10",
                "100000",
                allowedSubjects = listOf("Matematika")
            )
        )
    }
}
