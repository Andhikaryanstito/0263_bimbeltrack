package com.example.a0263_bimbeltrack

import com.example.a0263_bimbeltrack.domain.validator.ProfilTentorValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfilTentorValidatorTest {

    @Test
    fun linearity_filtersAllowedSubjectsByDegree() {
        val skom = ProfilTentorValidator.getAllowedSubjects("S.Kom.")
        assertTrue("Informatika/TIK" in skom)
        assertTrue("Biologi" !in skom)

        val se = ProfilTentorValidator.getAllowedSubjects("S.E.")
        assertTrue("Akuntansi" in se)
        assertTrue("Fisika" !in se)
    }

    @Test
    fun parseLegacySeedAvailability_extractsDaysAndTime() {
        val parsed = ProfilTentorValidator.parseAvailability("Senin - Jumat, 15:00 - 20:00 WIB")
        assertEquals(setOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat"), parsed.days)
        assertEquals("15:00", parsed.startTime)
        assertEquals("20:00", parsed.endTime)
    }

    @Test
    fun parseLegacySubjects_keepsAlgoritmaIntact() {
        assertEquals(
            listOf("Matematika", "Fisika"),
            ProfilTentorValidator.parseSubjects("Matematika & Fisika")
        )
        assertEquals(
            listOf("Algoritma & Pemrograman", "Matematika"),
            ProfilTentorValidator.parseSubjects("Algoritma & Pemrograman, Matematika")
        )
    }

    @Test
    fun availabilityValidation_requiresAtLeastOneHour() {
        assertNull(ProfilTentorValidator.validateAvailability(setOf("Senin"), "15:00", "16:00"))
        assertNotNull(ProfilTentorValidator.validateAvailability(setOf("Senin"), "15:00", "15:30"))
        assertNotNull(ProfilTentorValidator.validateAvailability(emptySet(), "15:00", "17:00"))
    }

    @Test
    fun teleponValidation_enforcesIndonesiaPrefixAndDigits() {
        assertNull(ProfilTentorValidator.validateTelepon("081234567890"))
        assertNull(ProfilTentorValidator.validateTelepon("6281234567890"))
        assertNotNull(ProfilTentorValidator.validateTelepon("02112345678"))
        assertNotNull(ProfilTentorValidator.validateTelepon("08123-456789"))
        assertNotNull(ProfilTentorValidator.validateTelepon("08123"))
    }
}
