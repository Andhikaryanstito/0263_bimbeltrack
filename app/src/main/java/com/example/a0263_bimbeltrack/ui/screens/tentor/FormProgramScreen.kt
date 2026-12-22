package com.example.a0263_bimbeltrack.ui.screens.tentor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.viewmodel.ProgramUiState

// Layar Tambah & Ubah Program Bimbel dengan kartu form putih bersih dan tombol ikon kembali
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormProgramScreen(
    editingProgramId: Int?,
    uiState: ProgramUiState,
    onLoadProgram: (Int) -> Unit,
    onSubmit: (
        namaProgram: String,
        kategoriMapel: String,
        jenjangPendidikan: String,
        deskripsi: String,
        jumlahSesi: String,
        biaya: String
    ) -> Unit,
    onSavedNavigateBack: () -> Unit,
    onBackClick: () -> Unit
) {
    var namaProgram by rememberSaveable { mutableStateOf("") }
    var kategoriMapel by rememberSaveable { mutableStateOf("") }
    var jenjangPendidikan by rememberSaveable { mutableStateOf("") }
    var deskripsi by rememberSaveable { mutableStateOf("") }
    var jumlahSesi by rememberSaveable { mutableStateOf("") }
    var biaya by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(editingProgramId) {
        if (editingProgramId != null) {
            onLoadProgram(editingProgramId)
        }
    }

    LaunchedEffect(uiState.selectedProgram) {
        if (editingProgramId != null) {
            uiState.selectedProgram?.takeIf { it.id == editingProgramId }?.let { p ->
                namaProgram = p.namaProgram
                kategoriMapel = p.kategoriMapel
                jenjangPendidikan = p.jenjangPendidikan
                deskripsi = p.deskripsi ?: ""
                jumlahSesi = p.jumlahSesi.toString()
                biaya = p.biaya.toLong().toString()
            }
        }
    }

    LaunchedEffect(uiState.formSaved) {
        if (uiState.formSaved) {
            onSavedNavigateBack()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (editingProgramId == null) "Tambah Program Bimbel" else "Ubah Program Bimbel",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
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
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = namaProgram,
                        onValueChange = { namaProgram = it },
                        label = { Text("Nama Program") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading
                    )

                    OutlinedTextField(
                        value = kategoriMapel,
                        onValueChange = { kategoriMapel = it },
                        label = { Text("Kategori Mata Pelajaran (contoh: Matematika)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading
                    )

                    OutlinedTextField(
                        value = jenjangPendidikan,
                        onValueChange = { jenjangPendidikan = it },
                        label = { Text("Jenjang Pendidikan (SD / SMP / SMA / UTBK)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading
                    )

                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text("Deskripsi Materi (opsional)") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading
                    )

                    OutlinedTextField(
                        value = jumlahSesi,
                        onValueChange = { jumlahSesi = it },
                        label = { Text("Perkiraan Jumlah Sesi (> 0)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading
                    )

                    OutlinedTextField(
                        value = biaya,
                        onValueChange = { biaya = it },
                        label = { Text("Biaya Layanan dalam Rupiah (>= 0)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onSubmit(
                        namaProgram,
                        kategoriMapel,
                        jenjangPendidikan,
                        deskripsi,
                        jumlahSesi,
                        biaya
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = if (editingProgramId == null) "Simpan Program" else "Perbarui Program",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
