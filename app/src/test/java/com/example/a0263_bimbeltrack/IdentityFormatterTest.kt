package com.example.a0263_bimbeltrack

import com.example.a0263_bimbeltrack.domain.util.IdentityFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class IdentityFormatterTest {

    @Test
    fun formatCodes_padsFourDigits() {
        assertEquals("SIS-0001", IdentityFormatter.formatUserCode(1, "siswa"))
        assertEquals("TNT-0042", IdentityFormatter.formatUserCode(42, "tentor"))
        assertEquals("SIS-1234", IdentityFormatter.formatSiswaCode(1234))
        assertEquals("TNT-0007", IdentityFormatter.formatTentorCode(7))
    }
}
