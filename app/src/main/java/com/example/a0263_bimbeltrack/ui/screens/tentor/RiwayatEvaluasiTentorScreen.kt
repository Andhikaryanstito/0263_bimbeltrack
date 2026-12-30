package com.example.a0263_bimbeltrack.ui.screens.tentor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a0263_bimbeltrack.domain.util.IdentityFormatter
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.CompactSearchBarRow
import com.example.a0263_bimbeltrack.ui.components.EmptyStateView
import com.example.a0263_bimbeltrack.ui.components.FloatingPillBottomBar
import com.example.a0263_bimbeltrack.ui.components.LoadingView
import com.example.a0263_bimbeltrack.ui.components.MainNavTab
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.components.SapphireBackdrop
import com.example.a0263_bimbeltrack.ui.components.StatusKehadiranBadge
import com.example.a0263_bimbeltrack.ui.components.formatTanggalPendek
import com.example.a0263_bimbeltrack.ui.theme.IceBlueContainer
import com.example.a0263_bimbeltrack.ui.theme.IndigoDeep
import com.example.a0263_bimbeltrack.ui.theme.IndigoPrimary
import com.example.a0263_bimbeltrack.ui.theme.InkDark
import com.example.a0263_bimbeltrack.ui.theme.PureWhiteSurface
import com.example.a0263_bimbeltrack.ui.theme.SkyBlueAccent
import com.example.a0263_bimbeltrack.ui.theme.SlateMuted
import com.example.a0263_bimbeltrack.ui.theme.SoftSurfaceVariant
import com.example.a0263_bimbeltrack.ui.theme.StatusBarIconStyle
import com.example.a0263_bimbeltrack.ui.theme.SubtleBorder
import com.example.a0263_bimbeltrack.ui.theme.TealPrimary
import com.example.a0263_bimbeltrack.ui.viewmodel.EvaluasiUiState
import java.util.Locale

// Layar Evaluasi Mengajar Tentor bergaya Sculpted Sapphire dengan ringkasan rata-rata jujur, PDF shortcut, & Email Siswa
@Composable
fun RiwayatEvaluasiTentorScreen(
    uiState: EvaluasiUiState,
    jadwalBadgeCount: Int = 0,
    onLoadEvaluasi: (String) -> Unit,
    onEditEvaluasiClick: (jadwalSesiId: Int, evaluasiId: Int) -> Unit,
    onOpenPdfClick: () -> Unit = {},
    onSelectTab: (MainNavTab) -> Unit = {},
    onBackClick: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf(uiState.searchQuery) }

    StatusBarIconStyle(darkIcons = true)

    val hadirScores = remember(uiState.evaluasiList) {
        uiState.evaluasiList
            .filter { it.statusKehadiran == "Hadir" && it.nilaiLatihan != null }
            .mapNotNull { it.nilaiLatihan }
    }
    val avgNilai = if (hadirScores.isNotEmpty()) hadirScores.average() else null

    LaunchedEffect(Unit) {
        onLoadEvaluasi(searchQuery)
    }

    SapphireBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
            FloatingPillBottomBar(
                isTentor = true,
                selectedTab = MainNavTab.EVALUASI,
                jadwalBadgeCount = jadwalBadgeCount,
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
                        text = "Presensi & nilai latihan",
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateMuted
                    )
                    Text(
                        text = "Evaluasi Mengajar",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkDark
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = IceBlueContainer,
                    border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                    modifier = Modifier.clickable { onOpenPdfClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = "Buka Rekap PDF",
                            tint = IndigoPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("PDF", fontWeight = FontWeight.Bold, color = IndigoPrimary, fontSize = 12.sp)
                    }
                }
            }

            // Kartu Ringkasan Rata-Rata Nilai (hanya menghitung sesi Hadir bernilai!)
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(IndigoDeep, SkyBlueAccent, TealPrimary)))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Rata-rata Nilai Latihan",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = avgNilai?.let { String.format(Locale.US, "%.1f", it) } ?: "-",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Dari ${hadirScores.size} sesi Hadir bernilai • ${uiState.evaluasiList.size} total sesi",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                }
            }

            CompactSearchBarRow(
                query = searchQuery,
                placeholder = "Cari nama siswa atau program...",
                onQueryChange = { searchQuery = it },
                onSearch = { onLoadEvaluasi(searchQuery) },
                onClear = {
                    searchQuery = ""
                    onLoadEvaluasi("")
                }
            )

            if (!uiState.successMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.successMessage, type = BannerType.SUCCESS)
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            if (uiState.isLoading) {
                LoadingView(message = "Memuat riwayat evaluasi mengajar...")
            } else if (uiState.evaluasiList.isEmpty()) {
                EmptyStateView(
                    message = "Belum ada riwayat evaluasi. Catat evaluasi melalui menu Jadwal pada sesi Terjadwal yang telah selesai."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(uiState.evaluasiList, key = { it.id }) { item ->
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
                                        text = item.namaProgram ?: "Sesi #${item.jadwalSesiId}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = InkDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusKehadiranBadge(statusKehadiran = item.statusKehadiran)
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = "${item.namaSiswa ?: "-"} • ${IdentityFormatter.formatSiswaCode(item.siswaId)} • ${formatTanggalPendek(item.tanggalSesi ?: item.tanggalEvaluasi)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!item.emailSiswa.isNullOrBlank()) {
                                        Text(
                                            text = item.emailSiswa,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (item.statusKehadiran == "Hadir") IceBlueContainer else SoftSurfaceVariant
                                ) {
                                    Text(
                                        text = "Nilai Latihan: ${item.nilaiLatihan?.toString() ?: "-"}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (item.statusKehadiran == "Hadir") IndigoPrimary else SlateMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = "Catatan: ${item.catatanEvaluasi?.ifBlank { "-" } ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clickable { onEditEvaluasiClick(item.jadwalSesiId, item.id) }
                                            .padding(vertical = 4.dp, horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = null,
                                            tint = IndigoPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Perbarui Evaluasi",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = IndigoPrimary
                                        )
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
