package com.example.a0263_bimbeltrack.ui.screens.tentor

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.data.model.CatatanEvaluasi
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.theme.IceBlueContainer
import com.example.a0263_bimbeltrack.ui.theme.IndigoPrimary
import com.example.a0263_bimbeltrack.ui.theme.StatusBarIconStyle
import com.example.a0263_bimbeltrack.ui.viewmodel.EvaluasiUiState

// Layar Form Presensi & Evaluasi dengan kartu bersih, ikon navigasi, dan logika Hadir/Izin/Alpa
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormEvaluasiScreen(
    jadwalSesiId: Int,
    initialEvaluasi: CatatanEvaluasi?,
    uiState: EvaluasiUiState,
    onSubmitEvaluasi: (
        editingEvaluasiId: Int?,
        jadwalSesiId: Int,
        statusKehadiran: String,
        nilaiText: String,
        catatan: String
    ) -> Unit,
    onSavedSuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    val isEditMode = initialEvaluasi != null
    var statusKehadiran by rememberSaveable { mutableStateOf(initialEvaluasi?.statusKehadiran ?: "Hadir") }
    var nilaiText by rememberSaveable {
        mutableStateOf(initialEvaluasi?.nilaiLatihan?.toString() ?: "")
    }
    var catatan by rememberSaveable { mutableStateOf(initialEvaluasi?.catatanEvaluasi ?: "") }

    LaunchedEffect(uiState.formSaved) {
        if (uiState.formSaved) {
            onSavedSuccess()
        }
    }

    StatusBarIconStyle(darkIcons = true)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Perbarui Presensi & Evaluasi" else "Catat Presensi & Evaluasi",
                        fontWeight = FontWeight.SemiBold
                    )
                },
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
            MessageBanner(
                message = if (isEditMode) {
                    "Anda sedang memperbarui evaluasi pada sesi yang telah Selesai (status sesi tetap Selesai)."
                } else {
                    "Mencatat evaluasi pertama kali akan mengubah status jadwal sesi menjadi Selesai."
                },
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
                        text = "Status Kehadiran Siswa:",
                        style = MaterialTheme.typography.labelLarge
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        val chipColors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IceBlueContainer,
                            selectedLabelColor = IndigoPrimary
                        )
                        listOf("Hadir", "Izin", "Alpa").forEach { option ->
                            FilterChip(
                                selected = statusKehadiran == option,
                                onClick = {
                                    statusKehadiran = option
                                    if (option != "Hadir") {
                                        nilaiText = ""
                                    }
                                },
                                label = { Text(option) },
                                colors = chipColors,
                                enabled = !uiState.isLoading
                            )
                        }
                    }

                    OutlinedTextField(
                        value = nilaiText,
                        onValueChange = { input ->
                            nilaiText = input.filter { it.isDigit() }.take(3)
                        },
                        label = { Text("Nilai Latihan") },
                        supportingText = {
                            Text(
                                if (statusKehadiran == "Hadir") {
                                    "Bilangan bulat 0 sampai 100"
                                } else {
                                    "Otomatis dikosongkan saat status $statusKehadiran"
                                }
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading && statusKehadiran == "Hadir"
                    )

                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it.take(500) },
                        label = { Text("Catatan Evaluasi") },
                        placeholder = { Text("Opsional, maks. 500 karakter") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onSubmitEvaluasi(
                        initialEvaluasi?.id,
                        jadwalSesiId,
                        statusKehadiran,
                        nilaiText,
                        catatan
                    )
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
                    Text(
                        text = if (isEditMode) "Perbarui Evaluasi" else "Simpan Evaluasi",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
