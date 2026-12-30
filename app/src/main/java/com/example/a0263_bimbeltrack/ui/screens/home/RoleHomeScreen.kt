package com.example.a0263_bimbeltrack.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a0263_bimbeltrack.data.model.CatatanEvaluasi
import com.example.a0263_bimbeltrack.data.model.JadwalSesi
import com.example.a0263_bimbeltrack.domain.util.IdentityFormatter
import com.example.a0263_bimbeltrack.ui.components.EvaluasiSparkline
import com.example.a0263_bimbeltrack.ui.components.FloatingPillBottomBar
import com.example.a0263_bimbeltrack.ui.components.InitialsAvatar
import com.example.a0263_bimbeltrack.ui.components.MainNavTab
import com.example.a0263_bimbeltrack.ui.components.SapphireBackdrop
import com.example.a0263_bimbeltrack.ui.components.formatTanggalPendek
import com.example.a0263_bimbeltrack.ui.theme.AmberAccent
import com.example.a0263_bimbeltrack.ui.theme.AmberContainer
import com.example.a0263_bimbeltrack.ui.theme.BadgeRed
import com.example.a0263_bimbeltrack.ui.theme.IceBlueContainer
import com.example.a0263_bimbeltrack.ui.theme.IndigoDeep
import com.example.a0263_bimbeltrack.ui.theme.IndigoPrimary
import com.example.a0263_bimbeltrack.ui.theme.InkDark
import com.example.a0263_bimbeltrack.ui.theme.NavyPill
import com.example.a0263_bimbeltrack.ui.theme.PureWhiteSurface
import com.example.a0263_bimbeltrack.ui.theme.SkyBlueAccent
import com.example.a0263_bimbeltrack.ui.theme.SkyBlueSoft
import com.example.a0263_bimbeltrack.ui.theme.SlateMuted
import com.example.a0263_bimbeltrack.ui.theme.StatusBarIconStyle
import com.example.a0263_bimbeltrack.ui.theme.SubtleBorder
import com.example.a0263_bimbeltrack.ui.theme.TealPrimary
import java.util.Locale

