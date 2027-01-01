package com.example.a0263_bimbeltrack.ui.screens.tentor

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
import com.example.a0263_bimbeltrack.ui.components.CompactSearchBarRow
import com.example.a0263_bimbeltrack.ui.components.EmptyStateView
import com.example.a0263_bimbeltrack.ui.components.FloatingPillBottomBar
import com.example.a0263_bimbeltrack.ui.components.LoadingView
import com.example.a0263_bimbeltrack.ui.components.MainNavTab
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.components.SapphireBackdrop
import com.example.a0263_bimbeltrack.ui.components.StatusSesiBadge
import com.example.a0263_bimbeltrack.ui.components.formatTanggalPendek
import com.example.a0263_bimbeltrack.ui.theme.AmberContainer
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

private enum class TentorJadwalAction {
    SETUJUI,
    TOLAK,
    BATALKAN
}

// Layar Jadwal Masuk Tentor bergaya Sculpted Sapphire (Biru-Hijau) dengan 5 status exact SRS & transaksi anti-bentrok
@Composable
fun DaftarJadwalTentorScreen(
    uiState: JadwalUiState,
    onLoadJadwal: (String) -> Unit,
    onKonfirmasiStatus: (jadwalId: Int, statusBaru: String) -> Unit,
    onBatalkanSesi: (jadwalId: Int) -> Unit,
    onCatatEvaluasiClick: (jadwalId: Int) -> Unit,
    onSelectTab: (MainNavTab) -> Unit = {},
    onBackClick: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf(uiState.searchQuery) }
    var selectedStatus by rememberSaveable { mutableStateOf("Semua") }
    var selectedAction by remember { mutableStateOf<Pair<JadwalSesi, TentorJadwalAction>?>(null) }

    StatusBarIconStyle(darkIcons = true)

    val pendingActiveCount = remember(uiState.jadwalList) {
        uiState.jadwalList.count { it.statusSesi == "Menunggu" && !it.isExpired }
    }

    val displayedList = remember(uiState.jadwalList, selectedStatus) {
        val sorted = JadwalValidator.sortPrioritas(uiState.jadwalList)
        if (selectedStatus == "Semua") sorted else sorted.filter { it.statusSesi == selectedStatus }
    }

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
                "Pengajuan dari ${target.namaSiswa ?: "Siswa"} pada ${formatTanggalPendek(target.tanggal)} (${target.jamMulai}-${target.jamSelesai}) akan berstatus Terjadwal."
            TentorJadwalAction.TOLAK ->
                "Pengajuan dari ${target.namaSiswa ?: "Siswa"} pada ${formatTanggalPendek(target.tanggal)} akan berstatus Ditolak."
            TentorJadwalAction.BATALKAN ->
                "Sesi terjadwal bersama ${target.namaSiswa ?: "Siswa"} pada ${formatTanggalPendek(target.tanggal)} akan diubah menjadi Dibatalkan."
        }

        AlertDialog(
            onDismissRequest = { selectedAction = null },
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = { Text(description) },
            confirmButton = {
                Button(
                    onClick = {
                        when (action) {
                            TentorJadwalAction.SETUJUI -> onKonfirmasiStatus(target.id, "Terjadwal")
                            TentorJadwalAction.TOLAK -> onKonfirmasiStatus(target.id, "Ditolak")
                            TentorJadwalAction.BATALKAN -> onBatalkanSesi(target.id)
                        }
                        selectedAction = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (action == TentorJadwalAction.SETUJUI) IndigoPrimary else RoseError
                    )
                ) {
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

    SapphireBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
            FloatingPillBottomBar(
                isTentor = true,
                selectedTab = MainNavTab.JADWAL,
                jadwalBadgeCount = pendingActiveCount,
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
                        text = "$pendingActiveCount permintaan menunggu",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (pendingActiveCount > 0) RoseError else SlateMuted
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
                    IconButton(onClick = { onLoadJadwal(searchQuery) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Muat Ulang", tint = InkDark)
                    }
                }
            }

            CompactSearchBarRow(
                query = searchQuery,
                placeholder = "Cari nama siswa...",
                onQueryChange = { searchQuery = it },
                onSearch = { onLoadJadwal(searchQuery) },
                onClear = {
                    searchQuery = ""
                    onLoadJadwal("")
                }
            )

            // Filter Chips horizontal scroll — 5 status exact SRS
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Semua") + JadwalValidator.STATUS_OPTIONS) { status ->
                    val selected = selectedStatus == status
                    val label = if (status == "Menunggu" && pendingActiveCount > 0) {
                        "Menunggu ($pendingActiveCount)"
                    } else {
                        status
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { selectedStatus = status },
                        label = {
                            Text(
                                text = label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (status == "Menunggu") AmberContainer else NavyPill,
                            selectedLabelColor = if (status == "Menunggu") Color(0xFF92400E) else Color.White,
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
                LoadingView(message = "Memuat daftar jadwal masuk...")
            } else if (displayedList.isEmpty()) {
                EmptyStateView(
                    message = "Belum ada jadwal masuk yang sesuai dengan filter atau kata kunci."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(displayedList, key = { it.id }) { jadwal ->
                        val canConfirm = jadwal.statusSesi == "Menunggu" && !jadwal.isExpired
                        val canCancel = jadwal.statusSesi == "Terjadwal" && !jadwal.hasStarted
                        val canEvaluate = jadwal.statusSesi == "Terjadwal" && jadwal.hasEnded
                        val isTerjadwalWaitingEnd = jadwal.statusSesi == "Terjadwal" && !jadwal.hasEnded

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

                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "${jadwal.namaSiswa ?: "Siswa"} • ${IdentityFormatter.formatSiswaCode(jadwal.siswaId)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = InkDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!jadwal.emailSiswa.isNullOrBlank()) {
                                        Text(
                                            text = jadwal.emailSiswa,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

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

                                if (canConfirm) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                selectedAction = jadwal to TentorJadwalAction.TOLAK
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(42.dp),
                                            shape = RoundedCornerShape(22.dp),
                                            border = BorderStroke(1.dp, Color(0xFFFECDD3))
                                        ) {
                                            Text("Tolak", color = RoseError, fontWeight = FontWeight.SemiBold)
                                        }
                                        Button(
                                            onClick = {
                                                selectedAction = jadwal to TentorJadwalAction.SETUJUI
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(42.dp),
                                            shape = RoundedCornerShape(22.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                                        ) {
                                            Text("Setujui", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                if (canEvaluate || isTerjadwalWaitingEnd) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (canEvaluate) {
                                            Spacer(modifier = Modifier.weight(1f))
                                            Button(
                                                onClick = { onCatatEvaluasiClick(jadwal.id) },
                                                shape = RoundedCornerShape(22.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                                                modifier = Modifier.height(40.dp)
                                            ) {
                                                Text("Catat Evaluasi", fontWeight = FontWeight.SemiBold)
                                            }
                                        } else {
                                            Text(
                                                text = if (jadwal.hasStarted) {
                                                    "Sesi berlangsung • evaluasi setelah selesai"
                                                } else {
                                                    "Evaluasi terbuka setelah jam selesai"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SlateMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (canCancel) {
                                                OutlinedButton(
                                                    onClick = {
                                                        selectedAction = jadwal to TentorJadwalAction.BATALKAN
                                                    },
                                                    shape = RoundedCornerShape(22.dp),
                                                    border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                    modifier = Modifier.height(36.dp)
                                                ) {
                                                    Text("Batalkan Sesi", color = RoseError, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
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
    }
}
