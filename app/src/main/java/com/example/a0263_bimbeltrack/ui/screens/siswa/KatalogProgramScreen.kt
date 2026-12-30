package com.example.a0263_bimbeltrack.ui.screens.siswa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.a0263_bimbeltrack.domain.util.IdentityFormatter
import com.example.a0263_bimbeltrack.domain.validator.ProgramValidator
import com.example.a0263_bimbeltrack.ui.components.BannerType
import com.example.a0263_bimbeltrack.ui.components.CompactSearchBarRow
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
import com.example.a0263_bimbeltrack.ui.theme.SlateMuted
import com.example.a0263_bimbeltrack.ui.theme.StatusBarIconStyle
import com.example.a0263_bimbeltrack.ui.theme.SubtleBorder
import com.example.a0263_bimbeltrack.ui.viewmodel.ProgramUiState

// Layar Katalog Program Siswa bergaya Sculpted Sapphire (Biru) dengan Search Bar 1 baris & Filter Jenjang
@Composable
fun KatalogProgramScreen(
    uiState: ProgramUiState,
    jadwalBadgeCount: Int = 0,
    onLoadCatalog: (String) -> Unit,
    onProgramClick: (Int) -> Unit,
    onSelectTab: (MainNavTab) -> Unit = {},
    onBackClick: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf(uiState.searchQuery) }
    var selectedJenjang by rememberSaveable { mutableStateOf("Semua") }

    StatusBarIconStyle(darkIcons = true)

    val filteredPrograms = remember(uiState.programs, selectedJenjang) {
        if (selectedJenjang == "Semua") uiState.programs
        else uiState.programs.filter { it.jenjangPendidikan.equals(selectedJenjang, ignoreCase = true) }
    }

    LaunchedEffect(Unit) {
        onLoadCatalog(query)
    }

    SapphireBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
            FloatingPillBottomBar(
                isTentor = false,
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
            Column {
                Text(
                    text = "${filteredPrograms.size} program tersedia",
                    style = MaterialTheme.typography.labelMedium,
                    color = SlateMuted
                )
                Text(
                    text = "Katalog Program",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
            }

            CompactSearchBarRow(
                query = query,
                placeholder = "Cari program, mapel, Tentor...",
                onQueryChange = { query = it },
                onSearch = { onLoadCatalog(query) },
                onClear = {
                    query = ""
                    onLoadCatalog("")
                }
            )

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

            if (!uiState.errorMessage.isNullOrBlank()) {
                MessageBanner(message = uiState.errorMessage, type = BannerType.ERROR)
            }

            if (uiState.isLoading) {
                LoadingView(message = "Memuat katalog program bimbingan...")
            } else if (filteredPrograms.isEmpty()) {
                EmptyStateView(
                    message = "Program bimbingan belum tersedia atau tidak cocok dengan filter/kata kunci."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(filteredPrograms, key = { it.id }) { program ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onProgramClick(program.id) },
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
                                        color = SlateMuted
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
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(IceBlueContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Person,
                                                contentDescription = null,
                                                tint = IndigoPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${program.namaTentor ?: "-"} • ${program.gelarAkademik ?: "-"} • ${IdentityFormatter.formatTentorCode(program.tentorId)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SlateMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = formatRupiah(program.biaya),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IndigoPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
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
