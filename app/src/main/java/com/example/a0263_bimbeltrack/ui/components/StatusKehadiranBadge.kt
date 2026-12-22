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

// Badge visual untuk menampilkan status kehadiran Siswa (Hadir, Izin, atau Alpa)
@Composable
fun StatusKehadiranBadge(
    statusKehadiran: String,
    modifier: Modifier = Modifier
) {
    // Pilih warna latar dan teks sesuai status kehadiran
    val (bgColor, textColor) = when (statusKehadiran) {
        "Hadir" -> Color(0xFFD4EDDA) to Color(0xFF155724)
        "Izin" -> Color(0xFFFFF3CD) to Color(0xFF856404)
        "Alpa" -> Color(0xFFF8D7DA) to Color(0xFF721C24)
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Text(
            text = statusKehadiran,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
