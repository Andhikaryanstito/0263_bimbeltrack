package com.example.a0263_bimbeltrack.ui.screens.siswa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material3.FilterChipDefaults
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
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.BimbelDatePickerDialog
import com.example.a0263_bimbeltrack.ui.components.BimbelTimePickerDialog
import com.example.a0263_bimbeltrack.ui.components.DurationQuickChips
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.components.PickerSelectorField
import com.example.a0263_bimbeltrack.ui.components.SlotAvailabilityPanel
import com.example.a0263_bimbeltrack.ui.theme.IceBlueContainer
import com.example.a0263_bimbeltrack.ui.theme.IndigoPrimary
import com.example.a0263_bimbeltrack.ui.theme.StatusBarIconStyle
import com.example.a0263_bimbeltrack.ui.viewmodel.JadwalUiState

// Layar Pemesanan Jadwal Sesi dengan pemilih Kalender (DatePicker) dan Jam (TimePicker) Material 3
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PesanJadwalScreen(
    programId: Int,
    programName: String?,
    tentorId: Int = 0,
    jadwalKetersediaan: String? = null,
    uiState: JadwalUiState,
    onLoadBookedSlots: (tentorId: Int, tanggal: String) -> Unit = { _, _ -> },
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

    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.actionCompleted) {
        if (uiState.actionCompleted) {
            onBookingSuccess()
        }
    }

    // Muat ulang slot jam terisi milik Tentor setiap kali Siswa memilih tanggal
    LaunchedEffect(tentorId, tanggal) {
        if (tentorId > 0 && tanggal.isNotBlank()) {
            onLoadBookedSlots(tentorId, tanggal)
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
            title = "Pilih Jam Mulai Sesi",
            initialHour = 15,
            initialMinute = 0,
            onTimeSelected = { jamMulai = it },
            onDismiss = { showStartTimePicker = false }
        )
    }
    if (showEndTimePicker) {
        BimbelTimePickerDialog(
            title = "Pilih Jam Selesai Sesi",
            initialHour = 16,
            initialMinute = 30,
            onTimeSelected = { jamSelesai = it },
            onDismiss = { showEndTimePicker = false }
        )
    }

    StatusBarIconStyle(darkIcons = true)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Pesan Jadwal Sesi", fontWeight = FontWeight.SemiBold) },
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
                .imePadding()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!programName.isNullOrBlank()) {
                val infoText = buildString {
                    append("Program dipilih: $programName (sesi privat 1-on-1).")
                    if (!jadwalKetersediaan.isNullOrBlank()) {
                        append("\nKetersediaan Tentor: $jadwalKetersediaan")
                    }
                }
                MessageBanner(
                    message = infoText,
                    type = BannerType.INFO
                )
            } else if (!jadwalKetersediaan.isNullOrBlank()) {
                MessageBanner(
                    message = "Ketersediaan Tentor: $jadwalKetersediaan",
                    type = BannerType.INFO
                )
            }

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
                        text = "Waktu & Metode Bimbingan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    PickerSelectorField(
                        label = "Tanggal Sesi",
                        value = tanggal,
                        placeholder = "Ketuk untuk memilih tanggal di kalender",
                        icon = Icons.Rounded.CalendarMonth,
                        enabled = !uiState.isLoading,
                        onClick = { showDatePicker = true }
                    )

                    SlotAvailabilityPanel(
                        tanggal = tanggal,
                        jadwalKetersediaan = jadwalKetersediaan,
                        bookedSlots = uiState.bookedSlots,
                        isLoading = uiState.isLoadingSlots,
                        onPickFreeStart = { start -> jamMulai = start }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PickerSelectorField(
                            label = "Jam Mulai",
                            value = jamMulai,
                            placeholder = "Pilih jam",
                            icon = Icons.Rounded.Schedule,
                            enabled = !uiState.isLoading,
                            onClick = { showStartTimePicker = true },
                            modifier = Modifier.weight(1f)
                        )
                        PickerSelectorField(
                            label = "Jam Selesai",
                            value = jamSelesai,
                            placeholder = "Pilih jam",
                            icon = Icons.Rounded.Schedule,
                            enabled = !uiState.isLoading,
                            onClick = { showEndTimePicker = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "Durasi cepat (kelipatan 30 menit, maks. 3 jam):",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    DurationQuickChips(
                        jamMulai = jamMulai,
                        jamSelesai = jamSelesai,
                        enabled = !uiState.isLoading,
                        onSelectEndTime = { end -> jamSelesai = end }
                    )

                    Text(
                        text = "Metode Belajar:",
                        style = MaterialTheme.typography.labelLarge
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        val chipColors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IceBlueContainer,
                            selectedLabelColor = IndigoPrimary
                        )
                        FilterChip(
                            selected = metodeBelajar == "Online",
                            onClick = { metodeBelajar = "Online" },
                            label = { Text("Online") },
                            colors = chipColors,
                            enabled = !uiState.isLoading
                        )
                        FilterChip(
                            selected = metodeBelajar == "Tatap Muka",
                            onClick = { metodeBelajar = "Tatap Muka" },
                            label = { Text("Tatap Muka") },
                            colors = chipColors,
                            enabled = !uiState.isLoading
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onSubmitPesan(programId, tanggal, jamMulai, jamSelesai, metodeBelajar)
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
                    Text("Ajukan Pemesanan Sesi", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
