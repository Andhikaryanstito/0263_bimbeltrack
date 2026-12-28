package com.example.a0263_bimbeltrack.ui.screens.siswa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import com.example.a0263_bimbeltrack.domain.util.IdentityFormatter
import com.example.a0263_bimbeltrack.domain.validator.JadwalValidator
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.EmptyStateView
import com.example.a0263_bimbeltrack.ui.components.LoadingView
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.components.StatusSesiBadge
import com.example.a0263_bimbeltrack.ui.viewmodel.JadwalUiState

// Layar Daftar Jadwal Siswa dengan tampilan kartu putih bersih, ikon, badge 5 status, dan dialog batal
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DaftarJadwalSiswaScreen(
    uiState: JadwalUiState,
    onLoadJadwal: () -> Unit,
    onRescheduleClick: (Int) -> Unit,
    onBatalConfirm: (Int) -> Unit,
    onBackClick: () -> Unit
) {
    var pendingCancelJadwal by remember { mutableStateOf<JadwalSesi?>(null) }
    var selectedStatus by rememberSaveable { mutableStateOf("Semua") }

    val displayedList = remember(uiState.jadwalList, selectedStatus) {
        val sorted = JadwalValidator.sortPrioritas(uiState.jadwalList)
        if (selectedStatus == "Semua") sorted else sorted.filter { it.statusSesi == selectedStatus }
    }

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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Daftar Jadwal Sesi", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = onLoadJadwal) {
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
            if (!uiState.successMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.successMessage, type = BannerType.SUCCESS)
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            // Filter Chips berdasarkan 5 status exact SRS
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                (listOf("Semua") + JadwalValidator.STATUS_OPTIONS).forEach { status ->
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status },
                        label = { Text(status) }
                    )
                }
            }

            if (uiState.isLoading) {
                LoadingView(message = "Memuat daftar jadwal sesi...")
            } else if (displayedList.isEmpty()) {
                EmptyStateView(
                    message = "Belum ada jadwal sesi yang sesuai dengan filter saat ini."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(displayedList, key = { it.id }) { jadwal ->
                        val canModify = (jadwal.statusSesi == "Menunggu" && !jadwal.isExpired) ||
                            (jadwal.statusSesi == "Terjadwal" && !jadwal.hasEnded)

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
                                        text = buildString {
                                            append("Tentor: ${jadwal.namaTentor ?: "-"}")
                                            if (!jadwal.gelarAkademik.isNullOrBlank()) append(" (${jadwal.gelarAkademik})")
                                            if (jadwal.tentorId > 0) append(" • ${IdentityFormatter.formatTentorCode(jadwal.tentorId)}")
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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

                                if (canModify) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onRescheduleClick(jadwal.id) },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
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
