package com.agestif.musetalk.ui.comments

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.CommentItem
import com.agestif.musetalk.data.CommentStatus

/**
 * Inbox moderasi komentar (satu tempat untuk semua platform).
 * Generik: platform/channel hanya label; nambah platform = data baru,
 * bukan layar baru.
 */
@Composable
fun CommentsScreen(vm: CommentsViewModel) {
    val comments by vm.comments.collectAsState()
    val pending = comments.filter { it.status == CommentStatus.baru || it.status == CommentStatus.draf }
    val done = comments.filter { it.status != CommentStatus.baru && it.status != CommentStatus.draf }

    if (comments.isEmpty()) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Belum ada komentar masuk.", style = MaterialTheme.typography.titleMedium)
            Text(
                "Agen Muse mengecek komentar tiap ${2} jam (bisa diubah di Pengaturan) " +
                    "lalu menaruhnya di sini beserta draf balasan. Kamu tinggal ACC, Ubah, atau Lewati.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Menunggu keputusan (${pending.size})",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        items(pending, key = { it.id }) { c ->
            CommentCard(c, vm, editable = true)
        }
        if (done.isNotEmpty()) {
            item {
                Text(
                    "Sudah diputuskan (${done.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(done, key = { it.id }) { c ->
                CommentCard(c, vm, editable = false)
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun CommentCard(c: CommentItem, vm: CommentsViewModel, editable: Boolean) {
    var draft by remember(c.id, c.draft) { mutableStateOf(c.draft ?: "") }
    var editing by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp)
    ) {
        Row {
            Text(
                "[${c.platform ?: "?"} / ${c.channel ?: "?"}]",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(8.dp))
            Text(c.author ?: "?", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.weight(1f))
            Text(statusLabel(c.status), style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(4.dp))
        Text(c.text ?: "", style = MaterialTheme.typography.bodyMedium)
        if (!c.url.isNullOrBlank()) {
            Text(c.url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (!c.draft.isNullOrBlank() || editing) {
            Spacer(Modifier.height(8.dp))
            Text("Draf balasan:", style = MaterialTheme.typography.labelMedium)
            if (editing) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )
                Row(Modifier.padding(top = 8.dp)) {
                    Button(onClick = {
                        vm.approveEdited(c.id, draft)
                        editing = false
                    }) { Text("Simpan & ACC") }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { editing = false; draft = c.draft ?: "" }) { Text("Batal") }
                }
            } else {
                Text(c.draft ?: "", style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (editable) {
            Spacer(Modifier.height(8.dp))
            Row {
                Button(onClick = { vm.approve(c.id) }) { Text("ACC") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { editing = true }) { Text("Ubah") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { vm.skip(c.id) }) { Text("Lewati") }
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
