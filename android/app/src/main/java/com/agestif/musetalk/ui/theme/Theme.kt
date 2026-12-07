package com.agestif.musetalk.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agestif.musetalk.data.AppTheme

/**
 * Tema Muse Talk — mengikuti bahasa desain video referensi "Muse Talk" by Ler:
 * latar lembut, kartu putih/gelap bersudut besar, tombol aksi gelap (Terang) /
 * terang (Gelap) seperti tombol ACC hitam di video, aksen merah untuk badge
 * (YouTube / notifikasi), judul besar ekstra tebal, semua kontrol berbentuk pill.
 *
 * 5 tema: Terang, Gelap, Biru, Hijau, Pink. Terang & Gelap monokrom + merah
 * (seperti video); Biru/Hijau/Pink punya aksen vivid masing-masing.
 * Setiap tema adalah ColorScheme penuh supaya kontras teks tetap aman.
 */
private val LightScheme = lightColorScheme(
    primary = Color(0xFF131318),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7E7EC),
    onPrimaryContainer = Color(0xFF131318),
    secondary = Color(0xFF6B6B76),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDEDF2),
    onSecondaryContainer = Color(0xFF3A3A44),
    tertiary = Color(0xFFE5484D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFDECEC),
    onTertiaryContainer = Color(0xFF7A1F22),
    background = Color(0xFFF4F4F8),
    onBackground = Color(0xFF131318),
    surface = Color.White,
    onSurface = Color(0xFF131318),
    surfaceVariant = Color(0xFFEDEDF2),
    onSurfaceVariant = Color(0xFF6B6B76),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F7FA),
    surfaceContainer = Color(0xFFEFEFF3),
    surfaceContainerHigh = Color(0xFFE9E9EE),
    surfaceContainerHighest = Color(0xFFE3E3E9),
    outline = Color(0xFFE0E0E7),
    outlineVariant = Color(0xFFEDEDF2),
    error = Color(0xFFD92D20),
    onError = Color.White
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFF2F2F5),
    onPrimary = Color(0xFF131318),
    primaryContainer = Color(0xFF2C2C35),
    onPrimaryContainer = Color(0xFFF2F2F5),
    secondary = Color(0xFFA1A1AD),
    onSecondary = Color(0xFF131318),
    secondaryContainer = Color(0xFF26262E),
    onSecondaryContainer = Color(0xFFD9D9E0),
    tertiary = Color(0xFFFF5A5F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF3A1013),
    onTertiaryContainer = Color(0xFFFFD7D8),
    background = Color(0xFF0A0A0E),
    onBackground = Color(0xFFF2F2F5),
    surface = Color(0xFF15151B),
    onSurface = Color(0xFFF2F2F5),
    surfaceVariant = Color(0xFF22222A),
    onSurfaceVariant = Color(0xFFA1A1AD),
    surfaceContainerLowest = Color(0xFF08080B),
    surfaceContainerLow = Color(0xFF101015),
    surfaceContainer = Color(0xFF1A1A21),
    surfaceContainerHigh = Color(0xFF232329),
    surfaceContainerHighest = Color(0xFF2D2D36),
    outline = Color(0xFF33333D),
    outlineVariant = Color(0xFF232329),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF131318)
)

private val BlueScheme = darkColorScheme(
    primary = Color(0xFF5EA8FF),
    onPrimary = Color(0xFF001D35),
    primaryContainer = Color(0xFF0B3D91),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFF8FB8F5),
    onSecondary = Color(0xFF001D35),
    secondaryContainer = Color(0xFF12294F),
    onSecondaryContainer = Color(0xFFD3E3FD),
    tertiary = Color(0xFF6EE7B7),
    onTertiary = Color(0xFF052E1B),
    tertiaryContainer = Color(0xFF065F46),
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = Color(0xFF06122B),
    onBackground = Color(0xFFE3F0FF),
    surface = Color(0xFF0A1E44),
    onSurface = Color(0xFFE3F0FF),
    surfaceVariant = Color(0xFF12294F),
    onSurfaceVariant = Color(0xFF9DBFE8),
    surfaceContainerLowest = Color(0xFF040D1F),
    surfaceContainerLow = Color(0xFF081733),
    surfaceContainer = Color(0xFF0D2248),
    surfaceContainerHigh = Color(0xFF12294F),
    surfaceContainerHighest = Color(0xFF17305C),
    outline = Color(0xFF2C4A73),
    outlineVariant = Color(0xFF12294F),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF3B0A0A)
)

