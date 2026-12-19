package com.example.a0263_bimbeltrack.ui.screens.siswa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.EmptyStateView
import com.example.a0263_bimbeltrack.ui.components.LoadingView
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.components.StatusSesiBadge
import com.example.a0263_bimbeltrack.ui.viewmodel.JadwalUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarJadwalSiswaScreen(
    uiState: JadwalUiState,
    onLoadJadwal: () -> Unit,
    onRescheduleClick: (Int) -> Unit,
    onBatalConfirm: (Int) -> Unit,
    onBackClick: () -> Unit
) {
    var pendingCancelJadwal by remember { mutableStateOf<JadwalSesi?>(null) }

    LaunchedEffect(Unit) {
        onLoadJadwal()
    }

    pendingCancelJadwal?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingCancelJadwal = null },
            title = { Text("Batalkan Jadwal Sesi?") },
            text = {
                Text(
                    "Apakah Anda yakin ingin membatalkan jadwal '${target.namaProgram ?: "Sesi Bimbel"}' " +
                        "pada ${target.tanggal} (${target.jamMulai}-${target.jamSelesai})? " +
                        "Status jadwal akan diubah menjadi Dibatalkan tanpa menghapus riwayat."
                )
            },
            confirmButton = {
                Button(onClick = {
                    onBatalConfirm(target.id)
                    pendingCancelJadwal = null
                }) {
                    Text("Ya, Batalkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancelJadwal = null }) {
                    Text("Tidak")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Jadwal Sesi") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Kembali")
                    }
                },
                actions = {
                    TextButton(onClick = onLoadJadwal) {
                        Text("Muat Ulang")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!uiState.successMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.successMessage, type = BannerType.SUCCESS)
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            if (uiState.isLoading) {
                LoadingView(message = "Memuat daftar jadwal sesi...")
            } else if (uiState.jadwalList.isEmpty()) {
                EmptyStateView(
                    message = "Belum ada jadwal sesi yang dipesan. Pilih program dari Katalog untuk memesan sesi pertama Anda."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.jadwalList, key = { it.id }) { jadwal ->
                        val canModify = (jadwal.statusSesi == "Menunggu" && !jadwal.isExpired) ||
                            jadwal.statusSesi == "Terjadwal"

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = jadwal.namaProgram ?: "Program #${jadwal.programId}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusSesiBadge(
                                        statusSesi = jadwal.statusSesi,
                                        isExpired = jadwal.isExpired
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tentor: ${jadwal.namaTentor ?: "-"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "${jadwal.tanggal} • ${jadwal.jamMulai} - ${jadwal.jamSelesai} (${jadwal.metodeBelajar})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (canModify) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onRescheduleClick(jadwal.id) }) {
                                            Text("Ubah Jadwal")
                                        }
                                        TextButton(onClick = { pendingCancelJadwal = jadwal }) {
                                            Text("Batalkan", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
