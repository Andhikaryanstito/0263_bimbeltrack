package com.example.a0263_bimbeltrack.ui.screens.siswa

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.BimbelDatePickerDialog
import com.example.a0263_bimbeltrack.ui.components.BimbelTimePickerDialog
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.components.PickerSelectorField
import com.example.a0263_bimbeltrack.ui.viewmodel.JadwalUiState

// Layar Reschedule Jadwal dengan pemilih Kalender dan Jam Material 3 yang praktis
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

    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.actionCompleted) {
        if (uiState.actionCompleted) {
            onRescheduleSuccess()
        }
    }

    if (showDatePicker) {
        BimbelDatePickerDialog(
            onDateSelected = { tanggal = it },
            onDismiss = { showDatePicker = false }
        )
    }
    if (showStartTimePicker) {
        BimbelTimePickerDialog(
            title = "Pilih Jam Mulai Baru",
            initialHour = 15,
            initialMinute = 0,
            onTimeSelected = { jamMulai = it },
            onDismiss = { showStartTimePicker = false }
        )
    }
    if (showEndTimePicker) {
        BimbelTimePickerDialog(
            title = "Pilih Jam Selesai Baru",
            initialHour = 16,
            initialMinute = 30,
            onTimeSelected = { jamSelesai = it },
            onDismiss = { showEndTimePicker = false }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Ubah Jadwal (Reschedule)", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MessageBanner(
                message = "Perubahan waktu atau metode belajar akan mengembalikan status jadwal menjadi Menunggu persetujuan ulang Tentor.",
                type = BannerType.INFO
            )

            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Jadwal Baru",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    PickerSelectorField(
                        label = "Tanggal Baru",
                        value = tanggal,
                        placeholder = "Ketuk untuk memilih tanggal baru",
                        icon = Icons.Rounded.CalendarMonth,
                        enabled = !uiState.isLoading,
                        onClick = { showDatePicker = true }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PickerSelectorField(
                            label = "Jam Mulai Baru",
                            value = jamMulai,
                            placeholder = "Pilih jam",
                            icon = Icons.Rounded.Schedule,
                            enabled = !uiState.isLoading,
                            onClick = { showStartTimePicker = true },
                            modifier = Modifier.weight(1f)
                        )
                        PickerSelectorField(
                            label = "Jam Selesai Baru",
                            value = jamSelesai,
                            placeholder = "Pilih jam",
                            icon = Icons.Rounded.Schedule,
                            enabled = !uiState.isLoading,
                            onClick = { showEndTimePicker = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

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
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onSubmitReschedule(jadwalId, tanggal, jamMulai, jamSelesai, metodeBelajar)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Simpan Perubahan Jadwal", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
