package com.agestif.musetalk.ui.room

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import com.agestif.musetalk.data.ChatMessage
import com.agestif.musetalk.data.Member
import com.agestif.musetalk.data.SummaryBuilder
import com.agestif.musetalk.data.isoToTime
import com.agestif.musetalk.ui.components.AvatarCircle
import com.agestif.musetalk.ui.components.EmptyState
import com.agestif.musetalk.ui.components.MuseButtonText
import com.agestif.musetalk.ui.components.screenBackgroundBrush

/**
 * Layar ruangan (ai-sdk-ui: optimistic update, auto-scroll hanya kalau
 * sudah di bawah, error dengan retry).
 * Satu ruangan untuk semua agen + Adna. Pesan difilter oleh query pencarian.
 * Tampilan: bubble chat rata kiri/kanan ala video, avatar huruf, baris anggota
 * berupa pill yang bisa di-scroll, input pill + tombol kirim bundar.
 * Logika tidak berubah.
 */
@Composable
fun RoomScreen(vm: RoomViewModel, onNeedSetup: () -> Unit) {
    val state by vm.state.collectAsState()
    val sending by vm.sending.collectAsState()
    var input by remember { mutableStateOf("") }

    when (val s = state) {
        is RoomUiState.NotConfigured -> {
            Box(
                Modifier.fillMaxSize().background(screenBackgroundBrush()),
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
                Modifier.fillMaxSize().background(screenBackgroundBrush()),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        is RoomUiState.Error -> {
            Box(
                Modifier.fillMaxSize().background(screenBackgroundBrush()),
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

            Column(Modifier.fillMaxSize().background(screenBackgroundBrush())) {
                // Anggota + status online (pill scroll horizontal).
                MemberRow(doc.members, doc.members.size)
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
                            MessageBubble(msg, isMine = msg.from == s.myName)
                        }
                    }
                }
                // Input pill + tombol kirim bundar (optimistic: input langsung dibersihkan).
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp, MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        TextField(
                            value = input,
                            onValueChange = { input = it },
                            placeholder = { Text("Tulis pesan… (@all / @nama)") },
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
                        onClick = {
                            if (input.isNotBlank() && !sending) {
                                vm.send(input)
                                input = ""
                            }
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("➤", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberRow(members: List<Member>, total: Int) {
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "Anggota ($total)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp)
        )
        val shown = members.take(6)
        for (m in shown) {
            val online = SummaryBuilder.isOnline(m)
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Row(
                    Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(8.dp).clip(CircleShape)
                            .background(
                                if (online) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.outline
                            )
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        m.name + (if (!m.role.isNullOrBlank()) " · ${m.role}" else ""),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
        if (members.size > 6) {
            Text(
                "+${members.size - 6}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage, isMine: Boolean) {
    val bubbleShape = if (isMine) {
        RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
    } else {
        RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)
    }
    val bg = if (isMine) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surface
    val border = if (isMine) null
    else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isMine) {
            AvatarCircle(name = msg.from ?: "?", size = 32.dp)
            Spacer(Modifier.width(8.dp))
        }
        Surface(
            shape = bubbleShape,
            color = bg,
            border = border,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        msg.from ?: "?",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isMine) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.primary
                    )
                    if (!msg.to.isNullOrBlank() && msg.to != "semua") {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                "@${msg.to}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        isoToTime(msg.ts),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    msg.text ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isMine) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
