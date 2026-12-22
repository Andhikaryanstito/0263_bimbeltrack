package com.example.a0263_bimbeltrack.ui.screens.tentor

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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.data.model.CatatanEvaluasi
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.viewmodel.EvaluasiUiState

// Layar Tentor untuk mencatat presensi & evaluasi pertama kali atau memperbarui evaluasi sesi selesai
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

    // Kembali ke halaman sebelumnya otomatis jika evaluasi berhasil disimpan
    LaunchedEffect(uiState.formSaved) {
        if (uiState.formSaved) {
            onSavedSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Perbarui Presensi & Evaluasi" else "Catat Presensi & Evaluasi") },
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
            // Tampilkan informasi singkat mode catat atau edit evaluasi
            MessageBanner(
                message = if (isEditMode) {
                    "Anda sedang memperbarui evaluasi pada sesi yang telah Selesai (status sesi tetap Selesai)."
                } else {
                    "Mencatat evaluasi pertama kali akan mengubah status jadwal sesi menjadi Selesai."
                },
                type = BannerType.INFO
            )

            // Tampilkan pesan error jika validasi lokal atau server gagal
            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            Text(
                text = "Status Kehadiran Siswa:",
                style = MaterialTheme.typography.labelLarge
            )

            // Pilihan status kehadiran: jika Izin atau Alpa, kolom nilai otomatis dikosongkan
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        enabled = !uiState.isLoading
                    )
                }
            }

            // Kolom nilai latihan hanya aktif jika Siswa berstatus Hadir (0-100)
            OutlinedTextField(
                value = nilaiText,
                onValueChange = { nilaiText = it },
                label = {
                    Text(
                        if (statusKehadiran == "Hadir") {
                            "Nilai Latihan (0 - 100)"
                        } else {
                            "Nilai Latihan (dikosongkan saat Izin/Alpa)"
                        }
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading && statusKehadiran == "Hadir"
            )

            OutlinedTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = { Text("Catatan Umpan Balik Belajar (opsional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(8.dp))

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
                    Text(if (isEditMode) "Perbarui Evaluasi" else "Simpan Evaluasi")
                }
            }
        }
    }
}
