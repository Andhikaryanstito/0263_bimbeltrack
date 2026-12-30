package com.example.a0263_bimbeltrack.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Badge visual untuk lima status jadwal sesi (Menunggu, Terjadwal, Ditolak, Dibatalkan, Selesai)
 * serta penanda Kedaluwarsa apabila pengajuan Menunggu telah melewati waktu mulai (SRS REQ-11 & REQ-14).
 */
@Composable
fun StatusSesiBadge(
    statusSesi: String,
    isExpired: Boolean = false,
    modifier: Modifier = Modifier
) {
    val displayLabel = if (statusSesi == "Menunggu" && isExpired) {
        "Kedaluwarsa"
    } else {
        statusSesi
    }

    val (bgColor, textColor) = when {
        statusSesi == "Menunggu" && isExpired -> Color(0xFFE2E8F0) to Color(0xFF475569)
        statusSesi == "Menunggu" -> Color(0xFFFEF3C7) to Color(0xFFB45309)
        statusSesi == "Terjadwal" -> Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
        statusSesi == "Selesai" -> Color(0xFFDCFCE7) to Color(0xFF15803D)
        statusSesi == "Ditolak" -> Color(0xFFFEE2E2) to Color(0xFFB91C1C)
        statusSesi == "Dibatalkan" -> Color(0xFFF1F5F9) to Color(0xFF64748B)
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Text(
            text = displayLabel,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
