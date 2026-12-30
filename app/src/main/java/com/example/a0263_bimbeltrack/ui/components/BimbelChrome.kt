package com.example.a0263_bimbeltrack.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a0263_bimbeltrack.ui.theme.BadgeRed
import com.example.a0263_bimbeltrack.ui.theme.IceBlueContainer
import com.example.a0263_bimbeltrack.ui.theme.IndigoPrimary
import com.example.a0263_bimbeltrack.ui.theme.PureWhiteSurface
import com.example.a0263_bimbeltrack.ui.theme.SkyBlueSoft
import com.example.a0263_bimbeltrack.ui.theme.SlateMuted
import com.example.a0263_bimbeltrack.ui.theme.SubtleBorder
import com.example.a0263_bimbeltrack.ui.theme.TealPrimary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class MainNavTab {
    BERANDA,
    PROGRAM,
    JADWAL,
    EVALUASI
}

private data class PillNavItem(
    val tab: MainNavTab,
    val label: String,
    val icon: ImageVector,
    val showBadgeDot: Boolean = false
)

// Bottom Navigation Bar terang klasik berbatas tegas (persisten di 4 tab utama, anti menutupi konten)
@Composable
fun FloatingPillBottomBar(
    isTentor: Boolean,
    selectedTab: MainNavTab,
    jadwalBadgeCount: Int = 0,
    onSelectTab: (MainNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        PillNavItem(MainNavTab.BERANDA, "Beranda", Icons.Rounded.Home),
        PillNavItem(
            MainNavTab.PROGRAM,
            if (isTentor) "Program" else "Katalog",
            Icons.AutoMirrored.Rounded.MenuBook
        ),
        PillNavItem(
            MainNavTab.JADWAL,
            "Jadwal",
            Icons.Rounded.CalendarMonth,
            showBadgeDot = jadwalBadgeCount > 0
        ),
        PillNavItem(
            MainNavTab.EVALUASI,
            "Evaluasi",
            Icons.AutoMirrored.Rounded.Assignment
        )
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = PureWhiteSurface,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(SubtleBorder)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = item.tab == selectedTab
                    val activeTint = IndigoPrimary
                    val inactiveTint = SlateMuted

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { if (!selected) onSelectTab(item.tab) }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) IceBlueContainer else Color.Transparent)
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = if (selected) activeTint else inactiveTint,
                                    modifier = Modifier.size(21.dp)
                                )
                                if (item.showBadgeDot && !selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .align(Alignment.TopEnd)
                                            .offset(x = 3.dp, y = (-2).dp)
                                            .clip(CircleShape)
                                            .background(BadgeRed)
                                    )
                                }
                            }
                        }
                        Text(
                            text = item.label,
                            color = if (selected) activeTint else inactiveTint,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// Search Bar 1 baris rapi sejajar tombol Cari (anti placeholder membungkus 2 baris)
@Composable
fun CompactSearchBarRow(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { onQueryChange(it.replace("\n", "")) },
            placeholder = {
                Text(
                    text = placeholder,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hapus pencarian",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhiteSurface,
                unfocusedContainerColor = PureWhiteSurface,
                unfocusedBorderColor = SubtleBorder
            ),
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
        )
        Button(
            onClick = onSearch,
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.height(52.dp)
        ) {
            Text("Cari", fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

// Avatar inisial bulat rapi (dekorasi visual murni, tanpa fitur upload foto & tanpa centang verifikasi)
@Composable
fun InitialsAvatar(
    name: String,
    backgroundColor: Color,
    contentColor: Color = Color.White,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val initials = buildInitials(name)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = contentColor,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.34f).sp,
            maxLines = 1
        )
    }
}

fun buildInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "BT"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

// Grafik garis mini (sparkline) murni dari data riil nilai_latihan status Hadir (>= 2 titik)
@Composable
fun EvaluasiSparkline(
    scores: List<Int>,
    isTentor: Boolean,
    modifier: Modifier = Modifier
) {
    if (scores.size < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = if (scores.size == 1) "1 nilai tercatat: ${scores.first()}" else "Belum cukup data tren",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        return
    }

    val startColor = IndigoPrimary
    val endColor = TealPrimary

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
    ) {
        val maxVal = 100f
        val minVal = (scores.minOrNull()?.toFloat() ?: 0f).coerceAtMost(60f)
        val range = (maxVal - minVal).coerceAtLeast(10f)

        val padX = 6f
        val padY = 6f
        val drawW = (size.width - padX * 2).coerceAtLeast(1f)
        val drawH = (size.height - padY * 2).coerceAtLeast(1f)
        val stepX = drawW / (scores.size - 1).coerceAtLeast(1)

        val points = scores.mapIndexed { idx, value ->
            val x = padX + idx * stepX
            val normalized = ((value - minVal) / range).coerceIn(0f, 1f)
            val y = padY + drawH * (1f - normalized)
            Offset(x, y)
        }

        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                val prev = points[i - 1]
                val curr = points[i]
                val midX = (prev.x + curr.x) / 2f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(endColor.copy(alpha = 0.18f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            brush = Brush.horizontalGradient(listOf(startColor, endColor)),
            style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(
            color = endColor,
            radius = 6f,
            center = points.last()
        )
    }
}

// Latar belakang lembut terpadu Sculpted Sapphire dengan gradasi tipis & bentuk orb transparan di sudut layar
@Composable
fun SapphireBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEDF4FF),
                        Color(0xFFF4F8FC),
                        Color(0xFFF6FBFA)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Orb biru lembut kanan atas
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SkyBlueSoft.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.06f),
                    radius = size.width * 0.62f
                ),
                radius = size.width * 0.62f,
                center = Offset(size.width * 0.92f, size.height * 0.06f)
            )
            // Cincin geometris tipis di kanan atas
            drawCircle(
                color = IndigoPrimary.copy(alpha = 0.055f),
                radius = size.width * 0.36f,
                center = Offset(size.width * 0.98f, size.height * 0.14f),
                style = Stroke(width = 2.dp.toPx())
            )
            // Orb teal lembut kiri bawah (menyatukan identitas gradasi Biru-Teal khas BimbelTrack)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        TealPrimary.copy(alpha = 0.11f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.08f, size.height * 0.84f),
                    radius = size.width * 0.58f
                ),
                radius = size.width * 0.58f,
                center = Offset(size.width * 0.08f, size.height * 0.84f)
            )
            // Lengkungan dekoratif tipis di kiri bawah
            drawCircle(
                color = TealPrimary.copy(alpha = 0.05f),
                radius = size.width * 0.32f,
                center = Offset(-size.width * 0.06f, size.height * 0.68f),
                style = Stroke(width = 2.dp.toPx())
            )
        }
        content()
    }
}

