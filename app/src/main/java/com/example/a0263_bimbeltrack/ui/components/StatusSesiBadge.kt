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
        "Menunggu (Kedaluwarsa)"
    } else {
        statusSesi
    }

    val (bgColor, textColor) = when {
        statusSesi == "Menunggu" && isExpired -> Color(0xFFE0E0E0) to Color(0xFF424242)
        statusSesi == "Menunggu" -> Color(0xFFFFF3CD) to Color(0xFF856404)
        statusSesi == "Terjadwal" -> Color(0xFFD1ECF1) to Color(0xFF0C5460)
        statusSesi == "Selesai" -> Color(0xFFD4EDDA) to Color(0xFF155724)
        statusSesi == "Ditolak" -> Color(0xFFF8D7DA) to Color(0xFF721C24)
        statusSesi == "Dibatalkan" -> Color(0xFFEEEEEE) to Color(0xFF616161)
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
