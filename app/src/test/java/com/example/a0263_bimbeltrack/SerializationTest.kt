package com.example.a0263_bimbeltrack

import com.example.a0263_bimbeltrack.data.model.ApiResponse
import com.example.a0263_bimbeltrack.data.model.ProgramBimbel
import com.example.a0263_bimbeltrack.data.remote.appJson
import com.example.a0263_bimbeltrack.data.remote.parseApiErrorMessage
import kotlinx.serialization.json.JsonElement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SerializationTest {

    @Test
    fun decodeProgramBimbel_acceptsQuotedNumericBiaya() {
        val raw = """
            {
              "status": "success",
              "message": "Berhasil",
              "data": [
                {
                  "id": 1,
                  "tentor_id": 2,
                  "nama_program": "Fisika Kuantum Dasar",
                  "kategori_mapel": "Fisika",
                  "jenjang_pendidikan": "SMA",
                  "jumlah_sesi": 12,
                  "biaya": "750000.00",
                  "unknown_field": "ignored"
                }
              ]
            }
        """.trimIndent()

        val parsed = appJson.decodeFromString<ApiResponse<List<ProgramBimbel>>>(raw)
        assertEquals("success", parsed.status)
        assertEquals(1, parsed.data?.size)
        assertEquals(750000.0, parsed.data?.first()?.biaya ?: 0.0, 0.001)
        assertEquals("Fisika Kuantum Dasar", parsed.data?.first()?.namaProgram)
    }

    @Test
    fun decodeProgramBimbel_acceptsJsonNumberBiaya() {
        val raw = """
            {
              "status": "success",
              "data": [
                {
                  "id": 2,
                  "tentor_id": 2,
                  "nama_program": "Kalkulus Lanjut",
                  "kategori_mapel": "Matematika",
                  "jenjang_pendidikan": "SMA",
                  "jumlah_sesi": 10,
                  "biaya": 140000
                }
              ]
            }
        """.trimIndent()

        val parsed = appJson.decodeFromString<ApiResponse<List<ProgramBimbel>>>(raw)
        assertEquals(140000.0, parsed.data?.first()?.biaya ?: 0.0, 0.001)
    }

    @Test
    fun decodeApiResponse_handlesMissingData() {
        val raw = """{"status": "success", "message": "Logout berhasil"}"""
        val parsed = appJson.decodeFromString<ApiResponse<JsonElement?>>(raw)
        assertEquals("success", parsed.status)
        assertEquals("Logout berhasil", parsed.message)
        assertNull(parsed.data)
    }

    @Test
    fun parseApiErrorMessage_extractsMessageAndFallsBackOnInvalidJson() {
        assertEquals(
            "Jadwal bentrok",
            parseApiErrorMessage("""{"status":"error","message":"Jadwal bentrok"}""", "Fallback")
        )
        assertEquals(
            "Fallback",
            parseApiErrorMessage("<html>500 Error</html>", "Fallback")
        )
        assertEquals(
            "Fallback",
            parseApiErrorMessage(null, "Fallback")
        )
    }
}
