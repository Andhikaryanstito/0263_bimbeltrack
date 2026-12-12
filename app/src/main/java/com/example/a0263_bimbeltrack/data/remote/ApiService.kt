package com.example.a0263_bimbeltrack.data.remote

import com.example.a0263_bimbeltrack.data.model.ApiResponse
import com.example.a0263_bimbeltrack.data.model.AuthResponse
import com.example.a0263_bimbeltrack.data.model.LoginRequest
import com.example.a0263_bimbeltrack.data.model.ProfilTentor
import com.example.a0263_bimbeltrack.data.model.ProgramBimbel
import com.example.a0263_bimbeltrack.data.model.RefreshTokenData
import com.example.a0263_bimbeltrack.data.model.RefreshTokenRequest
import com.example.a0263_bimbeltrack.data.model.RegisterRequest
import com.example.a0263_bimbeltrack.data.model.User
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Kontrak Retrofit untuk komunikasi HTTP/JSON dengan 0263_API_bimbeltrack.
 */
interface ApiService {

    @POST(ApiEndpoints.REGISTER)
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<User>>

    @POST(ApiEndpoints.LOGIN)
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthResponse>>

    @POST(ApiEndpoints.REFRESH_TOKEN)
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<ApiResponse<RefreshTokenData>>

    @POST(ApiEndpoints.LOGOUT)
    suspend fun logout(): Response<ApiResponse<Unit>>

    @GET(ApiEndpoints.PROFIL_TENTOR)
    suspend fun getProfilTentor(): Response<ApiResponse<ProfilTentor>>

    @GET(ApiEndpoints.PROGRAMS)
    suspend fun getPrograms(
        @Query("q") query: String? = null,
        @Query("mine") mine: Boolean? = null
    ): Response<ApiResponse<List<ProgramBimbel>>>
}
