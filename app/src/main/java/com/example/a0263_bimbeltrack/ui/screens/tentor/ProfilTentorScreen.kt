package com.example.a0263_bimbeltrack.ui.screens.tentor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.ui.viewmodel.ProfilTentorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilTentorScreen(
    uiState: ProfilTentorUiState,
    onLoadProfil: () -> Unit,
    onSaveProfil: (gelar: String, keahlian: String, ketersediaan: String, kontak: String) -> Unit,
    onBackClick: () -> Unit
) {
    var gelar by rememberSaveable { mutableStateOf("") }
    var keahlian by rememberSaveable { mutableStateOf("") }
    var ketersediaan by rememberSaveable { mutableStateOf("") }
    var kontak by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        onLoadProfil()
    }

    LaunchedEffect(uiState.profil) {
        uiState.profil?.let { p ->
            gelar = p.gelarAkademik
            keahlian = p.keahlianMapel
            ketersediaan = p.jadwalKetersediaan
            kontak = p.kontakTelepon
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil & Ketersediaan Tentor") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.profil == null && !uiState.isLoading) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        text = "Lengkapi profil mengajar Anda terlebih dahulu agar dapat menambahkan program bimbingan.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (!uiState.successMessage.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = uiState.successMessage,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = uiState.errorMessage,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            OutlinedTextField(
                value = gelar,
                onValueChange = { gelar = it },
                label = { Text("Gelar Akademik (contoh: S.Pd., M.Sc.)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = keahlian,
                onValueChange = { keahlian = it },
                label = { Text("Keahlian Mata Pelajaran") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = ketersediaan,
                onValueChange = { ketersediaan = it },
                label = { Text("Panduan Jadwal Ketersediaan (contoh: Senin-Jumat, 15.00-20.00)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = kontak,
                onValueChange = { kontak = it },
                label = { Text("Nomor Kontak Telepon / WhatsApp") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { onSaveProfil(gelar, keahlian, ketersediaan, kontak) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Simpan Profil Tentor")
                }
            }
        }
    }
}
