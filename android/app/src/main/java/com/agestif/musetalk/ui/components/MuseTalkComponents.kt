package com.agestif.musetalk.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.AppTheme
import com.agestif.musetalk.data.ChatMessage
import com.agestif.musetalk.data.Member
import com.agestif.musetalk.data.SummaryBuilder
import com.agestif.musetalk.data.parseIso
import com.agestif.musetalk.ui.theme.VideoPalette
import com.agestif.musetalk.ui.theme.colorSchemeFor

/**
 * Komponen bersama Muse Talk — JIPLAKAN video referensi "Muse Talk" by Ler
 * (lihat VIDEO_DESIGN_SPEC.md):
 * - Kartu putih, sudut besar (20dp), bayangan lembut, TANPA border.
 * - Panel dalam: abu sangat muda #F0F0F0 (surfaceVariant), tanpa border.
 * - Tombol aksi: pill hitam isi, teks putih. Sekunder: outline abu, pill.
 * - @mention di teks: highlight kuning pucat. Dot online hijau.
 * Hanya tampilan; tidak ada logika bisnis di sini.
 */

/** Judul layar ala video: ExtraBold besar + subjudul abu. */
@Composable
fun ScreenTitle(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.headlineLarge)
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Kartu section: permukaan tema, sudut 20dp, bayangan lembut, tanpa border. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

/** Judul section + subjudul abu-abu, seperti "Komentar / 4 menunggu keputusanmu". */
@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Text field gaya video: berisi abu lembut, sudut 16dp, tanpa outline kasar. */
@Composable
fun MuseTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = Int.MAX_VALUE,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Transparent,
            disabledBorderColor = Color.Transparent
        )
    )
}

/** Tombol aksi utama: pill penuh, tinggi 48dp, label tebal. */
@Composable
fun MuseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 20.dp),
        content = content
    )
}

@Composable
fun MuseButtonText(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    MuseButton(onClick, modifier, enabled) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Tombol sekunder: pill outline. */
@Composable
fun MuseOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        enabled = enabled,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        contentPadding = PaddingValues(horizontal = 16.dp),
        content = content
    )
}

@Composable
fun MuseOutlinedButtonText(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    MuseOutlinedButton(onClick, modifier, enabled) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Chip pill ala video: terpilih = isi primary, tidak = permukaan + border. */
@Composable
fun MuseChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface,
        border = if (selected) null
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/** Avatar lingkaran dengan huruf awal nama, seperti di video. */
@Composable
fun AvatarCircle(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initial,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/** Dot online hijau / abu (video: hijau #35A366). */
@Composable
fun StatusDot(
    online: Boolean,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (online) VideoPalette.GreenOnline
                else MaterialTheme.colorScheme.outline
            )
    )
}

/** Dot warna anggota (warna stabil per nama, hue dari video). */
@Composable
fun MemberDot(
    name: String,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(VideoPalette.memberColor(name))
    )
}

/** Teks "aktif N mnt lalu" dari lastSeen ISO-8601. */
fun lastSeenText(lastSeen: String?): String {
    if (lastSeen.isNullOrBlank()) return "offline"
    val seen = parseIso(lastSeen)
    if (seen <= 0L) return "offline"
    val mins = ((System.currentTimeMillis() - seen) / 60_000L).coerceAtLeast(0L)
    return when {
        mins < 1L -> "baru saja"
        mins < 60L -> "aktif $mins mnt lalu"
        else -> "aktif ${mins / 60} jam lalu"
    }
}

