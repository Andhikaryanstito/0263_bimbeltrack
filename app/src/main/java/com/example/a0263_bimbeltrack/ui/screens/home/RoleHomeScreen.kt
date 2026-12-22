package com.example.a0263_bimbeltrack.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.ui.theme.AmberAccent
import com.example.a0263_bimbeltrack.ui.theme.AmberContainer
import com.example.a0263_bimbeltrack.ui.theme.IceBlueContainer
import com.example.a0263_bimbeltrack.ui.theme.IndigoDeep
import com.example.a0263_bimbeltrack.ui.theme.IndigoPrimary
import com.example.a0263_bimbeltrack.ui.theme.MintContainer
import com.example.a0263_bimbeltrack.ui.theme.SkyBlueAccent
import com.example.a0263_bimbeltrack.ui.theme.SkyBlueSoft
import com.example.a0263_bimbeltrack.ui.theme.TealPrimary

data class HomeMenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val onClick: () -> Unit
)

// Beranda modern terpisah per peran (Siswa & Tentor) dengan Hero Gradient, Grid 2x2 Berikon, dan Bottom Navigation Bar
@Composable
fun RoleHomeScreen(
    role: String,
    userName: String,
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

    val displayName = userName.ifBlank { if (isTentor) "Tentor" else "Siswa" }
    val avatarInitial = displayName.trim().firstOrNull()?.uppercase() ?: "B"

    val gradientColors = if (isTentor) {
        listOf(IndigoDeep, Color(0xFF155E75), TealPrimary)
    } else {
        listOf(IndigoDeep, SkyBlueAccent, SkyBlueSoft)
    }

    val menuItems = if (isTentor) {
        listOf(
            HomeMenuItem(
                title = "Profil Tentor",
                subtitle = "Gelar, keahlian & jadwal ketersediaan",
                icon = Icons.Rounded.Badge,
                iconTint = IndigoPrimary,
                iconBg = IceBlueContainer,
                onClick = onOpenProfilTentor
            ),
            HomeMenuItem(
                title = "Kelola Program",
                subtitle = "Tambah, ubah & hapus katalog bimbel",
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                iconTint = SkyBlueAccent,
                iconBg = Color(0xFFDBEAFE),
                onClick = onOpenKelolaProgram
            ),
            HomeMenuItem(
                title = "Jadwal Masuk",
                subtitle = "Konfirmasi, cari Siswa & batalkan sesi",
                icon = Icons.Rounded.CalendarMonth,
                iconTint = TealPrimary,
                iconBg = MintContainer,
                onClick = onOpenJadwalMasukTentor
            ),
            HomeMenuItem(
                title = "Presensi & Evaluasi",
                subtitle = "Riwayat kehadiran & perbarui nilai",
                icon = Icons.AutoMirrored.Rounded.Assignment,
                iconTint = AmberAccent,
                iconBg = AmberContainer,
                onClick = onOpenRiwayatEvaluasiTentor
            )
        )
    } else {
        listOf(
            HomeMenuItem(
                title = "Katalog Program",
                subtitle = "Cari layanan & lihat profil Tentor",
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                iconTint = IndigoPrimary,
                iconBg = IceBlueContainer,
                onClick = onOpenKatalogProgram
            ),
            HomeMenuItem(
                title = "Jadwal Sesi",
                subtitle = "Pantau 5 status, reschedule & batal",
                icon = Icons.Rounded.CalendarMonth,
                iconTint = SkyBlueAccent,
                iconBg = Color(0xFFDBEAFE),
                onClick = onOpenDaftarJadwalSiswa
            ),
            HomeMenuItem(
                title = "Riwayat Evaluasi",
                subtitle = "Lihat kehadiran & nilai baca-saja",
                icon = Icons.AutoMirrored.Rounded.Assignment,
                iconTint = TealPrimary,
                iconBg = MintContainer,
                onClick = onOpenRiwayatEvaluasiSiswa
            ),
            HomeMenuItem(
                title = "Laporan PDF",
                subtitle = "Unduh & buka laporan belajar lokal",
                icon = Icons.Rounded.PictureAsPdf,
                iconTint = AmberAccent,
                iconBg = AmberContainer,
                onClick = onOpenLaporanPdfSiswa
            )
        )
    }

    // Dialog konfirmasi sebelum keluar dari sesi akun
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari BimbelTrack?") },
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Rounded.Home, contentDescription = "Beranda") },
                    label = { Text("Beranda") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = if (isTentor) onOpenKelolaProgram else onOpenKatalogProgram,
                    icon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = "Program") },
                    label = { Text("Program") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = if (isTentor) onOpenJadwalMasukTentor else onOpenDaftarJadwalSiswa,
                    icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = "Jadwal") },
                    label = { Text("Jadwal") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = if (isTentor) onOpenRiwayatEvaluasiTentor else onOpenRiwayatEvaluasiSiswa,
                    icon = { Icon(Icons.AutoMirrored.Rounded.Assignment, contentDescription = "Evaluasi") },
                    label = { Text("Evaluasi") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Header bergradasi lembut dengan avatar inisial, sapaan, badge peran, dan tombol logout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Brush.linearGradient(colors = gradientColors))
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = avatarInitial,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Halo, selamat datang",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Tombol keluar berbentuk ikon lingkaran lembut di pojok kanan atas
                        IconButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Keluar",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isTentor) "Peran Tentor Pengajar" else "Peran Siswa Privat 1-on-1",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            // Kartu panduan singkat melayang di bawah hero header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-18).dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isTentor) "Siap Mengajar Hari Ini?" else "Siap Belajar Hari Ini?",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isTentor) {
                                "Pastikan profil & ketersediaan sudah lengkap sebelum menambahkan program bimbingan."
                            } else {
                                "Pilih program dari katalog, ajukan jadwal privat, dan pantau hasil evaluasi Anda."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Menu Utama",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                // Grid 2x2 menu kartu berikon warna lembut
                menuItems.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            MenuGridCard(
                                item = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Kartu khusus Laporan PDF Rekap Mengajar untuk Tentor (menu ke-5)
                if (isTentor) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenLaporanPdfTentor() },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFFEE2E2)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Unduh Rekap Mengajar (PDF)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Ekspor daftar Siswa & jumlah sesi terlaksana ke PDF lokal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MenuGridCard(
    item: HomeMenuItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(142.dp)
            .clickable { item.onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(item.iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}
