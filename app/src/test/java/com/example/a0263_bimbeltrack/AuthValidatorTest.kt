package com.example.a0263_bimbeltrack

import com.example.a0263_bimbeltrack.domain.validator.AuthValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun emailValid_normalizesLowercase() {
        assertEquals("siswa1@bimbeltrack.test", AuthValidator.normalizeEmail("  Siswa1@BimbelTrack.TEST "))
        assertNull(AuthValidator.validateEmail("  Siswa1@BimbelTrack.TEST "))
    }

    @Test
    fun emailInvalid_rejectsBadFormats() {
        assertNotNull(AuthValidator.validateEmail("budi..santoso@mail.com"))
        assertNotNull(AuthValidator.validateEmail("budi santoso@mail.com"))
        assertNotNull(AuthValidator.validateEmail("budi#1@mail.com"))
        assertNotNull(AuthValidator.validateEmail("budi@mail.com;DROP"))
        assertNotNull(AuthValidator.validateEmail(".budi@mail.com"))
    }

    @Test
    fun namaValid_formatsTitleCase() {
        assertNull(AuthValidator.validateNama("andhika ryan stito"))
        assertEquals("Andhika Ryan Stito", AuthValidator.normalizeNamaTitleCase("  andhika ryan stito "))
        assertEquals("M. Fikri O'Brien", AuthValidator.normalizeNamaTitleCase("m. fikri o'brien"))
    }

    @Test
    fun namaInvalid_rejectsDigitsSymbolsOrShort() {
        assertNotNull(AuthValidator.validateNama("Ab"))
        assertNotNull(AuthValidator.validateNama("Budi 123"))
        assertNotNull(AuthValidator.validateNama("Budi  Santoso"))
        assertNotNull(AuthValidator.validateNama("Budi@Santoso"))
    }

    @Test
    fun passwordRegister_enforcesComplexity() {
        assertNull(AuthValidator.validatePasswordRegister("Bimbel123"))
        assertNotNull(AuthValidator.validatePasswordRegister("bimbel123"))
        assertNotNull(AuthValidator.validatePasswordRegister("BIMBEL123"))
        assertNotNull(AuthValidator.validatePasswordRegister("Bimbelabc"))
        assertNotNull(AuthValidator.validatePasswordRegister("Bimb1"))
        assertNotNull(AuthValidator.validatePasswordRegister("Bimbel 123"))
    }

    @Test
    fun confirmPassword_mustMatch() {
        assertNull(AuthValidator.validateConfirmPassword("Bimbel123", "Bimbel123"))
        assertNotNull(AuthValidator.validateConfirmPassword("Bimbel123", "Bimbel124"))
    }
}
