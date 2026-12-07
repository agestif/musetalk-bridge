package com.agestif.musetalk.ui.room

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.ui.components.AvatarCircle
import com.agestif.musetalk.ui.components.ChatBubble
import com.agestif.musetalk.ui.components.ChatInputBar
import com.agestif.musetalk.ui.components.EmptyState
import com.agestif.musetalk.ui.components.MuseButtonText
import com.agestif.musetalk.ui.components.StatusMuseCard

/**
 * Layar ruangan (ai-sdk-ui: optimistic update, auto-scroll hanya kalau
 * sudah di bawah, error dengan retry).
 * Satu ruangan untuk semua agen + Adna. Pesan difilter oleh query pencarian.
 * Tampilan JIPLAKAN video: panel "Status Muse" (ketuk anggota = buka DM),
 * bubble chat putih/abu ala video, @mention highlight kuning di teks,
 * mention picker saat mengetik "@", input pill + tombol kirim bundar hitam.
 * Logika tidak berubah.
 */
@Composable
fun RoomScreen(vm: RoomViewModel, onNeedSetup: () -> Unit, onOpenDm: (String) -> Unit) {
    val state by vm.state.collectAsState()
    val sending by vm.sending.collectAsState()
    var input by remember { mutableStateOf("") }

    when (val s = state) {
        is RoomUiState.NotConfigured -> {
            Box(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    Modifier.padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    EmptyState(
                        title = "Belum terhubung.",
                        body = "Isi alamat Supabase dan kunci anon di Pengaturan."
                    )
                    Spacer(Modifier.height(20.dp))
                    MuseButtonText(text = "Buka Pengaturan", onClick = onNeedSetup)
                }
            }
        }
        is RoomUiState.Loading -> {
            Box(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        is RoomUiState.Error -> {
            Box(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    Modifier.padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Gagal memuat ruangan.", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        s.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        is RoomUiState.Content -> {
            val doc = s.doc
            val query = s.query
            val messages = if (query.isBlank()) {
                doc.messages.filter { it.kind == "chat" || it.kind.isNullOrBlank() }
            } else {
                doc.messages.filter {
                    (it.text ?: "").contains(query, ignoreCase = true) ||
                        (it.from ?: "").contains(query, ignoreCase = true)
                }
            }
            val listState = rememberLazyListState()
            // Auto-scroll ke bawah hanya kalau user sudah di bawah (ai-sdk-ui).
            val atBottom = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ==
                (messages.size - 1).coerceAtLeast(0)
            LaunchedEffect(messages.size) {
                if (messages.isNotEmpty() && (atBottom || messages.size <= 1)) {
                    listState.animateScrollToItem(messages.size - 1)
                }
            }

            // Mention picker: "@xxx" di ujung input -> daftar @all + anggota cocok.
            val mentionMatch = Regex("@([A-Za-z0-9_\\-.]*)$").find(input)
            val fragment = mentionMatch?.groupValues?.getOrNull(1) ?: ""
            val others = doc.members.filter { it.name != s.myName }
            val candidates = remember(fragment, others) {
                val all = listOf("@all") + others.map { "@${it.name}" }
                if (fragment.isBlank()) all
                else all.filter { it.contains(fragment, ignoreCase = true) }
            }

            Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                // Panel Status Muse ala video (ketuk anggota = buka DM).
                StatusMuseCard(
                    members = doc.members,
                    myName = s.myName,
                    onMemberClick = onOpenDm,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                if (!s.error.isNullOrBlank()) {
                    Text(
                        "Peringatan: ${s.error}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                if (messages.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        EmptyState(
                            title = if (query.isBlank()) "Belum ada pesan." else "Tidak ada hasil.",
                            body = if (query.isBlank()) "Sapa ruangan dulu. Pakai @all untuk semua Muse, @nama untuk satu Muse."
                            else "Tidak ada hasil untuk \"$query\"."
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            ChatBubble(msg, isMine = msg.from == s.myName)
                        }
                    }
                }
                // Kartu mention picker di atas input bar.
                if (mentionMatch != null && candidates.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Column(Modifier.padding(vertical = 8.dp)) {
                            for (c in candidates.take(5)) {
                                val member = others.firstOrNull { "@${it.name}" == c }
                                Surface(
                                    onClick = {
                                        val prefix = input.substring(0, mentionMatch.range.first)
                                        input = prefix + c + " "
                                    },
                                    color = Color.Transparent,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (c == "@all") {
                                            Box(
                                                Modifier.size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    "@",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        } else {
                                            AvatarCircle(name = c.removePrefix("@"), size = 32.dp)
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Text(c, style = MaterialTheme.typography.titleSmall)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            if (c == "@all") "semua anggota"
                                            else member?.role?.ifBlank { null } ?: "Anggota",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                // Input pill + tombol kirim bundar (optimistic: input langsung dibersihkan).
                ChatInputBar(
                    value = input,
                    onValueChange = { input = it },
                    onSend = {
                        if (input.isNotBlank() && !sending) {
                            vm.send(input)
                            input = ""
                        }
                    },
                    placeholder = "Ketik pesan… (@all / @nama)",
                    onPlusClick = { input += "@" },
                    sendEnabled = !sending
                )
            }
        }
    }
}
