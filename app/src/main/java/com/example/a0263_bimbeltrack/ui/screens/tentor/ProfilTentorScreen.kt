package com.example.a0263_bimbeltrack.ui.screens.tentor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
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
import com.example.a0263_bimbeltrack.domain.util.IdentityFormatter
import com.example.a0263_bimbeltrack.domain.validator.ProfilTentorValidator
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.BimbelTimePickerDialog
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.components.PickerSelectorField
import com.example.a0263_bimbeltrack.ui.theme.StatusBarIconStyle
import com.example.a0263_bimbeltrack.ui.viewmodel.ProfilTentorUiState

// Layar Profil & Ketersediaan Tentor dengan mode Lihat (Read-Only) vs Edit, linearitas Gelar <-> Mapel, dan Chips Hari + TimePicker
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfilTentorScreen(
    uiState: ProfilTentorUiState,
    userId: Int = 0,
    userName: String = "",
    userEmail: String = "",
    onLoadProfil: () -> Unit,
    onSaveProfil: (gelar: String, keahlian: String, ketersediaan: String, kontak: String) -> Unit,
    onValidationError: (String) -> Unit = {},
    onClearMessages: () -> Unit = {},
    onBackClick: () -> Unit
) {
    var isEditing by rememberSaveable { mutableStateOf(false) }

    var selectedGelarOption by rememberSaveable { mutableStateOf("") }
    var customGelar by rememberSaveable { mutableStateOf("") }
    var gelarMenuExpanded by remember { mutableStateOf(false) }

    var selectedSubjects by remember { mutableStateOf<List<String>>(emptyList()) }
    var customSubject by rememberSaveable { mutableStateOf("") }

    var selectedDays by remember { mutableStateOf<Set<String>>(emptySet()) }
    var startTime by rememberSaveable { mutableStateOf("15:00") }
    var endTime by rememberSaveable { mutableStateOf("17:00") }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    var kontak by rememberSaveable { mutableStateOf("") }

    fun populateFromProfile() {
        val p = uiState.profil ?: return
        if (p.gelarAkademik in ProfilTentorValidator.GELAR_PRESETS.filter { it != ProfilTentorValidator.LAINNYA_OPTION }) {
            selectedGelarOption = p.gelarAkademik
            customGelar = ""
        } else {
            selectedGelarOption = ProfilTentorValidator.LAINNYA_OPTION
            customGelar = p.gelarAkademik
        }
        selectedSubjects = ProfilTentorValidator.parseSubjects(p.keahlianMapel)
        val parsedAvail = ProfilTentorValidator.parseAvailability(p.jadwalKetersediaan)
        selectedDays = parsedAvail.days
        startTime = parsedAvail.startTime
        endTime = parsedAvail.endTime
        kontak = p.kontakTelepon
    }

    LaunchedEffect(Unit) {
        onLoadProfil()
    }

    LaunchedEffect(uiState.profil) {
        if (uiState.profil != null) {
            populateFromProfile()
            isEditing = false
        } else if (!uiState.isLoading) {
            isEditing = true
        }
    }

    LaunchedEffect(uiState.successMessage) {
        if (!uiState.successMessage.isNullOrBlank() && uiState.profil != null) {
            isEditing = false
        }
    }

    val effectiveGelar = if (selectedGelarOption == ProfilTentorValidator.LAINNYA_OPTION) {
        customGelar.trim()
    } else {
        selectedGelarOption.trim()
    }
    val allowedSubjects = ProfilTentorValidator.getAllowedSubjects(effectiveGelar)

    if (showStartTimePicker) {
        val (h, m) = startTime.split(":").let {
            (it.getOrNull(0)?.toIntOrNull() ?: 15) to (it.getOrNull(1)?.toIntOrNull() ?: 0)
        }
        BimbelTimePickerDialog(
            title = "Jam Mulai Ketersediaan",
            initialHour = h,
            initialMinute = m,
            onTimeSelected = { startTime = it },
            onDismiss = { showStartTimePicker = false }
        )
    }

    if (showEndTimePicker) {
        val (h, m) = endTime.split(":").let {
            (it.getOrNull(0)?.toIntOrNull() ?: 17) to (it.getOrNull(1)?.toIntOrNull() ?: 0)
        }
        BimbelTimePickerDialog(
            title = "Jam Selesai Ketersediaan",
            initialHour = h,
            initialMinute = m,
            onTimeSelected = { endTime = it },
            onDismiss = { showEndTimePicker = false }
        )
    }

    val displayEmail = uiState.profil?.email?.takeIf { it.isNotBlank() } ?: userEmail.ifBlank { "-" }
    val displayName = uiState.profil?.namaLengkap?.takeIf { it.isNotBlank() } ?: userName.ifBlank { "Tentor" }
    val displayCode = IdentityFormatter.formatTentorCode(uiState.profil?.id ?: userId)

    StatusBarIconStyle(darkIcons = true)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Profil & Ketersediaan", fontWeight = FontWeight.SemiBold) },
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
            if (uiState.profil == null && !uiState.isLoading) {
                MessageBanner(
                    message = "Lengkapi profil mengajar Anda terlebih dahulu agar dapat menambahkan program bimbingan.",
                    type = BannerType.INFO
                )
            }
            if (!uiState.successMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.successMessage, type = BannerType.SUCCESS)
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            // Informasi akun dasar terkunci (read-only; tidak ada fitur ubah data akun dasar sesuai SRS)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$displayName • $displayCode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Email: $displayEmail (terkunci)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Peran: Tentor Pengajar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!isEditing && uiState.profil != null) {
                // Mode Lihat Profil (Read-Only)
                val p = uiState.profil
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReadOnlyRow("Gelar Akademik", p.gelarAkademik)
                        ReadOnlyRow("Keahlian Mapel", p.keahlianMapel)
                        ReadOnlyRow("Jadwal Ketersediaan", p.jadwalKetersediaan)
                        ReadOnlyRow("Kontak Telepon / WA", p.kontakTelepon)
                    }
                }

                Button(
                    onClick = {
                        onClearMessages()
                        populateFromProfile()
                        isEditing = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null)
                    Text("  Edit Profil", fontWeight = FontWeight.SemiBold)
                }
            } else {
                // Mode Edit / Lengkapi Profil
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
                        // Gelar Akademik (Dropdown preset + Lainnya)
                        ExposedDropdownMenuBox(
                            expanded = gelarMenuExpanded,
                            onExpandedChange = { if (!uiState.isLoading) gelarMenuExpanded = !gelarMenuExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedGelarOption,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Gelar Akademik") },
                                placeholder = { Text("Pilih gelar akademik") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = gelarMenuExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = gelarMenuExpanded,
                                onDismissRequest = { gelarMenuExpanded = false }
                            ) {
                                ProfilTentorValidator.GELAR_PRESETS.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            selectedGelarOption = option
                                            gelarMenuExpanded = false
                                            // Reset keahlian yang tidak linear saat Gelar diubah
                                            val newAllowed = ProfilTentorValidator.getAllowedSubjects(
                                                if (option == ProfilTentorValidator.LAINNYA_OPTION) customGelar else option
                                            )
                                            selectedSubjects = selectedSubjects.filter { it in newAllowed }
                                        }
                                    )
                                }
                            }
                        }

                        if (selectedGelarOption == ProfilTentorValidator.LAINNYA_OPTION) {
                            OutlinedTextField(
                                value = customGelar,
                                onValueChange = { customGelar = it.replace("\n", "") },
                                label = { Text("Gelar Lainnya") },
                                placeholder = { Text("S.Pd.I., M.Hum.") },
                                supportingText = { Text("Hanya huruf, titik, koma, spasi (2-40 karakter)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !uiState.isLoading
                            )
                        }

                        // Keahlian Mapel (Multi-Select Chips linear dengan Gelar, min 1 maks 5)
                        Text(
                            text = "Keahlian Mapel (pilih 1-5)",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            allowedSubjects.forEach { mapel ->
                                val selected = mapel in selectedSubjects
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        if (selected) {
                                            selectedSubjects = selectedSubjects.filterNot { it == mapel }
                                        } else if (selectedSubjects.size < 5) {
                                            selectedSubjects = selectedSubjects + mapel
                                        } else {
                                            onValidationError("Maksimal 5 keahlian mata pelajaran.")
                                        }
                                    },
                                    label = { Text(mapel) },
                                    enabled = !uiState.isLoading
                                )
                            }
                        }

                        // Tambahan mapel manual (opsional, terkunci huruf & spasi 3-30 karakter)
                        if (selectedSubjects.size < 5) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = customSubject,
                                    onValueChange = { customSubject = it.replace("\n", "") },
                                    label = { Text("Mapel Lainnya") },
                                    placeholder = { Text("Opsional") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                    enabled = !uiState.isLoading
                                )
                                OutlinedButton(
                                    onClick = {
                                        val err = ProfilTentorValidator.validateCustomSubject(customSubject)
                                        if (err != null) {
                                            onValidationError(err)
                                        } else {
                                            val clean = customSubject.trim()
                                            if (selectedSubjects.none { it.equals(clean, ignoreCase = true) }) {
                                                selectedSubjects = selectedSubjects + clean
                                            }
                                            customSubject = ""
                                        }
                                    },
                                    modifier = Modifier.height(54.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    enabled = !uiState.isLoading
                                ) {
                                    Text("Tambah")
                                }
                            }
                        }

                        if (selectedSubjects.isNotEmpty()) {
                            Text(
                                text = "Dipilih: ${selectedSubjects.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Jadwal Ketersediaan (Multi-Select Chips Hari + TimePicker, tanpa teks bebas)
                        Text(
                            text = "Hari Ketersediaan",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ProfilTentorValidator.DAYS_OF_WEEK.forEach { day ->
                                val selected = day in selectedDays
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedDays = if (selected) selectedDays - day else selectedDays + day
                                    },
                                    label = { Text(day) },
                                    enabled = !uiState.isLoading
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PickerSelectorField(
                                label = "Jam Mulai",
                                value = startTime,
                                placeholder = "15:00",
                                icon = Icons.Rounded.Schedule,
                                enabled = !uiState.isLoading,
                                onClick = { showStartTimePicker = true },
                                modifier = Modifier.weight(1f)
                            )
                            PickerSelectorField(
                                label = "Jam Selesai",
                                value = endTime,
                                placeholder = "17:00",
                                icon = Icons.Rounded.Schedule,
                                enabled = !uiState.isLoading,
                                onClick = { showEndTimePicker = true },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = kontak,
                            onValueChange = { input ->
                                kontak = input.filter { it.isDigit() }.take(15)
                            },
                            label = { Text("Nomor Telepon / WA") },
                            placeholder = { Text("081234567890") },
                            supportingText = { Text("10-15 digit angka, diawali 08 atau 62") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !uiState.isLoading
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.profil != null) {
                        OutlinedButton(
                            onClick = {
                                onClearMessages()
                                populateFromProfile()
                                isEditing = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            enabled = !uiState.isLoading
                        ) {
                            Text("Batal")
                        }
                    }

                    Button(
                        onClick = {
                            val gelarError = ProfilTentorValidator.validateGelar(effectiveGelar)
                            if (gelarError != null) {
                                onValidationError(gelarError)
                                return@Button
                            }
                            val subjectsError = ProfilTentorValidator.validateSubjects(selectedSubjects)
                            if (subjectsError != null) {
                                onValidationError(subjectsError)
                                return@Button
                            }
                            val availError = ProfilTentorValidator.validateAvailability(selectedDays, startTime, endTime)
                            if (availError != null) {
                                onValidationError(availError)
                                return@Button
                            }
                            val formattedSubjects = ProfilTentorValidator.formatSubjects(selectedSubjects)
                            val formattedAvailability = ProfilTentorValidator.formatAvailability(selectedDays, startTime, endTime)
                            onSaveProfil(effectiveGelar, formattedSubjects, formattedAvailability, kontak)
                        },
                        modifier = Modifier
                            .weight(1f)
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
                            Text("Simpan Profil", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadOnlyRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}
