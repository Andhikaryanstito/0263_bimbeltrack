package com.example.a0263_bimbeltrack.ui.screens.tentor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.data.model.ProfilTentor
import com.example.a0263_bimbeltrack.data.model.ProgramBimbel
import com.example.a0263_bimbeltrack.domain.validator.ProgramValidator
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.EmptyStateView
import com.example.a0263_bimbeltrack.ui.components.FloatingPillBottomBar
import com.example.a0263_bimbeltrack.ui.components.LoadingView
import com.example.a0263_bimbeltrack.ui.components.MainNavTab
import com.example.a0263_bimbeltrack.ui.components.MessageBanner
import com.example.a0263_bimbeltrack.ui.components.SapphireBackdrop
import com.example.a0263_bimbeltrack.ui.components.formatRupiah
import com.example.a0263_bimbeltrack.ui.theme.IceBlueContainer
import com.example.a0263_bimbeltrack.ui.theme.IndigoPrimary
import com.example.a0263_bimbeltrack.ui.theme.InkDark
import com.example.a0263_bimbeltrack.ui.theme.NavyPill
import com.example.a0263_bimbeltrack.ui.theme.PureWhiteSurface
import com.example.a0263_bimbeltrack.ui.theme.RoseError
import com.example.a0263_bimbeltrack.ui.theme.RoseErrorContainer
import com.example.a0263_bimbeltrack.ui.theme.SlateMuted
import com.example.a0263_bimbeltrack.ui.theme.StatusBarIconStyle
import com.example.a0263_bimbeltrack.ui.theme.SubtleBorder
import com.example.a0263_bimbeltrack.ui.viewmodel.ProgramUiState

// Layar Kelola Program Tentor bergaya Sculpted Sapphire dengan Filter Chips Jenjang, + Tambah, dan ON DELETE RESTRICT
@Composable
fun KelolaProgramScreen(
    uiState: ProgramUiState,
    profilTentor: ProfilTentor? = null,
    jadwalBadgeCount: Int = 0,
    onLoadMyPrograms: () -> Unit,
    onOpenProfilTentor: () -> Unit = {},
    onAddClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onDeleteConfirm: (Int) -> Unit,
    onSelectTab: (MainNavTab) -> Unit = {},
    onBackClick: () -> Unit
) {
    var pendingDeleteProgram by remember { mutableStateOf<ProgramBimbel?>(null) }
    var selectedJenjang by rememberSaveable { mutableStateOf("Semua") }
    val hasProfile = profilTentor != null

    StatusBarIconStyle(darkIcons = true)

    LaunchedEffect(Unit) {
        onLoadMyPrograms()
    }

    val filteredPrograms = remember(uiState.programs, selectedJenjang) {
        if (selectedJenjang == "Semua") uiState.programs
        else uiState.programs.filter { it.jenjangPendidikan.equals(selectedJenjang, ignoreCase = true) }
    }

    pendingDeleteProgram?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProgram = null },
            title = { Text("Hapus Program Bimbingan?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Apakah Anda yakin ingin menghapus program '${target.namaProgram}'? " +
                        "Penghapusan akan ditolak jika program telah memiliki riwayat jadwal sesi."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteConfirm(target.id)
                        pendingDeleteProgram = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseError)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProgram = null }) {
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
                isTentor = true,
                selectedTab = MainNavTab.PROGRAM,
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
            // Header bersih dengan jumlah program aktif dan tombol + Tambah
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${uiState.programs.size} program aktif",
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateMuted
                    )
                    Text(
                        text = "Kelola Program",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkDark
                    )
                }

                if (hasProfile) {
                    Button(
                        onClick = onAddClick,
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Filter Chips Jenjang lengkap (Semua, SD, SMP, SMA, UTBK/Umum)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Semua") + ProgramValidator.JENJANG_OPTIONS) { jenjang ->
                    val selected = selectedJenjang == jenjang
                    FilterChip(
                        selected = selected,
                        onClick = { selectedJenjang = jenjang },
                        label = { Text(jenjang, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPill,
                            selectedLabelColor = Color.White,
                            containerColor = PureWhiteSurface,
                            labelColor = SlateMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = SubtleBorder
                        )
                    )
                }
            }

            if (!hasProfile) {
                MessageBanner(
                    message = "Lengkapi Profil Tentor terlebih dahulu agar dapat menambahkan program bimbingan.",
                    type = BannerType.INFO
                )
                OutlinedButton(
                    onClick = onOpenProfilTentor,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Lengkapi Profil Tentor", fontWeight = FontWeight.SemiBold)
                }
            }
            if (!uiState.successMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.successMessage, type = BannerType.SUCCESS)
            }
            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            if (uiState.isLoading) {
                LoadingView(message = "Memuat daftar program Anda...")
            } else if (filteredPrograms.isEmpty()) {
                EmptyStateView(
                    message = if (!hasProfile) {
                        "Lengkapi Profil Tentor terlebih dahulu sebelum menambahkan program."
                    } else if (uiState.programs.isEmpty()) {
                        "Belum ada program bimbingan yang Anda buat."
                    } else {
                        "Tidak ada program untuk jenjang $selectedJenjang."
                    },
                    actionLabel = if (hasProfile) "Tambah Program Pertama" else "Buka Profil Tentor",
                    onActionClick = if (hasProfile) onAddClick else onOpenProfilTentor
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(filteredPrograms, key = { it.id }) { program ->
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
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = IceBlueContainer
                                    ) {
                                        Text(
                                            text = "${program.kategoriMapel} • ${program.jenjangPendidikan}",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = IndigoPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "Est. ${program.jumlahSesi} Pertemuan",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SlateMuted,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Text(
                                    text = program.namaProgram,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkDark,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = formatRupiah(program.biaya),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkDark,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onEditClick(program.id) },
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            border = BorderStroke(1.dp, SubtleBorder),
                                            modifier = Modifier.height(36.dp)
                                        ) {
                                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = InkDark)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Ubah", color = InkDark, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .height(36.dp)
                                                .background(RoseErrorContainer, RoundedCornerShape(12.dp))
                                        ) {
                                            TextButton(
                                                onClick = { pendingDeleteProgram = program },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.height(36.dp)
                                            ) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = RoseError, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Hapus", color = RoseError, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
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
    }
}
