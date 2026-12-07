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
 * Tema Muse Talk — JIPLAKAN video referensi "Muse Talk" by Ler.
 * Warna disampel dari frame video (lihat VIDEO_DESIGN_SPEC.md):
 *
 * - Latar app Terang: PUTIH nyaris murni #FAFAFA, kartu putih, panel abu
 *   #F0F0F0, teks hitam #111111, tombol aksi hitam, aksen merah #F43F3F.
 * - Gelap: latar #121212, kartu #1E1E1E (bukan #0A0A0E).
 * - Biru / Hijau / Pink di video = latar PUTIH + aksen warna (BUKAN latar
 *   gelap). Hanya Gelap yang latar hitam.
 * - Latar DATAR, tanpa gradient.
 */

/** Palet tetap video (sama di semua tema). */
object VideoPalette {
    /** Highlight kuning pucat untuk @mention di teks dan kata cocok di Cari. */
    val YellowHighlight = Color(0xFFFDE68A)
    /** Dot online hijau (sampel frame: #35A366). */
    val GreenOnline = Color(0xFF35A366)
    /** Teks status hijau gelap ("ACC · dikirim dalam beberapa menit"). */
    val GreenStatusText = Color(0xFF2E7D32)
    /** Merah badge angka / "Kosong" (sampel frame: #F83C3D). */
    val RedBadge = Color(0xFFF43F3F)
    /** Merah badge YOUTUBE (sampel frame: #DD3238). */
    val YoutubeRed = Color(0xFFE03131)
    /** Teks merah banner slot kosong. */
    val RedText = Color(0xFFDC2626)
    /** Latar banner slot kosong (merah muda sangat muda). */
    val RedBannerBg = Color(0xFFFFF0F0)
    /** Abu slot "Terjadwal" di grid jadwal. */
    val SlotScheduled = Color(0xFF9CA3AF)
    /** Abu sangat muda slot "Belum" di grid jadwal. */
    val SlotEmpty = Color(0xFFE5E7EB)
    /** Gradasi ungu lock screen ringkasan pagi (bukan warna app). */
    val LockTop = Color(0xFF383860)
    val LockBottom = Color(0xFF685080)

    /** Warna dot anggota (hue dari video: cokelat, ungu, biru, merah, ...). */
    private val MemberColors = listOf(
        Color(0xFFB45309),
        Color(0xFF7C3AED),
        Color(0xFF2563EB),
        Color(0xFFE5484D),
        Color(0xFF059669),
        Color(0xFFEA580C)
    )

    /** Warna dot yang stabil per nama (hash nama -> palet tetap). */
    fun memberColor(name: String): Color {
        val idx = (name.hashCode() and 0x7FFFFFFF) % MemberColors.size
        return MemberColors[idx]
    }
}

private val LightScheme = lightColorScheme(
    primary = Color(0xFF111111),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5E5E5),
    onPrimaryContainer = Color(0xFF111111),
    secondary = Color(0xFF6B7280),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0F0F0),
    onSecondaryContainer = Color(0xFF3A3A44),
    tertiary = Color(0xFFF43F3F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0F0),
    onTertiaryContainer = Color(0xFFB91C1C),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF111111),
    surface = Color.White,
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = Color(0xFF6B7280),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFF0F0F0),
    surfaceContainerHigh = Color(0xFFE8E8E8),
    surfaceContainerHighest = Color(0xFFE0E0E0),
    outline = Color(0xFFE5E5E5),
    outlineVariant = Color(0xFFEFEFEF),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFF5F5F5),
    onPrimary = Color(0xFF111111),
    primaryContainer = Color(0xFF2A2A2A),
    onPrimaryContainer = Color(0xFFF5F5F5),
    secondary = Color(0xFFA1A1AA),
    onSecondary = Color(0xFF111111),
    secondaryContainer = Color(0xFF2A2A2A),
    onSecondaryContainer = Color(0xFFD9D9E0),
    tertiary = Color(0xFFFF5A5F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF3A1013),
    onTertiaryContainer = Color(0xFFFFD7D8),
    background = Color(0xFF121212),
    onBackground = Color(0xFFF5F5F5),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFF5F5F5),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceContainerLowest = Color(0xFF0A0A0A),
    surfaceContainerLow = Color(0xFF181818),
    surfaceContainer = Color(0xFF1E1E1E),
    surfaceContainerHigh = Color(0xFF2A2A2A),
    surfaceContainerHighest = Color(0xFF333333),
    outline = Color(0xFF333333),
    outlineVariant = Color(0xFF262626),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF111111)
)

/** Biru di video: latar PUTIH + aksen biru (bukan latar gelap). */
private val BlueScheme = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF3B82F6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8F0F8),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = Color(0xFFF43F3F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0F0),
    onTertiaryContainer = Color(0xFFB91C1C),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF111111),
    surface = Color.White,
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFE8F0F8),
    onSurfaceVariant = Color(0xFF5B6B80),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFE8F0F8),
    surfaceContainerHigh = Color(0xFFDCE8F5),
    surfaceContainerHighest = Color(0xFFD0DEF0),
    outline = Color(0xFFDBEAFE),
    outlineVariant = Color(0xFFE8F0F8),
    error = Color(0xFFDC2626),
    onError = Color.White
)

/** Hijau di video: latar PUTIH + aksen hijau (bukan latar gelap). */
private val GreenScheme = lightColorScheme(
    primary = Color(0xFF16A34A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCFCE7),
    onPrimaryContainer = Color(0xFF14532D),
    secondary = Color(0xFF22C55E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9F7EF),
    onSecondaryContainer = Color(0xFF14532D),
    tertiary = Color(0xFFF43F3F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0F0),
    onTertiaryContainer = Color(0xFFB91C1C),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF111111),
    surface = Color.White,
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFE9F7EF),
    onSurfaceVariant = Color(0xFF5B7B65),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFE9F7EF),
    surfaceContainerHigh = Color(0xFFDDF0E4),
    surfaceContainerHighest = Color(0xFFD2E9DA),
    outline = Color(0xFFDCFCE7),
    outlineVariant = Color(0xFFE9F7EF),
    error = Color(0xFFDC2626),
    onError = Color.White
)

/** Pink di video: latar PUTIH + aksen pink (bukan latar gelap). */
private val PinkScheme = lightColorScheme(
    primary = Color(0xFFDB2777),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFCE7F3),
    onPrimaryContainer = Color(0xFF831843),
    secondary = Color(0xFFEC4899),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFDF2F8),
    onSecondaryContainer = Color(0xFF831843),
    tertiary = Color(0xFFF43F3F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0F0),
    onTertiaryContainer = Color(0xFFB91C1C),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF111111),
    surface = Color.White,
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFFDF2F8),
    onSurfaceVariant = Color(0xFF7B5B6B),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFFDF2F8),
    surfaceContainerHigh = Color(0xFFF9E3EF),
    surfaceContainerHighest = Color(0xFFF5D5E6),
    outline = Color(0xFFFCE7F3),
    outlineVariant = Color(0xFFFDF2F8),
    error = Color(0xFFDC2626),
    onError = Color.White
)

fun colorSchemeFor(theme: AppTheme): ColorScheme = when (theme) {
    AppTheme.LIGHT -> LightScheme
    AppTheme.DARK -> DarkScheme
    AppTheme.BLUE -> BlueScheme
    AppTheme.GREEN -> GreenScheme
    AppTheme.PINK -> PinkScheme
}

/** Tipografi: judul layar ExtraBold besar seperti headline video. */
private val MuseTalkTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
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

/** Bentuk: kartu bersudut besar, semua kontrol pill, sesuai video. */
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