private val GreenScheme = darkColorScheme(
    primary = Color(0xFF3DDC97),
    onPrimary = Color(0xFF052E1B),
    primaryContainer = Color(0xFF065F46),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFF8FD8B0),
    onSecondary = Color(0xFF052E1B),
    secondaryContainer = Color(0xFF123524),
    onSecondaryContainer = Color(0xFFD1FAE5),
    tertiary = Color(0xFF5EA8FF),
    onTertiary = Color(0xFF001D35),
    tertiaryContainer = Color(0xFF0B3D91),
    onTertiaryContainer = Color(0xFFD3E3FD),
    background = Color(0xFF04170E),
    onBackground = Color(0xFFE3F5EA),
    surface = Color(0xFF0A2417),
    onSurface = Color(0xFFE3F5EA),
    surfaceVariant = Color(0xFF123524),
    onSurfaceVariant = Color(0xFF9DBFA9),
    surfaceContainerLowest = Color(0xFF02100A),
    surfaceContainerLow = Color(0xFF071C12),
    surfaceContainer = Color(0xFF0D2A1B),
    surfaceContainerHigh = Color(0xFF123524),
    surfaceContainerHighest = Color(0xFF17402D),
    outline = Color(0xFF2C5A40),
    outlineVariant = Color(0xFF123524),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF3B0A0A)
)

private val PinkScheme = darkColorScheme(
    primary = Color(0xFFFF7AB8),
    onPrimary = Color(0xFF3B0A24),
    primaryContainer = Color(0xFF9D174D),
    onPrimaryContainer = Color(0xFFFBCFE8),
    secondary = Color(0xFFF9A8D4),
    onSecondary = Color(0xFF3B0A24),
    secondaryContainer = Color(0xFF3D1226),
    onSecondaryContainer = Color(0xFFFBCFE8),
    tertiary = Color(0xFF5EA8FF),
    onTertiary = Color(0xFF001D35),
    tertiaryContainer = Color(0xFF0B3D91),
    onTertiaryContainer = Color(0xFFD3E3FD),
    background = Color(0xFF1F0714),
    onBackground = Color(0xFFFDE7F3),
    surface = Color(0xFF2E0C1E),
    onSurface = Color(0xFFFDE7F3),
    surfaceVariant = Color(0xFF3D1226),
    onSurfaceVariant = Color(0xFFE8A8C8),
    surfaceContainerLowest = Color(0xFF150410),
    surfaceContainerLow = Color(0xFF24091A),
    surfaceContainer = Color(0xFF331022),
    surfaceContainerHigh = Color(0xFF3D1226),
    surfaceContainerHighest = Color(0xFF4A1730),
    outline = Color(0xFF6B2D47),
    outlineVariant = Color(0xFF3D1226),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF3B0A0A)
)

fun colorSchemeFor(theme: AppTheme): ColorScheme = when (theme) {
    AppTheme.LIGHT -> LightScheme
    AppTheme.DARK -> DarkScheme
    AppTheme.BLUE -> BlueScheme
    AppTheme.GREEN -> GreenScheme
    AppTheme.PINK -> PinkScheme
}

/** Tipografi: judul besar ekstra tebal seperti di video, body rapi. */
private val MuseTalkTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.25).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

/** Bentuk: semua sudut besar dan pill, sesuai video. */
private val MuseTalkShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MuseTalkTheme(theme: AppTheme, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colorSchemeFor(theme),
        typography = MuseTalkTypography,
        shapes = MuseTalkShapes,
        content = content
    )
}
