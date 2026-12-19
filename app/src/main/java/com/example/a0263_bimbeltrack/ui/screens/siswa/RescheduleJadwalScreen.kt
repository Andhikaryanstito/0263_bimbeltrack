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
import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.viewmodel.JadwalUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RescheduleJadwalScreen(
    jadwalId: Int,
    initialJadwal: JadwalSesi?,
    uiState: JadwalUiState,
    onSubmitReschedule: (
        jadwalId: Int,
        tanggal: String,
        jamMulai: String,
        jamSelesai: String,
        metodeBelajar: String
    ) -> Unit,
    onRescheduleSuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    var tanggal by rememberSaveable { mutableStateOf(initialJadwal?.tanggal ?: "") }
    var jamMulai by rememberSaveable { mutableStateOf(initialJadwal?.jamMulai ?: "") }
    var jamSelesai by rememberSaveable { mutableStateOf(initialJadwal?.jamSelesai ?: "") }
    var metodeBelajar by rememberSaveable { mutableStateOf(initialJadwal?.metodeBelajar ?: "Online") }

    LaunchedEffect(uiState.actionCompleted) {
        if (uiState.actionCompleted) {
            onRescheduleSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ubah Jadwal (Reschedule)") },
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
            MessageBanner(
                message = "Perubahan waktu atau metode belajar akan mengembalikan status jadwal menjadi Menunggu persetujuan ulang Tentor.",
                type = BannerType.INFO
            )

            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            OutlinedTextField(
                value = tanggal,
                onValueChange = { tanggal = it },
                label = { Text("Tanggal Baru (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = jamMulai,
                onValueChange = { jamMulai = it },
                label = { Text("Jam Mulai Baru (HH:MM)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = jamSelesai,
                onValueChange = { jamSelesai = it },
                label = { Text("Jam Selesai Baru (HH:MM)") },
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
                    onSubmitReschedule(jadwalId, tanggal, jamMulai, jamSelesai, metodeBelajar)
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
                    Text("Simpan Perubahan Jadwal")
                }
            }
        }
    }
}
