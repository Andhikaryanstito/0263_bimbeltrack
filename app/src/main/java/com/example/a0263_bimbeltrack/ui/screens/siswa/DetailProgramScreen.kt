package com.example.a0263_bimbeltrack.ui.screens.siswa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.ui.viewmodel.ProgramUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailProgramScreen(
    programId: Int,
    uiState: ProgramUiState,
    onLoadDetail: (Int) -> Unit,
    onPesanSesiClick: (Int) -> Unit,
    onBackClick: () -> Unit
) {
    LaunchedEffect(programId) {
        onLoadDetail(programId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Program & Tentor") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        val program = uiState.selectedProgram
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.isLoading) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                }
            } else if (!uiState.errorMessage.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            } else if (program != null) {
                Text(
                    text = program.namaProgram,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${program.kategoriMapel} • ${program.jenjangPendidikan}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Informasi Layanan", fontWeight = FontWeight.Bold)
                        Text("Perkiraan Jumlah Sesi: ${program.jumlahSesi} pertemuan")
                        Text("Biaya Layanan: Rp ${program.biaya.toLong()}")
                        Text("Deskripsi: ${program.deskripsi ?: "-"}")
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Profil & Ketersediaan Tentor", fontWeight = FontWeight.Bold)
                        Text("Nama: ${program.namaTentor ?: "-"} (${program.gelarAkademik ?: "-"})")
                        Text("Keahlian: ${program.keahlianMapel ?: "-"}")
                        Text("Panduan Ketersediaan: ${program.jadwalKetersediaan ?: "-"}")
                        Text("Kontak: ${program.kontakTelepon ?: "-"}")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { onPesanSesiClick(program.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Pesan Sesi Bimbingan")
                }
            }
        }
    }
}
