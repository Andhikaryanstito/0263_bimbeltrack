package com.example.a0263_bimbeltrack.ui.screens.tentor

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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

private enum class TentorJadwalAction {
    SETUJUI,
    TOLAK,
    BATALKAN
}

// Layar Jadwal Masuk Tentor dengan pencarian nama Siswa, kartu putih lembut, dan dialog aksi
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarJadwalTentorScreen(
    uiState: JadwalUiState,
    onLoadJadwal: (String) -> Unit,
    onKonfirmasiStatus: (jadwalId: Int, statusBaru: String) -> Unit,
    onBatalkanSesi: (jadwalId: Int) -> Unit,
    onCatatEvaluasiClick: (jadwalId: Int) -> Unit,
    onBackClick: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf(uiState.searchQuery) }
    var selectedAction by remember { mutableStateOf<Pair<JadwalSesi, TentorJadwalAction>?>(null) }

    LaunchedEffect(Unit) {
        onLoadJadwal(searchQuery)
    }

    selectedAction?.let { (target, action) ->
        val title = when (action) {
            TentorJadwalAction.SETUJUI -> "Setujui Jadwal Sesi?"
            TentorJadwalAction.TOLAK -> "Tolak Pengajuan Jadwal?"
            TentorJadwalAction.BATALKAN -> "Batalkan Jadwal Terjadwal?"
        }
        val description = when (action) {
            TentorJadwalAction.SETUJUI ->
                "Pengajuan dari ${target.namaSiswa ?: "Siswa"} pada ${target.tanggal} (${target.jamMulai}-${target.jamSelesai}) akan berstatus Terjadwal."
            TentorJadwalAction.TOLAK ->
                "Pengajuan dari ${target.namaSiswa ?: "Siswa"} pada ${target.tanggal} akan berstatus Ditolak."
            TentorJadwalAction.BATALKAN ->
                "Sesi terjadwal bersama ${target.namaSiswa ?: "Siswa"} pada ${target.tanggal} akan diubah menjadi Dibatalkan."
        }

        AlertDialog(
            onDismissRequest = { selectedAction = null },
            title = { Text(title) },
            text = { Text(description) },
            confirmButton = {
                Button(onClick = {
                    when (action) {
                        TentorJadwalAction.SETUJUI -> onKonfirmasiStatus(target.id, "Terjadwal")
                        TentorJadwalAction.TOLAK -> onKonfirmasiStatus(target.id, "Ditolak")
                        TentorJadwalAction.BATALKAN -> onBatalkanSesi(target.id)
                    }
                    selectedAction = null
                }) {
                    Text("Ya, Lanjutkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedAction = null }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Daftar Jadwal Masuk", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { onLoadJadwal(searchQuery) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Muat Ulang")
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari nama Siswa...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { onLoadJadwal(searchQuery) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(54.dp)
                ) {
                    Text("Cari")
                }
            }

            if (!uiState.successMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.successMessage, type = BannerType.SUCCESS)
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            if (uiState.isLoading) {
                LoadingView(message = "Memuat daftar jadwal masuk...")
            } else if (uiState.jadwalList.isEmpty()) {
                EmptyStateView(
                    message = "Belum ada jadwal masuk pada program Anda atau nama Siswa tidak ditemukan."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(uiState.jadwalList, key = { it.id }) { jadwal ->
                        val canConfirm = jadwal.statusSesi == "Menunggu" && !jadwal.isExpired
                        val canCancel = jadwal.statusSesi == "Terjadwal"

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = jadwal.namaProgram ?: "Program #${jadwal.programId}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusSesiBadge(
                                        statusSesi = jadwal.statusSesi,
                                        isExpired = jadwal.isExpired
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Siswa: ${jadwal.namaSiswa ?: "Siswa #${jadwal.siswaId}"}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${jadwal.tanggal} • ${jadwal.jamMulai} - ${jadwal.jamSelesai} (${jadwal.metodeBelajar})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (canConfirm) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                selectedAction = jadwal to TentorJadwalAction.SETUJUI
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Setujui")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                selectedAction = jadwal to TentorJadwalAction.TOLAK
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Tolak", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }

                                if (canCancel) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onCatatEvaluasiClick(jadwal.id) },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Catat Evaluasi")
                                        }
                                        TextButton(onClick = {
                                            selectedAction = jadwal to TentorJadwalAction.BATALKAN
                                        }) {
                                            Text("Batalkan Sesi", color = MaterialTheme.colorScheme.error)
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