/** Badge platform kecil (YOUTUBE merah, TIKTOK hitam/putih adaptif), huruf kapital tebal. */
@Composable
fun PlatformBadge(platform: String?, modifier: Modifier = Modifier) {
    val p = (platform ?: "?").lowercase()
    val bg: Color
    val fg: Color
    when (p) {
        "youtube" -> { bg = VideoPalette.YoutubeRed; fg = Color.White }
        "tiktok" -> { bg = MaterialTheme.colorScheme.onSurface; fg = MaterialTheme.colorScheme.surface }
        "instagram" -> { bg = Color(0xFFC13584); fg = Color.White }
        "facebook" -> { bg = Color(0xFF1877F2); fg = Color.White }
        else -> { bg = MaterialTheme.colorScheme.secondaryContainer; fg = MaterialTheme.colorScheme.onSecondaryContainer }
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            p.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg
        )
    }
}

/**
 * Swatch tema ala video: kartu mini berisi 3 garis warna tema + label di
 * bawah, centang di pojok kanan atas kalau terpilih.
 */
@Composable
fun ThemeSwatch(
    theme: AppTheme,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = colorSchemeFor(theme)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(width = 64.dp, height = 76.dp)) {
            Surface(
                onClick = onClick,
                shape = RoundedCornerShape(16.dp),
                color = scheme.surface,
                border = BorderStroke(
                    if (selected) 2.dp else 1.dp,
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.size(width = 64.dp, height = 76.dp)
            ) {
                Column(
                    Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        Modifier.fillMaxWidth(0.75f).height(6.dp)
                            .clip(RoundedCornerShape(3.dp)).background(scheme.primary)
                    )
                    Box(
                        Modifier.fillMaxWidth(0.95f).height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(scheme.onSurfaceVariant.copy(alpha = 0.55f))
                    )
                    Box(
                        Modifier.fillMaxWidth(0.55f).height(6.dp)
                            .clip(RoundedCornerShape(3.dp)).background(scheme.tertiary)
                    )
                }
            }
            if (selected) {
                Box(
                    Modifier.size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .align(Alignment.TopEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "✓",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Preview mini-chat untuk layar "Tema & warna" (seperti di video). */
@Composable
fun ThemePreviewCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "M",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Muse Talk", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "4 anggota",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Diorama Cerita & Angker Story",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
            Surface(
                shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    "Kawah Ijen tayang 09.00",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Yura Klip",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(end = 4.dp, bottom = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            "Siap, Part 12 nyusul",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Ketik pesan...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                )
            }
        }
    }
}

/** Stepper minus/plus bundar untuk interval, dengan nilai di tengah. */
@Composable
fun Stepper(
    valueText: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Surface(
            onClick = onDecrease,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("−", style = MaterialTheme.typography.titleLarge)
            }
        }
        Text(
            valueText,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 14.dp)
        )
        Surface(
            onClick = onIncrease,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("+", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

/** State kosong: lingkaran "M" + judul + penjelasan, di tengah layar. */
@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "M",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/** Label kecil kapital abu-abu, seperti "PILIH TEMA" di video. */
@Composable
fun MiniLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

/**
 * Teks dengan highlight kuning pucat pada @mention (video: "@Yura Klip"
 * diberi latar kuning di dalam teks pesan).
 */
@Composable
fun MentionText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val annotated = remember(text) {
        buildAnnotatedString {
            val regex = Regex("@([A-Za-z0-9_\\-.]+)")
            var last = 0
            for (m in regex.findAll(text)) {
                if (m.range.first > last) append(text.substring(last, m.range.first))
                withStyle(
                    SpanStyle(
                        background = VideoPalette.YellowHighlight,
                        color = Color(0xFF111111)
                    )
                ) { append(m.value) }
                last = m.range.last + 1
            }
            if (last < text.length) append(text.substring(last))
        }
    }
    Text(annotated, modifier = modifier, style = style, color = color)
}

/** Teks dengan highlight kuning pada kata yang cocok dengan [query] (Cari). */
@Composable
fun HighlightText(
    text: String,
    query: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val annotated = remember(text, query) {
        if (query.isBlank()) {
            buildAnnotatedString { append(text) }
        } else {
            buildAnnotatedString {
                val lower = text.lowercase()
                val q = query.lowercase()
                var idx = 0
                var pos = lower.indexOf(q, idx)
                while (pos >= 0) {
                    if (pos > idx) append(text.substring(idx, pos))
                    withStyle(
                        SpanStyle(
                            background = VideoPalette.YellowHighlight,
                            color = Color(0xFF111111)
                        )
                    ) { append(text.substring(pos, pos + q.length)) }
                    idx = pos + q.length
                    pos = lower.indexOf(q, idx)
                }
                if (idx < text.length) append(text.substring(idx))
            }
        }
    }
    Text(annotated, modifier = modifier, style = style, color = color)
}

/**
 * Bar input chat ala video: tombol "+" lingkaran, field pill abu,
 * tombol kirim lingkaran hitam dengan "▶" putih.
 */
@Composable
fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Ketik pesan...",
    showPlus: Boolean = true,
    onPlusClick: () -> Unit = {},
    sendEnabled: Boolean = true
) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showPlus) {
            Surface(
                onClick = onPlusClick,
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+", style = MaterialTheme.typography.titleLarge)
                }
            }
            Spacer(Modifier.width(10.dp))
        }
        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            TextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLines = 4,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                )
            )
        }
        Spacer(Modifier.width(10.dp))
        Surface(
            onClick = { if (sendEnabled) onSend() },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("▶", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

/**
 * Panel "Status Muse" ala video: kartu abu berisi daftar anggota +
 * status online. Ketuk baris anggota = buka DM. Header bisa diciutkan.
 */
@Composable
fun StatusMuseCard(
    members: List<Member>,
    myName: String,
    onMemberClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val others = members.filter { it.name != myName }
    if (others.isEmpty()) return
    var expanded by remember { mutableStateOf(true) }
    val onlineCount = others.count { SummaryBuilder.isOnline(it) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(Modifier.padding(14.dp)) {
            Surface(
                onClick = { expanded = !expanded },
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Status Muse",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "$onlineCount online",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        if (expanded) "  ▾" else "  ▸",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (expanded) {
                Spacer(Modifier.height(10.dp))
                for (m in others) {
                    val online = SummaryBuilder.isOnline(m)
                    Surface(
                        onClick = { onMemberClick(m.name) },
                        color = Color.Transparent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarCircle(name = m.name, size = 36.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                m.name,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f)
                            )
                            StatusDot(online, size = 8.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (online) "online" else lastSeenText(m.lastSeen),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (online) VideoPalette.GreenOnline
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Bubble chat ala video: kiri (agen) kartu putih bayangan lembut + avatar,
 * nama pengirim tebal di atas pesan; kanan (milikku) abu muda, tanpa nama.
 * @mention di dalam teks di-highlight kuning. Tanpa jam di bubble.
 */
@Composable
fun ChatBubble(
    msg: ChatMessage,
    isMine: Boolean,
    modifier: Modifier = Modifier
) {
    val bubbleShape = if (isMine) {
        RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
    } else {
        RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)
    }
    val bg = if (isMine) MaterialTheme.colorScheme.surfaceVariant
    else MaterialTheme.colorScheme.surface
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isMine) {
            AvatarCircle(name = msg.from ?: "?", size = 32.dp)
            Spacer(Modifier.width(8.dp))
        }
        Surface(
            shape = bubbleShape,
            color = bg,
            shadowElevation = if (isMine) 0.dp else 2.dp,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (!isMine) {
                    Text(msg.from ?: "?", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(2.dp))
                }
                MentionText(msg.text ?: "")
            }
        }
    }
}

/** Baris thread DM di tab Anggota: avatar + nama + preview + jam. */
@Composable
fun DmListRow(
    peerName: String,
    preview: String?,
    timeText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarCircle(name = peerName, size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(peerName, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(2.dp))
                Text(
                    preview ?: "Belum ada pesan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!timeText.isNullOrBlank()) {
                Text(
                    timeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
