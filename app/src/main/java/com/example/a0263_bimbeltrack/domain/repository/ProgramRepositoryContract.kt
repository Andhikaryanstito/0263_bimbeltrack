package com.example.a0263_bimbeltrack.domain.repository

import com.example.a0263_bimbeltrack.data.model.ProgramBimbel
import com.example.a0263_bimbeltrack.data.model.ProgramRequest

// Kontrak repository CRUDS katalog program bimbingan belajar
interface ProgramRepositoryContract {
    suspend fun getPrograms(query: String? = null, mine: Boolean? = null): Result<List<ProgramBimbel>>
    suspend fun getProgramById(id: Int): Result<ProgramBimbel>
    suspend fun createProgram(request: ProgramRequest): Result<ProgramBimbel>
    suspend fun updateProgram(id: Int, request: ProgramRequest): Result<ProgramBimbel>
    suspend fun deleteProgram(id: Int): Result<String>
}
