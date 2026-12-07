package com.agestif.musetalk.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.agestif.musetalk.data.AppTheme

/**
 * Tema Muse Talk (token-build: token warna -> ColorScheme Compose).
 * 5 tema dari video referensi: Terang, Gelap, Biru, Hijau, Pink.
 * Setiap tema adalah ColorScheme penuh (bukan sekadar aksen), supaya
 * kontras teks tetap memenuhi Material 3 (4.5:1 untuk body text).
 */
private val LightScheme = lightColorScheme(
    primary = Color(0xFF1A73E8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF001D35),
    secondary = Color(0xFF5F6368),
    onSecondary = Color.White,
    tertiary = Color(0xFF188038),
    background = Color(0xFFF8F9FA),
    onBackground = Color(0xFF202124),
    surface = Color.White,
    onSurface = Color(0xFF202124),
    surfaceVariant = Color(0xFFE8EAED),
    onSurfaceVariant = Color(0xFF5F6368),
    outline = Color(0xFFDADCE0)
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF001D35),
    primaryContainer = Color(0xFF00458F),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFF9AA0A6),
    onSecondary = Color(0xFF202124),
    tertiary = Color(0xFF81C995),
    background = Color(0xFF04050A),
    onBackground = Color(0xFFE8EAED),
    surface = Color(0xFF12141A),
    onSurface = Color(0xFFE8EAED),
    surfaceVariant = Color(0xFF1F222B),
    onSurfaceVariant = Color(0xFF9AA0A6),
    outline = Color(0xFF3C4043)
)

private val BlueScheme = darkColorScheme(
    primary = Color(0xFF4DA3FF),
    onPrimary = Color(0xFF001D35),
    primaryContainer = Color(0xFF0B3D91),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFF7FB8FF),
    onSecondary = Color(0xFF001D35),
    tertiary = Color(0xFF6EE7B7),
    background = Color(0xFF04122B),
    onBackground = Color(0xFFE3F0FF),
    surface = Color(0xFF0A1F44),
    onSurface = Color(0xFFE3F0FF),
    surfaceVariant = Color(0xFF12294F),
    onSurfaceVariant = Color(0xFF9DBFE8),
    outline = Color(0xFF2C4A73)
)

private val GreenScheme = darkColorScheme(
    primary = Color(0xFF34D399),
    onPrimary = Color(0xFF052E1B),
    primaryContainer = Color(0xFF065F46),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFF6EE7B7),
    onSecondary = Color(0xFF052E1B),
    tertiary = Color(0xFF4DA3FF),
    background = Color(0xFF04170E),
    onBackground = Color(0xFFE3F5EA),
    surface = Color(0xFF0A2417),
    onSurface = Color(0xFFE3F5EA),
    surfaceVariant = Color(0xFF123524),
    onSurfaceVariant = Color(0xFF9DBFA9),
    outline = Color(0xFF2C5A40)
)

private val PinkScheme = darkColorScheme(
    primary = Color(0xFFF472B6),
    onPrimary = Color(0xFF3B0A24),
    primaryContainer = Color(0xFF9D174D),
    onPrimaryContainer = Color(0xFFFBCFE8),
    secondary = Color(0xFFF9A8D4),
    onSecondary = Color(0xFF3B0A24),
    tertiary = Color(0xFF4DA3FF),
    background = Color(0xFF1F0714),
    onBackground = Color(0xFFFDE7F3),
    surface = Color(0xFF2E0C1E),
    onSurface = Color(0xFFFDE7F3),
    surfaceVariant = Color(0xFF3D1226),
    onSurfaceVariant = Color(0xFFE8A8C8),
    outline = Color(0xFF6B2D47)
)

fun colorSchemeFor(theme: AppTheme): ColorScheme = when (theme) {
    AppTheme.LIGHT -> LightScheme
    AppTheme.DARK -> DarkScheme
    AppTheme.BLUE -> BlueScheme
    AppTheme.GREEN -> GreenScheme
    AppTheme.PINK -> PinkScheme
}

@Composable
fun MuseTalkTheme(theme: AppTheme, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colorSchemeFor(theme),
        content = content
    )
}