// Aksen Canvas Aurora Silk Waves (Header 1) untuk header gradasi Login & Register
@Composable
fun AuroraSilkWavesOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Lengkungan lembut di sudut kiri atas sebagai kedalaman latar
        val upperSweep = Path().apply {
            moveTo(-w * 0.10f, 0f)
            lineTo(w * 0.44f, 0f)
            cubicTo(
                w * 0.34f, h * 0.26f,
                w * 0.14f, h * 0.48f,
                -w * 0.10f, h * 0.62f
            )
            close()
        }
        drawPath(
            path = upperSweep,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.085f),
                    Color.White.copy(alpha = 0.015f)
                ),
                start = Offset(0f, 0f),
                end = Offset(w * 0.42f, h * 0.55f)
            )
        )

        // 2. Pita sutra utama (Aurora Silk Ribbon) melintas diagonal dari kiri bawah ke kanan atas
        val mainSilkRibbon = Path().apply {
            moveTo(-w * 0.08f, h * 0.58f)
            cubicTo(
                w * 0.24f, h * 0.40f,
                w * 0.60f, h * 0.50f,
                w * 1.08f, h * 0.12f
            )
            lineTo(w * 1.08f, h * 0.42f)
            cubicTo(
                w * 0.66f, h * 0.72f,
                w * 0.28f, h * 0.62f,
                -w * 0.08f, h * 0.84f
            )
            close()
        }
        drawPath(
            path = mainSilkRibbon,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.03f),
                    Color.White.copy(alpha = 0.115f),
                    Color.White.copy(alpha = 0.045f)
                ),
                start = Offset(0f, h * 0.75f),
                end = Offset(w, h * 0.20f)
            )
        )

        // 3. Pita gelombang bawah pelengkap agar transisi ke kartu putih terasa mengalir
        val lowerSilkWave = Path().apply {
            moveTo(-w * 0.05f, h * 0.90f)
            cubicTo(
                w * 0.28f, h * 0.66f,
                w * 0.70f, h * 0.80f,
                w * 1.06f, h * 0.56f
            )
            lineTo(w * 1.06f, h * 1.04f)
            lineTo(-w * 0.05f, h * 1.04f)
            close()
        }
        drawPath(
            path = lowerSilkWave,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.075f),
                    Color.Transparent
                ),
                startY = h * 0.58f,
                endY = h * 1.04f
            )
        )

        // 4. Garis puncak gelombang ultra-halus untuk kesan sutra presisi & serasi dengan Beranda
        val crestLine = Path().apply {
            moveTo(-w * 0.06f, h * 0.58f)
            cubicTo(
                w * 0.24f, h * 0.40f,
                w * 0.60f, h * 0.50f,
                w * 1.06f, h * 0.12f
            )
        }
        drawPath(
            path = crestLine,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.0f),
                    Color.White.copy(alpha = 0.18f),
                    Color.White.copy(alpha = 0.08f)
                )
            ),
            style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

// Helper format tanggal ISO YYYY-MM-DD menjadi "29 Des 2026"
fun formatTanggalPendek(isoDate: String): String {
    return try {
        val parsed = LocalDate.parse(isoDate.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
        val fmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID"))
        parsed.format(fmt)
    } catch (_: Exception) {
        isoDate
    }
}
