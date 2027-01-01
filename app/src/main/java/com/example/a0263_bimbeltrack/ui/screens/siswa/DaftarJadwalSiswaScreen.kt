package com.example.a0263_bimbeltrack.ui.screens.siswa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import com.example.a0263_bimbeltrack.domain.util.IdentityFormatter
import com.example.a0263_bimbeltrack.domain.validator.JadwalValidator
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.EmptyStateView
import com.example.a0263_bimbeltrack.ui.components.FloatingPillBottomBar
import com.example.a0263_bimbeltrack.ui.components.LoadingView
import com.example.a0263_bimbeltrack.ui.components.MainNavTab
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.components.SapphireBackdrop
import com.example.a0263_bimbeltrack.ui.components.StatusSesiBadge
import com.example.a0263_bimbeltrack.ui.components.formatTanggalPendek
import com.example.a0263_bimbeltrack.ui.theme.IceBlueContainer
import com.example.a0263_bimbeltrack.ui.theme.IndigoPrimary
import com.example.a0263_bimbeltrack.ui.theme.InkDark
import com.example.a0263_bimbeltrack.ui.theme.NavyPill
import com.example.a0263_bimbeltrack.ui.theme.PureWhiteSurface
import com.example.a0263_bimbeltrack.ui.theme.RoseError
import com.example.a0263_bimbeltrack.ui.theme.SlateMuted
import com.example.a0263_bimbeltrack.ui.theme.StatusBarIconStyle
import com.example.a0263_bimbeltrack.ui.theme.SubtleBorder
import com.example.a0263_bimbeltrack.ui.viewmodel.JadwalUiState

// Layar Daftar Jadwal Siswa bergaya Sculpted Sapphire (Biru) dengan 5 status exact SRS & Floating Pill Nav
@Composable
fun DaftarJadwalSiswaScreen(
    uiState: JadwalUiState,
    onLoadJadwal: () -> Unit,
    onRescheduleClick: (Int) -> Unit,
    onBatalConfirm: (Int) -> Unit,
    onSelectTab: (MainNavTab) -> Unit = {},
    onBackClick: () -> Unit
) {
    var pendingCancelJadwal by remember { mutableStateOf<JadwalSesi?>(null) }
    var selectedStatus by rememberSaveable { mutableStateOf("Semua") }

    StatusBarIconStyle(darkIcons = true)

    val activeCount = remember(uiState.jadwalList) {
        uiState.jadwalList.count {
            (it.statusSesi == "Menunggu" && !it.isExpired) ||
                (it.statusSesi == "Terjadwal" && !it.hasEnded)
        }
    }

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
            title = { Text("Batalkan Jadwal Sesi?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Apakah Anda yakin ingin membatalkan jadwal '${target.namaProgram ?: "Sesi Bimbel"}' " +
                        "pada ${formatTanggalPendek(target.tanggal)} (${target.jamMulai}-${target.jamSelesai})? " +
                        "Status jadwal akan diubah menjadi Dibatalkan tanpa menghapus riwayat."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBatalConfirm(target.id)
                        pendingCancelJadwal = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseError)
                ) {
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

    SapphireBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
            FloatingPillBottomBar(
                isTentor = false,
                selectedTab = MainNavTab.JADWAL,
                jadwalBadgeCount = activeCount,
                onSelectTab = onSelectTab
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$activeCount jadwal aktif",
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateMuted
                    )
                    Text(
                        text = "Daftar Jadwal",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkDark
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = PureWhiteSurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    IconButton(onClick = onLoadJadwal) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Muat Ulang", tint = InkDark)
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Semua") + JadwalValidator.STATUS_OPTIONS) { status ->
                    val selected = selectedStatus == status
                    FilterChip(
                        selected = selected,
                        onClick = { selectedStatus = status },
                        label = {
                            Text(
                                text = status,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPill,
                            selectedLabelColor = Color.White,
                            containerColor = PureWhiteSurface,
                            labelColor = SlateMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = SubtleBorder
                        )
                    )
                }
            }

            if (!uiState.successMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.successMessage, type = BannerType.SUCCESS)
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            if (uiState.isLoading) {
                LoadingView(message = "Memuat daftar jadwal sesi...")
            } else if (displayedList.isEmpty()) {
                EmptyStateView(
                    message = "Belum ada jadwal sesi yang sesuai dengan filter saat ini.",
                    actionLabel = "Cari di Katalog",
                    onActionClick = { onSelectTab(MainNavTab.PROGRAM) }
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(displayedList, key = { it.id }) { jadwal ->
                        val canModify = (jadwal.statusSesi == "Menunggu" && !jadwal.isExpired) ||
                            (jadwal.statusSesi == "Terjadwal" && !jadwal.hasStarted)

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                        color = InkDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusSesiBadge(
                                        statusSesi = jadwal.statusSesi,
                                        isExpired = jadwal.isExpired
                                    )
                                }

                                Text(
                                    text = buildString {
                                        append(jadwal.namaTentor ?: "-")
                                        if (!jadwal.gelarAkademik.isNullOrBlank()) append(" (${jadwal.gelarAkademik})")
                                        if (jadwal.tentorId > 0) append(" • ${IdentityFormatter.formatTentorCode(jadwal.tentorId)}")
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkDark,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Rounded.CalendarMonth,
                                            contentDescription = null,
                                            tint = SlateMuted,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${formatTanggalPendek(jadwal.tanggal)} • ${jadwal.jamMulai} - ${jadwal.jamSelesai} WIB",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = IceBlueContainer
                                    ) {
                                        Text(
                                            text = jadwal.metodeBelajar,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = IndigoPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }

                                if (canModify) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onRescheduleClick(jadwal.id) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp),
                                            shape = RoundedCornerShape(22.dp),
                                            border = BorderStroke(1.dp, SubtleBorder)
                                        ) {
                                            Text("Ubah Jadwal", color = InkDark, fontWeight = FontWeight.SemiBold)
                                        }
                                        OutlinedButton(
                                            onClick = { pendingCancelJadwal = jadwal },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp),
                                            shape = RoundedCornerShape(22.dp),
                                            border = BorderStroke(1.dp, Color(0xFFFECDD3))
                                        ) {
                                            Text("Batalkan", color = RoseError, fontWeight = FontWeight.SemiBold)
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
}
