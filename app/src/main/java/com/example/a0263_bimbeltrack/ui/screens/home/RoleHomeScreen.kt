package com.example.a0263_bimbeltrack.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class HomeMenuItem(
    val title: String,
    val subtitle: String,
    val onClick: (() -> Unit)? = null
)

/**
 * Beranda terpisah per peran (Menu Siswa & Menu Tentor) sesuai SRS REQ-4 & Bab 4.1.
 */
@Composable
fun RoleHomeScreen(
    role: String,
    userName: String,
    onOpenKatalogProgram: () -> Unit = {},
    onOpenDaftarJadwalSiswa: () -> Unit = {},
    onOpenRiwayatEvaluasiSiswa: () -> Unit = {},
    onOpenProfilTentor: () -> Unit = {},
    onOpenKelolaProgram: () -> Unit = {},
    onOpenJadwalMasukTentor: () -> Unit = {},
    onOpenRiwayatEvaluasiTentor: () -> Unit = {},
    onLogoutClick: () -> Unit
) {
    val isTentor = role == "tentor"
    val menuItems = if (isTentor) {
        listOf(
            HomeMenuItem(
                title = "Profil & Jadwal Ketersediaan Tentor",
                subtitle = "Atur gelar, keahlian mapel, panduan jadwal, dan kontak",
                onClick = onOpenProfilTentor
            ),
            HomeMenuItem(
                title = "Kelola Program Bimbingan (CRUDS)",
                subtitle = "Tambah, ubah, dan hapus katalog program milik Anda",
                onClick = onOpenKelolaProgram
            ),
            HomeMenuItem(
                title = "Daftar Jadwal Masuk & Konfirmasi",
                subtitle = "Cari nama Siswa, setujui/tolak pengajuan, dan batalkan sesi terjadwal",
                onClick = onOpenJadwalMasukTentor
            ),
            HomeMenuItem(
                title = "Riwayat Presensi & Evaluasi Belajar",
                subtitle = "Lihat, cari, dan perbarui presensi serta nilai latihan sesi selesai",
                onClick = onOpenRiwayatEvaluasiTentor
            ),
            HomeMenuItem(
                title = "Unduh Laporan Rekapitulasi Mengajar (PDF)",
                subtitle = "Tahap berikutnya: ekspor rekap sesi ke penyimpanan lokal"
            )
        )
    } else {
        listOf(
            HomeMenuItem(
                title = "Katalog & Pencarian Program Bimbingan",
                subtitle = "Cari program, lihat detail layanan dan profil Tentor",
                onClick = onOpenKatalogProgram
            ),
            HomeMenuItem(
                title = "Daftar Jadwal Sesi & Reschedule",
                subtitle = "Pantau 5 status jadwal, ubah waktu (reschedule), dan batalkan sesi",
                onClick = onOpenDaftarJadwalSiswa
            ),
            HomeMenuItem(
                title = "Riwayat Presensi & Evaluasi (Baca-Saja)",
                subtitle = "Lihat dan cari catatan kehadiran serta nilai latihan Anda",
                onClick = onOpenRiwayatEvaluasiSiswa
            ),
            HomeMenuItem(
                title = "Unduh Laporan Perkembangan Belajar (PDF)",
                subtitle = "Tahap berikutnya: ekspor laporan belajar ke penyimpanan lokal"
            )
        )
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isTentor) "Beranda Tentor" else "Beranda Siswa",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Selamat datang, ${userName.ifBlank { role.replaceFirstChar { it.uppercase() } }}",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(4.dp))

            menuItems.forEach { item ->
                val isInteractive = item.onClick != null
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isInteractive) Modifier.clickable { item.onClick?.invoke() } else Modifier),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isInteractive) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = onLogoutClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Keluar (Logout)")
            }
        }
    }
}
