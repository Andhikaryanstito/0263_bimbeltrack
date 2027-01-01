package com.example.a0263_bimbeltrack.data.remote

import com.example.a0263_bimbeltrack.data.model.ApiResponse
import com.example.a0263_bimbeltrack.data.model.AuthResponse
import com.example.a0263_bimbeltrack.data.model.CatatanEvaluasi
import com.example.a0263_bimbeltrack.data.model.CreateEvaluasiRequest
import com.example.a0263_bimbeltrack.data.model.CreateJadwalRequest
import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import com.example.a0263_bimbeltrack.data.model.LaporanSiswaData
import com.example.a0263_bimbeltrack.data.model.LaporanTentorData
import com.example.a0263_bimbeltrack.data.model.LoginRequest
import com.example.a0263_bimbeltrack.data.model.ProfilTentor
import com.example.a0263_bimbeltrack.data.model.ProfilTentorRequest
import com.example.a0263_bimbeltrack.data.model.ProgramBimbel
import com.example.a0263_bimbeltrack.data.model.ProgramRequest
import com.example.a0263_bimbeltrack.data.model.RefreshTokenData
import com.example.a0263_bimbeltrack.data.model.RefreshTokenRequest
import com.example.a0263_bimbeltrack.data.model.RegisterRequest
import com.example.a0263_bimbeltrack.data.model.RescheduleJadwalRequest
import com.example.a0263_bimbeltrack.data.model.SlotTerisi
import com.example.a0263_bimbeltrack.data.model.UpdateEvaluasiRequest
import com.example.a0263_bimbeltrack.data.model.UpdateStatusJadwalRequest
import com.example.a0263_bimbeltrack.data.model.User
import kotlinx.serialization.json.JsonElement
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Kontrak Retrofit untuk komunikasi HTTP/JSON dengan 0263_API_bimbeltrack.
 */
interface ApiService {

    // --- Autentikasi JWT ---
    @POST(ApiEndpoints.REGISTER)
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<User>>

    @POST(ApiEndpoints.LOGIN)
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthResponse>>

    @POST(ApiEndpoints.REFRESH_TOKEN)
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<ApiResponse<RefreshTokenData>>

    @POST(ApiEndpoints.LOGOUT)
    suspend fun logout(): Response<ApiResponse<JsonElement?>>

    // --- Profil Tentor ---
    @GET(ApiEndpoints.PROFIL_TENTOR)
    suspend fun getProfilTentor(): Response<ApiResponse<ProfilTentor?>>

    @PUT(ApiEndpoints.PROFIL_TENTOR)
    suspend fun upsertProfilTentor(@Body request: ProfilTentorRequest): Response<ApiResponse<ProfilTentor>>

    // --- Program Bimbel (CRUDS) ---
    @GET(ApiEndpoints.PROGRAMS)
    suspend fun getPrograms(
        @Query("q") query: String? = null,
        @Query("mine") mine: Boolean? = null
    ): Response<ApiResponse<List<ProgramBimbel>>>

    // Daftar program milik Tentor yang sedang login (selaras SRS Activity Diagram B.2.7)
    @GET(ApiEndpoints.PROGRAMS_ME)
    suspend fun getMyPrograms(): Response<ApiResponse<List<ProgramBimbel>>>

    @GET("${ApiEndpoints.PROGRAMS}/{id}")
    suspend fun getProgramById(@Path("id") id: Int): Response<ApiResponse<ProgramBimbel>>

    @POST(ApiEndpoints.PROGRAMS)
    suspend fun createProgram(@Body request: ProgramRequest): Response<ApiResponse<ProgramBimbel>>

    @PUT("${ApiEndpoints.PROGRAMS}/{id}")
    suspend fun updateProgram(
        @Path("id") id: Int,
        @Body request: ProgramRequest
    ): Response<ApiResponse<ProgramBimbel>>

    @DELETE("${ApiEndpoints.PROGRAMS}/{id}")
    suspend fun deleteProgram(@Path("id") id: Int): Response<ApiResponse<JsonElement?>>

    // --- Jadwal Sesi ---
    @GET(ApiEndpoints.JADWAL_SESI)
    suspend fun getJadwal(@Query("q") query: String? = null): Response<ApiResponse<List<JadwalSesi>>>

    // Membaca slot jam aktif milik Tentor tanpa identitas Siswa lain (aman privasi)
    @GET(ApiEndpoints.JADWAL_SLOT_TERISI)
    suspend fun getSlotTerisi(
        @Query("tentor_id") tentorId: Int,
        @Query("tanggal") tanggal: String,
        @Query("exclude_id") excludeId: Int? = null
    ): Response<ApiResponse<List<SlotTerisi>>>

    @POST(ApiEndpoints.JADWAL_SESI)
    suspend fun createJadwal(@Body request: CreateJadwalRequest): Response<ApiResponse<JadwalSesi>>

    @PUT("${ApiEndpoints.JADWAL_SESI}/{id}")
    suspend fun rescheduleJadwal(
        @Path("id") id: Int,
        @Body request: RescheduleJadwalRequest
    ): Response<ApiResponse<JadwalSesi>>

    @PUT(ApiEndpoints.JADWAL_STATUS)
    suspend fun updateStatusJadwal(
        @Path("id") id: Int,
        @Body request: UpdateStatusJadwalRequest
    ): Response<ApiResponse<JadwalSesi>>

    @PUT(ApiEndpoints.JADWAL_BATAL)
    suspend fun batalJadwal(@Path("id") id: Int): Response<ApiResponse<JadwalSesi>>

    // --- Presensi & Evaluasi Hasil Belajar ---
    @GET(ApiEndpoints.CATATAN_EVALUASI)
    suspend fun getEvaluasi(@Query("q") query: String? = null): Response<ApiResponse<List<CatatanEvaluasi>>>

    @POST(ApiEndpoints.CATATAN_EVALUASI)
    suspend fun createEvaluasi(@Body request: CreateEvaluasiRequest): Response<ApiResponse<CatatanEvaluasi>>

    @PUT("${ApiEndpoints.CATATAN_EVALUASI}/{id}")
    suspend fun updateEvaluasi(
        @Path("id") id: Int,
        @Body request: UpdateEvaluasiRequest
    ): Response<ApiResponse<CatatanEvaluasi>>

    // --- Laporan PDF (Siswa & Tentor) ---
    @GET(ApiEndpoints.LAPORAN_SISWA)
    suspend fun getLaporanSiswa(): Response<ApiResponse<LaporanSiswaData>>

    @GET(ApiEndpoints.LAPORAN_TENTOR)
    suspend fun getLaporanTentor(): Response<ApiResponse<LaporanTentorData>>
}
