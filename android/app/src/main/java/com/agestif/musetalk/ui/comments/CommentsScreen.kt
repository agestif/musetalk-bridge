package com.agestif.musetalk.ui.comments

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.CommentItem
import com.agestif.musetalk.data.CommentStatus
import com.agestif.musetalk.data.parseIso
import com.agestif.musetalk.ui.components.AvatarCircle
import com.agestif.musetalk.ui.components.EmptyState
import com.agestif.musetalk.ui.components.MemberDot
import com.agestif.musetalk.ui.components.MiniLabel
import com.agestif.musetalk.ui.components.MuseButtonText
import com.agestif.musetalk.ui.components.MuseChip
import com.agestif.musetalk.ui.components.MuseOutlinedButtonText
import com.agestif.musetalk.ui.components.MuseTextField
import com.agestif.musetalk.ui.components.PlatformBadge
import com.agestif.musetalk.ui.components.ScreenTitle
import com.agestif.musetalk.ui.components.SectionCard
import com.agestif.musetalk.ui.theme.VideoPalette

/**
 * Inbox moderasi komentar (satu tempat untuk semua platform).
 * Generik: platform/channel hanya label; nambah platform = data baru,
 * bukan layar baru.
 * Tampilan JIPLAKAN video: judul besar, chips filter (aktif = pill hitam),
 * kartu putih sudut besar, badge platform, kotak draf abu, tombol ACC hitam
 * + Ubah/Lewati outline, status hijau setelah ACC, dialog Ubah.
 * Logika tidak berubah.
 */
@Composable
fun CommentsScreen(vm: CommentsViewModel) {
    val comments by vm.comments.collectAsState()
    var filter by remember { mutableStateOf("semua") }
    val platforms = remember(comments) {
        comments.mapNotNull { it.platform?.lowercase() }.distinct().sorted()
    }
    val visible = if (filter == "semua") comments
    else comments.filter { it.platform?.equals(filter, ignoreCase = true) == true }
    val pending = visible.filter { it.status == CommentStatus.baru || it.status == CommentStatus.draf }
    val done = visible.filter { it.status != CommentStatus.baru && it.status != CommentStatus.draf }

    if (comments.isEmpty()) {
        Column(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EmptyState(
                title = "Belum ada komentar masuk.",
                body = "Agen Muse mengecek komentar tiap 2 jam (bisa diubah di Pengaturan) lalu menaruhnya di sini beserta draf balasan. Kamu tinggal ACC, Ubah, atau Lewati."
            )
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(12.dp)) }
        item {
            ScreenTitle(
                "Komentar",
                if (pending.isNotEmpty()) "${pending.size} komentar menunggu keputusanmu"
                else "Semua komentar sudah diputuskan."
            )
        }
        item {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MuseChip(selected = filter == "semua", onClick = { filter = "semua" }) {
                    Text("Semua ${comments.size}", style = MaterialTheme.typography.labelLarge)
                }
                for (p in platforms) {
                    val n = comments.count { it.platform?.equals(p, ignoreCase = true) == true }
                    MuseChip(selected = filter == p, onClick = { filter = p }) {
                        Text(
                            "${p.replaceFirstChar { it.uppercaseChar() }} $n",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
        items(pending, key = { it.id }) { c ->
            CommentCard(c, vm, editable = true)
        }
        if (done.isNotEmpty()) {
            item {
                MiniLabel("Sudah diputuskan (${done.size})", modifier = Modifier.padding(top = 4.dp))
            }
            items(done, key = { it.id }) { c ->
                CommentCard(c, vm, editable = false)
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun CommentCard(c: CommentItem, vm: CommentsViewModel, editable: Boolean) {
    var draft by remember(c.id, c.draft) { mutableStateOf(c.draft ?: "") }
    var editing by remember { mutableStateOf(false) }

    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false; draft = c.draft ?: "" },
            title = { Text("Ubah balasan", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column {
                    Text(
                        "@${c.author ?: "?"} · ${c.platform ?: "?"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    MuseTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                MuseButtonText(text = "Simpan & ACC", onClick = {
                    vm.approveEdited(c.id, draft)
                    editing = false
                })
            },
            dismissButton = {
                MuseOutlinedButtonText(text = "Batal", onClick = {
                    editing = false
                    draft = c.draft ?: ""
                })
            }
        )
    }

    SectionCard {
        // Baris atas: avatar + nama + waktu, badge platform di kanan.
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarCircle(name = c.author ?: "?", size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("@${c.author ?: "?"}", style = MaterialTheme.typography.titleSmall)
                Text(
                    relativeTime(c.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            PlatformBadge(platform = c.platform)
        }
        // Baris channel: dot warna + "Channel · Judul".
        if (!c.channel.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MemberDot(name = c.channel, size = 7.dp)
                Spacer(Modifier.width(5.dp))
                Text(
                    c.channel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(c.text ?: "", style = MaterialTheme.typography.bodyMedium)
        if (!c.url.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                c.url,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!c.draft.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            // Kotak draf abu ala video.
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Draf balasan",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                "dibuat AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(c.draft ?: "", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (editable) {
            Spacer(Modifier.height(12.dp))
            Row {
                MuseButtonText(text = "ACC", onClick = { vm.approve(c.id) })
                Spacer(Modifier.width(8.dp))
                MuseOutlinedButtonText(text = "Ubah", onClick = { editing = true })
                Spacer(Modifier.width(8.dp))
                MuseOutlinedButtonText(text = "Lewati", onClick = { vm.skip(c.id) })
            }
        } else {
            Spacer(Modifier.height(12.dp))
            when (c.status) {
                CommentStatus.acc -> Text(
                    "ACC · dikirim dalam beberapa menit",
                    style = MaterialTheme.typography.labelMedium,
                    color = VideoPalette.GreenStatusText
                )
                CommentStatus.ubah -> Text(
                    "Diubah · dikirim dalam beberapa menit",
                    style = MaterialTheme.typography.labelMedium,
                    color = VideoPalette.GreenStatusText
                )
                CommentStatus.terkirim -> Surface(
                    shape = RoundedCornerShape(50),
                    color = VideoPalette.GreenOnline
                ) {
                    Text(
                        "Terkirim ke ${c.platform?.replaceFirstChar { it.uppercaseChar() } ?: "platform"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                CommentStatus.lewati -> Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        "Dilewati",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                else -> Text(
                    statusLabel(c.status),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun statusLabel(s: CommentStatus): String = when (s) {
    CommentStatus.baru -> "Baru"
    CommentStatus.draf -> "Draf"
    CommentStatus.acc -> "Disetujui"
    CommentStatus.ubah -> "Diubah"
    CommentStatus.lewati -> "Dilewati"
    CommentStatus.terkirim -> "Terkirim"
}

/** "2 jam lalu" dari ISO-8601 (video menampilkan waktu relatif). */
private fun relativeTime(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    val t = parseIso(iso)
    if (t <= 0L) return ""
    val mins = ((System.currentTimeMillis() - t) / 60_000L).coerceAtLeast(0L)
    return when {
        mins < 1L -> "baru saja"
        mins < 60L -> "$mins mnt lalu"
        mins < 60L * 24L -> "${mins / 60} jam lalu"
        else -> "${mins / (60L * 24L)} hari lalu"
    }
}
