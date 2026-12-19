package com.example.a0263_bimbeltrack.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class BannerType {
    ERROR,
    SUCCESS,
    INFO
}

/**
 * Komponen reusable banner pemberitahuan (error, sukses, atau informasi).
 */
@Composable
fun MessageBanner(
    message: String,
    type: BannerType = BannerType.INFO,
    modifier: Modifier = Modifier
) {
    val containerColor = when (type) {
        BannerType.ERROR -> MaterialTheme.colorScheme.errorContainer
        BannerType.SUCCESS -> MaterialTheme.colorScheme.primaryContainer
        BannerType.INFO -> MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = when (type) {
        BannerType.ERROR -> MaterialTheme.colorScheme.onErrorContainer
        BannerType.SUCCESS -> MaterialTheme.colorScheme.onPrimaryContainer
        BannerType.INFO -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(12.dp),
            color = contentColor,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
