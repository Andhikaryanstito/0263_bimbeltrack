package com.example.a0263_bimbeltrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a0263_bimbeltrack.data.model.SlotTerisi
import com.example.a0263_bimbeltrack.domain.validator.JadwalValidator
import com.example.a0263_bimbeltrack.ui.theme.AmberContainer
import com.example.a0263_bimbeltrack.ui.theme.IceBlueContainer
import com.example.a0263_bimbeltrack.ui.theme.IndigoPrimary
import com.example.a0263_bimbeltrack.ui.theme.MintContainer
import com.example.a0263_bimbeltrack.ui.theme.RoseError
import com.example.a0263_bimbeltrack.ui.theme.RoseErrorContainer
import com.example.a0263_bimbeltrack.ui.theme.SlateMuted
import com.example.a0263_bimbeltrack.ui.theme.TealDark
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// Kartu pemilih tanggal/jam yang bisa diklik langsung untuk membuka Kalender atau Jam Material 3
@Composable
fun PickerSelectorField(
    label: String,
    value: String,
    placeholder: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (value.isNotBlank()) FontWeight.Medium else FontWeight.Normal,
                    color = if (value.isNotBlank()) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    }
                )
            }
        }
    }
}

// Dialog pemilih tanggal Material 3 yang mengunci minDate = hari ini & maxDate = +90 hari (format YYYY-MM-DD)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BimbelDatePickerDialog(
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val today = remember { LocalDate.now() }
    val maxDate = remember { today.plusDays(JadwalValidator.MAX_BOOKING_DAYS_AHEAD) }
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val date = Instant.ofEpochMilli(utcTimeMillis)
                    .atZone(ZoneId.of("UTC"))
                    .toLocalDate()
                return !date.isBefore(today) && !date.isAfter(maxDate)
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year in today.year..maxDate.year
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = datePickerState.selectedDateMillis
                if (millis != null) {
                    val localDate = Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.of("UTC"))
                        .toLocalDate()
                    onDateSelected(localDate.format(DateTimeFormatter.ISO_LOCAL_DATE))
                }
                onDismiss()
            }) {
                Text("Pilih")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

// Dialog pemilih jam Material 3 (format 24 jam) yang menghasilkan format HH:MM sesuai backend
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BimbelTimePickerDialog(
    title: String,
    initialHour: Int = 15,
    initialMinute: Int = 0,
    onTimeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = {
            TimePicker(state = timePickerState)
        },
        confirmButton = {
            TextButton(onClick = {
                val formatted = String.format("%02d:%02d", timePickerState.hour, timePickerState.minute)
                onTimeSelected(formatted)
                onDismiss()
            }) {
                Text("Pilih Jam")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

// Panel ringkas menampilkan slot jam yang sudah terisi (tanpa nama Siswa lain) dan sisa jam tersedia
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SlotAvailabilityPanel(
    tanggal: String,
    jadwalKetersediaan: String?,
    bookedSlots: List<SlotTerisi>,
    isLoading: Boolean,
    onPickFreeStart: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tanggal.isBlank()) return

    val dayName = JadwalValidator.getIndonesianDayName(tanggal)
    val dayAvailable = JadwalValidator.isDayAvailable(jadwalKetersediaan, tanggal)
    val freeRanges = remember(jadwalKetersediaan, tanggal, bookedSlots) {
        JadwalValidator.computeAvailableRanges(jadwalKetersediaan, tanggal, bookedSlots)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFDCE6F2))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Status Slot • ${formatTanggalPendek(tanggal)}${dayName?.let { " ($it)" } ?: ""}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            when {
                isLoading -> {
                    Text(
                        text = "Memuat slot jam tersedia...",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted
                    )
                }

                !dayAvailable -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AmberContainer
                    ) {
                        Text(
                            text = "Tentor tidak membuka jadwal pada hari ${dayName ?: "terpilih"}. Pilih tanggal lain sesuai ketersediaan Tentor.",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF92400E)
                        )
                    }
                }

                else -> {
                    if (bookedSlots.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Jam Sudah Terisi:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RoseError
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                bookedSlots.forEach { slot ->
                                    val labelStatus = if (slot.statusSesi == "Menunggu") "Menunggu" else "Terisi"
                                    val bg = if (slot.statusSesi == "Menunggu") AmberContainer else RoseErrorContainer
                                    val fg = if (slot.statusSesi == "Menunggu") Color(0xFF92400E) else RoseError
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = bg
                                    ) {
                                        Text(
                                            text = "${slot.jamMulai} - ${slot.jamSelesai} WIB ($labelStatus)",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = fg
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (freeRanges.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Sisa Jam Tersedia (ketuk untuk isi Jam Mulai):",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TealDark
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                freeRanges.forEach { (start, end) ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MintContainer,
                                        modifier = Modifier.clickable { onPickFreeStart(start) }
                                    ) {
                                        Text(
                                            text = "$start - $end WIB",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TealDark
                                        )
                                    }
                                }
                            }
                        }
                    } else if (bookedSlots.isNotEmpty()) {
                        Text(
                            text = "Seluruh jam pada tanggal ini sudah terisi penuh (tidak tersisa celah minimal 30 menit).",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoseError
                        )
                    } else {
                        Text(
                            text = "Semua jam di rentang ketersediaan Tentor masih tersedia.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TealDark
                        )
                    }
                }
            }
        }
    }
}

// Chip durasi cepat kelipatan 30 menit (30 mnt, 60 mnt, 90 mnt, 2 jam, 3 jam) yang mengisi Jam Selesai otomatis
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DurationQuickChips(
    jamMulai: String,
    jamSelesai: String,
    enabled: Boolean,
    onSelectEndTime: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = remember {
        listOf(
            30 to "30 mnt",
            60 to "60 mnt",
            90 to "90 mnt",
            120 to "2 jam",
            180 to "3 jam"
        )
    }
    val currentDuration = JadwalValidator.durationBetweenMinutes(jamMulai, jamSelesai)

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (minutes, label) ->
            val endCandidate = JadwalValidator.addMinutesToTime(jamMulai, minutes)
            val isSelected = currentDuration == minutes.toLong()
            val canTap = enabled && endCandidate != null

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) IceBlueContainer else Color.White,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) IndigoPrimary else Color(0xFFD6E0EF)
                ),
                modifier = Modifier.clickable(enabled = canTap) {
                    if (endCandidate != null) onSelectEndTime(endCandidate)
                }
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        !canTap -> SlateMuted.copy(alpha = 0.45f)
                        isSelected -> IndigoPrimary
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}
