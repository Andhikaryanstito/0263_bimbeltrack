package com.example.a0263_bimbeltrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class BannerType {
    ERROR,
    SUCCESS,
    INFO
}

// Komponen banner pemberitahuan lembut lengkap dengan ikon status (error, sukses, informasi)
@Composable
fun MessageBanner(
    message: String,
    type: BannerType = BannerType.INFO,
    modifier: Modifier = Modifier
) {
    val containerColor = when (type) {
        BannerType.ERROR -> MaterialTheme.colorScheme.errorContainer
        BannerType.SUCCESS -> MaterialTheme.colorScheme.secondaryContainer
        BannerType.INFO -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    }
    val contentColor = when (type) {
        BannerType.ERROR -> MaterialTheme.colorScheme.onErrorContainer
        BannerType.SUCCESS -> MaterialTheme.colorScheme.onSecondaryContainer
        BannerType.INFO -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    val icon = when (type) {
        BannerType.ERROR -> Icons.Rounded.ErrorOutline
        BannerType.SUCCESS -> Icons.Rounded.CheckCircle
        BannerType.INFO -> Icons.Rounded.Info
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.16f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                color = contentColor,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
