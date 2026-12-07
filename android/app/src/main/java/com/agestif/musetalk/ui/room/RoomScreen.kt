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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.ChatMessage
import com.agestif.musetalk.data.Member
import com.agestif.musetalk.data.SummaryBuilder
import com.agestif.musetalk.data.isoToTime

/**
 * Layar ruangan (ai-sdk-ui: optimistic update, auto-scroll hanya kalau
 * sudah di bawah, error dengan retry).
 * Satu ruangan untuk semua agen + Adna. Pesan difilter oleh query pencarian.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomScreen(vm: RoomViewModel, onNeedSetup: () -> Unit) {
    val state by vm.state.collectAsState()
    val sending by vm.sending.collectAsState()
    var input by remember { mutableStateOf("") }

    when (val s = state) {
        is RoomUiState.NotConfigured -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Belum terhubung.", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Isi alamat Supabase dan kunci anon di Pengaturan.")
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onNeedSetup) { Text("Buka Pengaturan") }
                }
            }
        }
        is RoomUiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is RoomUiState.Error -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Gagal: ${s.message}")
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

            Column(Modifier.fillMaxSize()) {
                // Anggota + status online.
                MemberRow(doc.members, doc.members.size, vm)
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
                        Text(if (query.isBlank()) "Belum ada pesan. Sapa ruangan dulu." else "Tidak ada hasil untuk \"$query\".")
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            MessageBubble(msg, isMine = msg.from == s.myName)
                        }
                    }
                }
                // Input + kirim (optimistic: input langsung dibersihkan).
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text("Tulis pesan… (@all / @nama)") },
                        modifier = Modifier.weight(1f),
                        singleLine = false,
                        maxLines = 4
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            vm.send(input)
                            input = ""
                        },
                        enabled = input.isNotBlank() && !sending
                    ) { Text("Kirim") }
                }
            }
        }
    }
}

@Composable
private fun MemberRow(members: List<Member>, total: Int, vm: RoomViewModel) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Anggota ($total): ", style = MaterialTheme.typography.bodyMedium)
        val shown = members.take(6)
        for (m in shown) {
            val online = SummaryBuilder.isOnline(m)
            Box(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(8.dp).clip(CircleShape)
                            .background(
                                if (online) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.outline
                            )
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        m.name + (if (!m.role.isNullOrBlank()) " (${m.role})" else ""),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        if (members.size > 6) Text("+${members.size - 6}", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage, isMine: Boolean) {
    val bg = if (isMine) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surfaceVariant
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                msg.from ?: "?",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            if (!msg.to.isNullOrBlank() && msg.to != "semua") {
                Spacer(Modifier.width(6.dp))
                Text(
                    "@${msg.to}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                isoToTime(msg.ts),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(msg.text ?: "", style = MaterialTheme.typography.bodyMedium)
    }
}
