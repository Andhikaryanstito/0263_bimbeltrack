package com.example.a0263_bimbeltrack.ui.screens.home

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

/**
 * Beranda awal terpisah per peran (Menu Siswa & Menu Tentor) sesuai SRS REQ-4 & Bab 4.1.
 */
@Composable
fun RoleHomeScreen(
    role: String,
    userName: String,
    onLogoutClick: () -> Unit
) {
    val isTentor = role == "tentor"
    val menuItems = if (isTentor) {
        listOf(
            "Profil & Jadwal Ketersediaan Tentor",
            "Kelola Program Bimbingan (CRUDS)",
            "Daftar Jadwal Masuk & Konfirmasi",
            "Riwayat Presensi & Evaluasi Belajar",
            "Unduh Laporan Rekapitulasi Mengajar (PDF)"
        )
    } else {
        listOf(
            "Katalog & Pencarian Program Bimbingan",
            "Daftar Jadwal Sesi & Reschedule",
            "Riwayat Presensi & Evaluasi (Baca-Saja)",
            "Unduh Laporan Perkembangan Belajar (PDF)"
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

            menuItems.forEach { label ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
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
