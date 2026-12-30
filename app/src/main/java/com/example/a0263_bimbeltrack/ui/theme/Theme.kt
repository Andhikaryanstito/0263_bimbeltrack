package com.example.a0263_bimbeltrack.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlueLight,
    onPrimary = IndigoDeep,
    primaryContainer = IndigoPrimary,
    onPrimaryContainer = IceBlueContainer,
    secondary = TealLight,
    onSecondary = TealDeep,
    secondaryContainer = TealDeep,
    onSecondaryContainer = MintContainer,
    tertiary = AmberAccent,
    background = DarkBackground,
    onBackground = Color(0xFFF1F5F9),
    surface = DarkSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outlineVariant = DarkBorder,
    error = Color(0xFFF87171),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = RoseErrorContainer
)

private val LightSiswaColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IceBlueContainer,
    onPrimaryContainer = IndigoDeep,
    secondary = SkyBlueAccent,
    onSecondary = Color.White,
    secondaryContainer = IceBlueContainer,
    onSecondaryContainer = IndigoDeep,
    tertiary = AmberAccent,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = Color(0xFF78350F),
    background = MistBackground,
    onBackground = InkDark,
    surface = PureWhiteSurface,
    onSurface = InkDark,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    outlineVariant = SubtleBorder,
    error = RoseError,
    onError = Color.White,
    errorContainer = RoseErrorContainer,
    onErrorContainer = Color(0xFF991B1B)
)

// Tema terpadu Sculpted Sapphire untuk Siswa maupun Tentor agar tampilan konsisten dan tidak membingungkan
@Composable
fun _0263_bimbeltrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightSiswaColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Diseragamkan ke satu palet Sculpted Sapphire (Biru Royal/Sky) untuk kedua peran; pembeda peran lewat badge & kode SIS/TNT
@Composable
fun RoleColorTheme(
    isTentor: Boolean,
    content: @Composable () -> Unit
) {
    val scheme = if (isTentor) LightSiswaColorScheme else LightSiswaColorScheme
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography,
        content = content
    )
}

// Mengatur warna ikon status bar (jam, wifi, baterai): true = ikon gelap, false = ikon putih
@Composable
fun StatusBarIconStyle(darkIcons: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkIcons
        }
    }
}
