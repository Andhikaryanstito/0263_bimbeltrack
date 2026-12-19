package com.example.a0263_bimbeltrack.ui.screens.siswa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.viewmodel.JadwalUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PesanJadwalScreen(
    programId: Int,
    programName: String?,
    uiState: JadwalUiState,
    onSubmitPesan: (
        programId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String
    ) -> Unit,
    onBookingSuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    var tanggal by rememberSaveable { mutableStateOf("") }
    var jamMulai by rememberSaveable { mutableStateOf("") }
    var jamSelesai by rememberSaveable { mutableStateOf("") }
    var metodeBelajar by rememberSaveable { mutableStateOf("Online") }

    LaunchedEffect(uiState.actionCompleted) {
        if (uiState.actionCompleted) {
            onBookingSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pesan Jadwal Sesi") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!programName.isNullOrBlank()) {
                MessageBanner(
                    message = "Program dipilih: $programName (sesi privat 1-on-1 pada tanggal yang sama).",
                    type = BannerType.INFO
                )
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            OutlinedTextField(
                value = tanggal,
                onValueChange = { tanggal = it },
                label = { Text("Tanggal Sesi (YYYY-MM-DD, contoh: 2026-12-28)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = jamMulai,
                onValueChange = { jamMulai = it },
                label = { Text("Jam Mulai (HH:MM, contoh: 15:00)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = jamSelesai,
                onValueChange = { jamSelesai = it },
                label = { Text("Jam Selesai (HH:MM, contoh: 16:30)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            Text(
                text = "Metode Belajar:",
                style = MaterialTheme.typography.labelLarge
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = metodeBelajar == "Online",
                    onClick = { metodeBelajar = "Online" },
                    label = { Text("Online") },
                    enabled = !uiState.isLoading
                )
                FilterChip(
                    selected = metodeBelajar == "Tatap Muka",
                    onClick = { metodeBelajar = "Tatap Muka" },
                    label = { Text("Tatap Muka") },
                    enabled = !uiState.isLoading
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onSubmitPesan(programId, tanggal, jamMulai, jamSelesai, metodeBelajar)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Pesan Sesi")
                }
            }
        }
    }
}