// Beranda modern terpadu Sculpted Sapphire (Siswa & Tentor seragam) — 100% data riil & patuh SRS
@Composable
fun RoleHomeScreen(
    role: String,
    userId: Int = 0,
    userName: String,
    tentorProfilId: Int = 0,
    isProfilComplete: Boolean = false,
    jadwalList: List<JadwalSesi> = emptyList(),
    evaluasiList: List<CatatanEvaluasi> = emptyList(),
    programCount: Int = 0,
    onOpenKatalogProgram: () -> Unit = {},
    onOpenDaftarJadwalSiswa: () -> Unit = {},
    onOpenRiwayatEvaluasiSiswa: () -> Unit = {},
    onOpenLaporanPdfSiswa: () -> Unit = {},
    onOpenProfilTentor: () -> Unit = {},
    onOpenKelolaProgram: () -> Unit = {},
    onOpenJadwalMasukTentor: () -> Unit = {},
    onOpenRiwayatEvaluasiTentor: () -> Unit = {},
    onOpenLaporanPdfTentor: () -> Unit = {},
    onLogoutClick: () -> Unit
) {
    val isTentor = role == "tentor"
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Latar belakang header terang -> ikon status bar gelap & tajam
    StatusBarIconStyle(darkIcons = true)

    val displayName = userName.ifBlank { if (isTentor) "Tentor" else "Siswa" }
    val userCode = if (isTentor) {
        IdentityFormatter.formatTentorCode(if (tentorProfilId > 0) tentorProfilId else userId)
    } else {
        IdentityFormatter.formatSiswaCode(userId)
    }

    // Perhitungan metrik 100% riil dari state API (tanpa data palsu)
    val pendingRequests = remember(jadwalList) {
        jadwalList.filter { it.statusSesi == "Menunggu" && !it.isExpired }
            .sortedBy { "${it.tanggal} ${it.jamMulai}" }
    }
    val scheduledUpcoming = remember(jadwalList) {
        jadwalList.filter { it.statusSesi == "Terjadwal" && !it.hasEnded }
            .sortedBy { "${it.tanggal} ${it.jamMulai}" }
    }
    val activeSiswaJadwal = remember(jadwalList) {
        jadwalList.filter {
            (it.statusSesi == "Menunggu" && !it.isExpired) ||
                (it.statusSesi == "Terjadwal" && !it.hasEnded)
        }.sortedBy { "${it.tanggal} ${it.jamMulai}" }
    }
    val readyToEvaluate = remember(jadwalList) {
        jadwalList.firstOrNull { it.statusSesi == "Terjadwal" && it.hasEnded }
    }
    val heroJadwal = scheduledUpcoming.firstOrNull() ?: readyToEvaluate
    val nextAgenda = when {
        scheduledUpcoming.size > 1 -> scheduledUpcoming[1]
        pendingRequests.isNotEmpty() && heroJadwal != null -> pendingRequests.first()
        else -> null
    }

    val hadirEvaluasi = remember(evaluasiList) {
        evaluasiList
            .filter { it.statusKehadiran == "Hadir" && it.nilaiLatihan != null }
            .sortedBy { "${it.tanggalSesi ?: it.tanggalEvaluasi} ${it.jamMulai ?: ""}" }
    }
    val sparklineScores = remember(hadirEvaluasi) {
        hadirEvaluasi.takeLast(6).mapNotNull { it.nilaiLatihan }
    }
    val rataRataNilai = remember(hadirEvaluasi) {
        if (hadirEvaluasi.isEmpty()) null else hadirEvaluasi.mapNotNull { it.nilaiLatihan }.average()
    }
    val totalSelesai = evaluasiList.size
    val totalSiswaUnik = remember(evaluasiList) {
        evaluasiList.map { it.siswaId }.filter { it > 0 }.toSet().size
    }

    val heroGradient = listOf(IndigoDeep, SkyBlueAccent, TealPrimary)

    // Dialog konfirmasi sebelum keluar dari sesi akun (SRS REQ-4)
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari BimbelTrack?", fontWeight = FontWeight.Bold) },
            text = { Text("Sesi login Anda pada perangkat ini akan diakhiri. Anda dapat masuk kembali kapan saja.") },
            confirmButton = {
                Button(onClick = {
                    showLogoutDialog = false
                    onLogoutClick()
                }) {
                    Text("Ya, Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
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
                isTentor = isTentor,
                selectedTab = MainNavTab.BERANDA,
                jadwalBadgeCount = if (isTentor) pendingRequests.size else activeSiswaJadwal.size,
                onSelectTab = { tab ->
                    when (tab) {
                        MainNavTab.BERANDA -> Unit
                        MainNavTab.PROGRAM -> if (isTentor) onOpenKelolaProgram() else onOpenKatalogProgram()
                        MainNavTab.JADWAL -> if (isTentor) onOpenJadwalMasukTentor() else onOpenDaftarJadwalSiswa()
                        MainNavTab.EVALUASI -> if (isTentor) onOpenRiwayatEvaluasiTentor() else onOpenRiwayatEvaluasiSiswa()
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // --- HEADER BERSIH PUTIH (Avatar inisial tanpa centang verifikasi + kode dinamis + status profil + Logout) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = isTentor) { onOpenProfilTentor() }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InitialsAvatar(
                        name = displayName,
                        backgroundColor = IndigoPrimary,
                        size = 44.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isTentor) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Buka Profil Tentor",
                                    tint = SlateMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = userCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isTentor) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isProfilComplete) IceBlueContainer else AmberContainer,
                            modifier = Modifier.clickable { onOpenProfilTentor() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (isProfilComplete) IndigoPrimary else AmberAccent)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isProfilComplete) "Profil Lengkap" else "Lengkapi Profil",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isProfilComplete) IndigoDeep else Color(0xFFB45309),
                                    maxLines = 1
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = IceBlueContainer
                        ) {
                            Text(
                                text = "Siswa 1-on-1",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = IndigoDeep,
                                maxLines = 1
                            )
                        }
                    }

                    IconButton(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PureWhiteSurface)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Keluar",
                            tint = InkDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // --- BAGIAN SESI TERDEKAT ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sesi Terdekat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
                Text(
                    text = "Semua Jadwal →",
                    style = MaterialTheme.typography.labelLarge,
                    color = IndigoPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable {
                        if (isTentor) onOpenJadwalMasukTentor() else onOpenDaftarJadwalSiswa()
                    }
                )
            }

            // Hero Card Gradasi Biru-Teal dengan aksen Opsi 8: Luxury Precision Lines
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(colors = heroGradient))
            ) {
                HeroPrecisionLinesOverlay(modifier = Modifier.matchParentSize())
                Box(modifier = Modifier.padding(18.dp)) {
                if (heroJadwal != null) {
                    val partnerLine = if (isTentor) {
                        "${heroJadwal.namaSiswa ?: "Siswa"} • ${IdentityFormatter.formatSiswaCode(heroJadwal.siswaId)} • ${heroJadwal.metodeBelajar}"
                    } else {
                        "${heroJadwal.namaTentor ?: "Tentor"} • ${IdentityFormatter.formatTentorCode(heroJadwal.tentorId)} • ${heroJadwal.metodeBelajar}"
                    }
                    val heroCtaLabel = when {
                        isTentor && heroJadwal.hasEnded -> "Catat Evaluasi"
                        else -> "Lihat Jadwal"
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "${heroJadwal.jamMulai} - ${heroJadwal.jamSelesai} WIB",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = NavyPill.copy(alpha = 0.72f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF34D399))
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${formatTanggalPendek(heroJadwal.tanggal)} • ${heroJadwal.statusSesi}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = heroJadwal.namaProgram ?: "Sesi Bimbingan",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = partnerLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = {
                                if (isTentor) onOpenJadwalMasukTentor() else onOpenDaftarJadwalSiswa()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PureWhiteSurface,
                                contentColor = InkDark
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = IndigoPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(heroCtaLabel, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isTentor) "Belum Ada Sesi Terjadwal" else "Siap Belajar Hari Ini?",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (isTentor) {
                                "Setujui pengajuan jadwal masuk atau pastikan profil & program Anda sudah siap."
                            } else {
                                "Pilih program bimbingan privat 1-on-1 dari katalog dan ajukan jadwal sesuai waktu Anda."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Button(
                            onClick = {
                                if (isTentor) {
                                    if (isProfilComplete) onOpenJadwalMasukTentor() else onOpenProfilTentor()
                                } else {
                                    onOpenKatalogProgram()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PureWhiteSurface,
                                contentColor = InkDark
                            )
                        ) {
                            Text(
                                text = when {
                                    isTentor && !isProfilComplete -> "Lengkapi Profil Tentor"
                                    isTentor -> "Cek Jadwal Masuk"
                                    else -> "Jelajahi Katalog Program"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                }
            }

            // Strip Agenda Berikutnya (muncul bila ada jadwal aktif ke-2 atau pengajuan Menunggu)
            if (nextAgenda != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (isTentor) onOpenJadwalMasukTentor() else onOpenDaftarJadwalSiswa()
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhiteSurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(26.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SkyBlueAccent)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = nextAgenda.jamMulai,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = InkDark
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val partnerShort = if (isTentor) nextAgenda.namaSiswa else nextAgenda.namaTentor
                        Text(
                            text = "${nextAgenda.namaProgram ?: "Sesi"} • ${partnerShort ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = IceBlueContainer
                        ) {
                            Text(
                                text = nextAgenda.metodeBelajar,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = IndigoPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // --- BENTO GRID "RINGKASAN & AKSI" ---
            Text(
                text = "Ringkasan & Aksi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkDark
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Kolom Kiri Tinggi: Permintaan Menunggu (Tentor) atau Jadwal Aktif (Siswa)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            if (isTentor) onOpenJadwalMasukTentor() else onOpenDaftarJadwalSiswa()
                        },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = PureWhiteSurface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, Color(0xFFD6E0EF))
                ) {
                    val leftCount = if (isTentor) pendingRequests.size else activeSiswaJadwal.size
                    val previewList = if (isTentor) pendingRequests else activeSiswaJadwal
                    val firstItem = previewList.firstOrNull()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isTentor && leftCount > 0 -> BadgeRed
                                    isTentor -> SlateMuted.copy(alpha = 0.18f)
                                    else -> IndigoPrimary
                                }
                            ) {
                                Text(
                                    text = if (isTentor) "$leftCount Menunggu" else "$leftCount Aktif",
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTentor && leftCount == 0) InkDark else Color.White,
                                    maxLines = 1
                                )
                            }

                            Text(
                                text = if (isTentor) "Jadwal Masuk" else "Jadwal Sesi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isTentor) {
                                    if (leftCount > 0) "Konfirmasi permintaan siswa" else "Belum ada pengajuan baru"
                                } else {
                                    if (leftCount > 0) "Pantau status & ubah waktu" else "Belum ada jadwal aktif"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (firstItem != null) {
                                val firstName = if (isTentor) {
                                    firstItem.namaSiswa ?: "Siswa"
                                } else {
                                    firstItem.namaTentor ?: "Tentor"
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFEFF6FF),
                                    border = BorderStroke(1.dp, Color(0xFFDBEAFE))
                                ) {
                                    Text(
                                        text = "${firstName.substringBefore(" ")} • ${formatTanggalPendek(firstItem.tanggal).substringBeforeLast(" ")}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        fontSize = 11.sp,
                                        color = InkDark,
                                        fontWeight = FontWeight.Medium,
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
                                Row {
                                    previewList.take(2).forEachIndexed { idx, item ->
                                        val nm = if (isTentor) item.namaSiswa ?: "S" else item.namaTentor ?: "T"
                                        InitialsAvatar(
                                            name = nm,
                                            backgroundColor = if (idx == 0) IndigoPrimary else SkyBlueSoft,
                                            size = 26.dp,
                                            modifier = Modifier.offset(x = (-6 * idx).dp)
                                        )
                                    }
                                    if (previewList.size > 2) {
                                        Box(
                                            modifier = Modifier
                                                .offset(x = (-12).dp)
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(PureWhiteSurface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "+${previewList.size - 2}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = IndigoPrimary
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(NavyPill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Lihat jadwal",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Kolom Kanan: 2 Kartu Bertumpuk (Evaluasi + Sparkline, & Program/Katalog)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Kanan Atas: Evaluasi + Sparkline Riil
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isTentor) onOpenRiwayatEvaluasiTentor() else onOpenRiwayatEvaluasiSiswa()
                            },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, Color(0xFFD6E0EF))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            EvaluasiSparkline(
                                scores = sparklineScores,
                                isTentor = isTentor
                            )
                            Text(
                                text = if (isTentor) "Evaluasi Siswa" else "Evaluasi Belajar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (rataRataNilai != null) {
                                    "${String.format(Locale.US, "%.1f", rataRataNilai)} Rata-rata"
                                } else {
                                    "Belum ada nilai"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F766E),
                                maxLines = 1
                            )
                            Text(
                                text = if (isTentor) {
                                    "$totalSelesai Selesai • $totalSiswaUnik Siswa"
                                } else {
                                    "$totalSelesai Sesi Selesai"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Kanan Bawah: Kelola Program (Tentor) atau Katalog Program (Siswa)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isTentor) onOpenKelolaProgram() else onOpenKatalogProgram()
                            },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = PureWhiteSurface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, Color(0xFFD6E0EF))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(IceBlueContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = IndigoPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = if (isTentor) "Kelola Program" else "Katalog Program",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$programCount Program",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = IndigoPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // --- KARTU LEBAR BAWAH: UNDUH LAPORAN PDF ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (isTentor) onOpenLaporanPdfTentor() else onOpenLaporanPdfSiswa()
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, Color(0xFFD6E0EF))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFEE2E2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = null,
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isTentor) "Unduh Rekap Mengajar (PDF)" else "Unduh Laporan Belajar (PDF)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isTentor) {
                                "Laporan sesi & nilai siswa"
                            } else {
                                "Riwayat sesi, kehadiran & nilai"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(IceBlueContainer.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Unduh PDF",
                            tint = IndigoPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // --- RINGKASAN AKTIVITAS SINGKAT (100% data riil agar tata letak seimbang sampai bawah) ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, Color(0xFFD6E0EF))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isTentor) "Ringkasan Mengajar" else "Ringkasan Belajar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = InkDark
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniStatTile(
                            label = "Total Jadwal",
                            value = jadwalList.size.toString(),
                            containerColor = Color(0xFFEFF6FF),
                            valueColor = IndigoPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatTile(
                            label = "Hadir Bernilai",
                            value = hadirEvaluasi.size.toString(),
                            containerColor = Color(0xFFECFDF5),
                            valueColor = Color(0xFF0F766E),
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatTile(
                            label = if (isTentor) "Siswa Unik" else "Program",
                            value = if (isTentor) totalSiswaUnik.toString() else programCount.toString(),
                            containerColor = Color(0xFFEEF2FF),
                            valueColor = Color(0xFF3730A3),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    containerColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Dekorasi Canvas murni bergaya Opsi 8 (Luxury Precision Lines) pada Hero Card Beranda
@Composable
private fun HeroPrecisionLinesOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Sorotan bidang kaca diagonal lembut dari kanan-atas menuju kanan-bawah
        val beamPath = Path().apply {
            moveTo(w * 0.48f, 0f)
            lineTo(w * 0.86f, 0f)
            lineTo(w * 1.04f, h)
            lineTo(w * 0.68f, h)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.13f),
                    Color.White.copy(alpha = 0.02f)
                ),
                start = Offset(w * 0.52f, 0f),
                end = Offset(w * 0.96f, h)
            )
        )

        // 2. Bidang prismatik tipis sekunder di sudut kanan atas
        val secondaryBeam = Path().apply {
            moveTo(w * 0.78f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.68f)
            close()
        }
        drawPath(
            path = secondaryBeam,
            color = Color.White.copy(alpha = 0.06f)
        )

        // 3. Dua garis lengkung presisi tipis di sisi kanan
        val arc1 = Path().apply {
            moveTo(w * 0.56f, h * 0.95f)
            quadraticTo(w * 0.78f, h * 0.22f, w * 1.05f, h * 0.18f)
        }
        drawPath(
            path = arc1,
            color = Color.White.copy(alpha = 0.22f),
            style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
        )

        val arc2 = Path().apply {
            moveTo(w * 0.66f, h * 1.05f)
            quadraticTo(w * 0.84f, h * 0.36f, w * 1.06f, h * 0.34f)
        }
        drawPath(
            path = arc2,
            color = Color.White.copy(alpha = 0.14f),
            style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
        )

        // 4. Titik-titik presisi tipis (sparse dot grid) di sisi kanan
        val cols = 5
        val rows = 4
        val startX = w * 0.72f
        val startY = h * 0.26f
        val gapX = 16.dp.toPx()
        val gapY = 14.dp.toPx()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val alpha = 0.08f + (c * 0.028f)
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = 1.4.dp.toPx(),
                    center = Offset(startX + c * gapX + (r * 4.dp.toPx()), startY + r * gapY)
                )
            }
        }

        // 5. Satu aksen sparkle 4-sudut kecil berkilau lembut di kanan atas
        val sx = w * 0.77f
        val sy = h * 0.26f
        val sr = 6.dp.toPx()
        val inner = sr * 0.28f
        val starPath = Path().apply {
            moveTo(sx, sy - sr)
            lineTo(sx + inner, sy - inner)
            lineTo(sx + sr, sy)
            lineTo(sx + inner, sy + inner)
            lineTo(sx, sy + sr)
            lineTo(sx - inner, sy + inner)
            lineTo(sx - sr, sy)
            lineTo(sx - inner, sy - inner)
            close()
        }
        drawPath(
            path = starPath,
            color = Color.White.copy(alpha = 0.55f)
        )
    }
}
