package com.example.a0263_bimbeltrack.ui.screens.tentor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.data.model.ProfilTentor
import com.example.a0263_bimbeltrack.domain.validator.ProfilTentorValidator
import com.example.a0263_bimbeltrack.domain.validator.ProgramValidator
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.theme.StatusBarIconStyle
import com.example.a0263_bimbeltrack.ui.viewmodel.ProgramUiState

// Layar Tambah & Ubah Program Bimbel dengan dropdown Mapel dari Profil Tentor, Jenjang readOnly, dan validasi ketat
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormProgramScreen(
    editingProgramId: Int?,
    profilTentor: ProfilTentor?,
    uiState: ProgramUiState,
    onLoadProgram: (Int) -> Unit,
    onOpenProfilTentor: () -> Unit = {},
    onSubmit: (
        namaProgram: String,
        kategoriMapel: String,
        jenjangPendidikan: String,
        deskripsi: String,
        jumlahSesi: String,
        biaya: String,
        allowedSubjects: List<String>
    ) -> Unit,
    onSavedNavigateBack: () -> Unit,
    onBackClick: () -> Unit
) {
    var namaProgram by rememberSaveable { mutableStateOf("") }
    var kategoriMapel by rememberSaveable { mutableStateOf("") }
    var jenjangPendidikan by rememberSaveable { mutableStateOf("") }
    var deskripsi by rememberSaveable { mutableStateOf("") }
    var jumlahSesi by rememberSaveable { mutableStateOf("") }
    var biayaDigits by rememberSaveable { mutableStateOf("") }

    var mapelExpanded by remember { mutableStateOf(false) }
    var jenjangExpanded by remember { mutableStateOf(false) }

    val allowedSubjects = remember(profilTentor) {
        profilTentor?.let { ProfilTentorValidator.getAllowedSubjects(it.gelarAkademik) }.orEmpty()
    }
    val profileSubjects = remember(profilTentor) {
        profilTentor?.let { ProfilTentorValidator.parseSubjects(it.keahlianMapel) }.orEmpty()
    }
    val selectableSubjects = if (profileSubjects.isNotEmpty()) profileSubjects else allowedSubjects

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
                biayaDigits = p.biaya.toLong().toString()
            }
        }
    }

    LaunchedEffect(uiState.formSaved) {
        if (uiState.formSaved) {
            onSavedNavigateBack()
        }
    }

    StatusBarIconStyle(darkIcons = true)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (editingProgramId == null) "Tambah Program" else "Ubah Program",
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
                .imePadding()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (profilTentor == null) {
                MessageBanner(
                    message = "Lengkapi Profil Tentor terlebih dahulu sebelum menambahkan program bimbingan.",
                    type = BannerType.INFO
                )
                OutlinedButton(
                    onClick = onOpenProfilTentor,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Buka Profil Tentor")
                }
            }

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
                        onValueChange = { namaProgram = it.replace("\n", "").take(60) },
                        label = { Text("Judul Program") },
                        placeholder = { Text("Matematika Intensif SMA") },
                        supportingText = { Text("5-60 karakter, otomatis dirapikan ke Title Case") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading && profilTentor != null
                    )

                    // Dropdown Mata Pelajaran terkunci hanya dari keahlian pada Profil Tentor
                    ExposedDropdownMenuBox(
                        expanded = mapelExpanded,
                        onExpandedChange = {
                            if (!uiState.isLoading && selectableSubjects.isNotEmpty()) {
                                mapelExpanded = !mapelExpanded
                            }
                        }
                    ) {
                        OutlinedTextField(
                            value = kategoriMapel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Mata Pelajaran") },
                            placeholder = { Text("Pilih dari keahlian profil Anda") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mapelExpanded) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            enabled = !uiState.isLoading && profilTentor != null
                        )
                        ExposedDropdownMenu(
                            expanded = mapelExpanded,
                            onDismissRequest = { mapelExpanded = false }
                        ) {
                            selectableSubjects.forEach { subject ->
                                DropdownMenuItem(
                                    text = { Text(subject) },
                                    onClick = {
                                        kategoriMapel = subject
                                        mapelExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Dropdown Jenjang terkunci pada pilihan standar
                    ExposedDropdownMenuBox(
                        expanded = jenjangExpanded,
                        onExpandedChange = {
                            if (!uiState.isLoading && profilTentor != null) {
                                jenjangExpanded = !jenjangExpanded
                            }
                        }
                    ) {
                        OutlinedTextField(
                            value = jenjangPendidikan,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Jenjang Pendidikan") },
                            placeholder = { Text("Pilih jenjang") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jenjangExpanded) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            enabled = !uiState.isLoading && profilTentor != null
                        )
                        ExposedDropdownMenu(
                            expanded = jenjangExpanded,
                            onDismissRequest = { jenjangExpanded = false }
                        ) {
                            ProgramValidator.JENJANG_OPTIONS.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        jenjangPendidikan = option
                                        jenjangExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text("Deskripsi Materi") },
                        placeholder = { Text("Opsional") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading && profilTentor != null
                    )

                    OutlinedTextField(
                        value = jumlahSesi,
                        onValueChange = { input ->
                            jumlahSesi = input.filter { it.isDigit() }.take(3)
                        },
                        label = { Text("Jumlah Sesi") },
                        placeholder = { Text("12") },
                        supportingText = { Text("Rentang 1 sampai 100 sesi") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading && profilTentor != null
                    )

                    val formattedBiaya = ProgramValidator.formatThousands(biayaDigits)
                    val parsedSesiHint = jumlahSesi.filter { it.isDigit() }.toIntOrNull()?.takeIf { it > 0 }
                    val parsedBiayaHint = biayaDigits.filter { it.isDigit() }.toLongOrNull()?.takeIf { it > 0L }
                    val perSesiText = if (parsedSesiHint != null && parsedBiayaHint != null) {
                        " • Rp ${ProgramValidator.formatThousands((parsedBiayaHint / parsedSesiHint).toString())}/pertemuan"
                    } else {
                        ""
                    }
                    OutlinedTextField(
                        value = biayaDigits,
                        onValueChange = { input ->
                            biayaDigits = input.filter { it.isDigit() }.take(8)
                        },
                        label = { Text("Biaya Program (Rp)") },
                        placeholder = { Text("150000") },
                        supportingText = {
                            Text(
                                if (formattedBiaya.isNotEmpty()) {
                                    "Rp $formattedBiaya$perSesiText (min. Rp 20.000/pertemuan)"
                                } else {
                                    "Angka saja, min. Rp 20.000/pertemuan (maks. Rp 10.000.000)"
                                }
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading && profilTentor != null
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
                        biayaDigits,
                        selectableSubjects
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = !uiState.isLoading && profilTentor != null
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
