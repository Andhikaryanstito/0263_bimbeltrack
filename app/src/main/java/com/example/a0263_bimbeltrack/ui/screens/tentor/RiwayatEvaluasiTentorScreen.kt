package com.example.a0263_bimbeltrack.ui.screens.tentor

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.EmptyStateView
import com.example.a0263_bimbeltrack.ui.components.LoadingView
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.components.StatusKehadiranBadge
import com.example.a0263_bimbeltrack.ui.viewmodel.EvaluasiUiState

// Layar Tentor untuk melihat, mencari, dan memperbarui riwayat evaluasi pada sesi yang diampunya
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatEvaluasiTentorScreen(
    uiState: EvaluasiUiState,
    onLoadEvaluasi: (String) -> Unit,
    onEditEvaluasiClick: (jadwalSesiId: Int, evaluasiId: Int) -> Unit,
    onBackClick: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf(uiState.searchQuery) }

    // Ambil daftar evaluasi sesi yang diampu Tentor saat layar dibuka
    LaunchedEffect(Unit) {
        onLoadEvaluasi(searchQuery)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Evaluasi Mengajar") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Kembali")
                    }
                },
                actions = {
                    TextButton(onClick = { onLoadEvaluasi(searchQuery) }) {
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
            // Kolom pencarian evaluasi berdasarkan program, nama Siswa, atau catatan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Cari nama Siswa atau program") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { onLoadEvaluasi(searchQuery) }) {
                    Text("Cari")
                }
            }

            if (!uiState.successMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.successMessage, type = BannerType.SUCCESS)
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            // Tampilkan loading, kondisi kosong, atau daftar evaluasi dengan tombol Ubah
            if (uiState.isLoading) {
                LoadingView(message = "Memuat riwayat evaluasi mengajar...")
            } else if (uiState.evaluasiList.isEmpty()) {
                EmptyStateView(
                    message = "Belum ada riwayat evaluasi. Catat evaluasi melalui menu Daftar Jadwal Masuk pada sesi Terjadwal yang telah selesai."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.evaluasiList, key = { it.id }) { item ->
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
                                        text = item.namaProgram ?: "Sesi #${item.jadwalSesiId}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusKehadiranBadge(statusKehadiran = item.statusKehadiran)
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Siswa: ${item.namaSiswa ?: "-"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Sesi: ${item.tanggalSesi ?: item.tanggalEvaluasi} • ${item.jamMulai ?: "-"} - ${item.jamSelesai ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Nilai Latihan: ${item.nilaiLatihan?.toString() ?: "-"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Catatan: ${item.catatanEvaluasi ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { onEditEvaluasiClick(item.jadwalSesiId, item.id) }
                                ) {
                                    Text("Perbarui Evaluasi")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
