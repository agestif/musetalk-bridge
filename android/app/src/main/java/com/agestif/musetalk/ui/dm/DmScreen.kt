package com.agestif.musetalk.ui.dm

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.Member
import com.agestif.musetalk.data.SummaryBuilder
import com.agestif.musetalk.ui.components.AvatarCircle
import com.agestif.musetalk.ui.components.ChatBubble
import com.agestif.musetalk.ui.components.ChatInputBar
import com.agestif.musetalk.ui.components.EmptyState
import com.agestif.musetalk.ui.components.StatusDot
import com.agestif.musetalk.ui.components.lastSeenText
import com.agestif.musetalk.ui.theme.VideoPalette

/**
 * Layar chat pribadi (DM 1-on-1) dengan satu agen. Lihat DM_SPEC.md.
 * Header di dalam layar (bukan TopAppBar): tombol kembali, avatar + nama +
 * status online. Bubble gaya video, input sama seperti ruangan (tanpa "+").
 */
@Composable
fun DmScreen(vm: DmViewModel, peerName: String, onBack: () -> Unit) {
    val state by vm.state.collectAsState()
    val sending by vm.sending.collectAsState()
    var input by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        when (val s = state) {
            is DmUiState.NotConfigured -> {
                DmHeader(peerName, peer = null, onBack = onBack)
                Box(
                    Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        title = "Belum terhubung.",
                        body = "Isi alamat Supabase dan kunci anon di Pengaturan."
                    )
                }
            }
            is DmUiState.Loading -> {
                DmHeader(peerName, peer = null, onBack = onBack)
                Box(
                    Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is DmUiState.Error -> {
                DmHeader(peerName, peer = null, onBack = onBack)
                Box(
                    Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        Modifier.padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Gagal memuat pesan pribadi.", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            s.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            is DmUiState.Content -> {
                DmHeader(peerName, peer = s.peer, onBack = onBack)
                if (!s.error.isNullOrBlank()) {
                    Text(
                        "Peringatan: ${s.error}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                val messages = s.messages
                val listState = rememberLazyListState()
                val atBottom = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ==
                    (messages.size - 1).coerceAtLeast(0)
                LaunchedEffect(messages.size) {
                    if (messages.isNotEmpty() && (atBottom || messages.size <= 1)) {
                        listState.animateScrollToItem(messages.size - 1)
                    }
                }
                if (messages.isEmpty()) {
                    Box(
                        Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(
                            title = "Belum ada pesan pribadi.",
                            body = "Sapa $peerName dulu. Pesan di sini hanya antara kamu dan dia."
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f).fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            ChatBubble(msg, isMine = msg.from == s.myName)
                        }
                    }
                }
                ChatInputBar(
                    value = input,
                    onValueChange = { input = it },
                    onSend = {
                        if (input.isNotBlank() && !sending) {
                            vm.send(input)
                            input = ""
                        }
                    },
                    placeholder = "Tulis pesan pribadi…",
                    showPlus = false,
                    sendEnabled = !sending
                )
            }
        }
    }
}

@Composable
private fun DmHeader(peerName: String, peer: Member?, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = Color.Transparent,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("‹", style = MaterialTheme.typography.headlineLarge)
            }
        }
        AvatarCircle(name = peerName, size = 40.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(peerName, style = MaterialTheme.typography.titleMedium)
            val online = peer?.let { SummaryBuilder.isOnline(it) } ?: false
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(online, size = 8.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    if (peer == null) ""
                    else if (online) "online" else lastSeenText(peer.lastSeen),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (online) VideoPalette.GreenOnline
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
