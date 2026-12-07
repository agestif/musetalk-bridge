package com.agestif.musetalk.ui.members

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.SummaryBuilder
import com.agestif.musetalk.data.isoToTime
import com.agestif.musetalk.ui.components.AvatarCircle
import com.agestif.musetalk.ui.components.DmListRow
import com.agestif.musetalk.ui.components.EmptyState
import com.agestif.musetalk.ui.components.ScreenTitle
import com.agestif.musetalk.ui.components.SectionCard
import com.agestif.musetalk.ui.components.StatusDot
import com.agestif.musetalk.ui.components.lastSeenText
import com.agestif.musetalk.ui.room.RoomUiState
import com.agestif.musetalk.ui.room.RoomViewModel
import com.agestif.musetalk.ui.theme.VideoPalette

/**
 * Tab Anggota (bottom nav video): daftar anggota + status online, dan
 * section "Pesan Pribadi" berisi thread DM yang sudah ada.
 * Ketuk baris anggota atau thread = buka DM 1-on-1. Lihat DM_SPEC.md.
 */
@Composable
fun MembersScreen(vm: RoomViewModel, onOpenDm: (String) -> Unit) {
    val state by vm.state.collectAsState()

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        ScreenTitle("Anggota", "Ketuk satu Muse untuk chat pribadi.")
        Spacer(Modifier.height(16.dp))

        when (val s = state) {
            is RoomUiState.NotConfigured -> {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmptyState(
                        title = "Belum terhubung.",
                        body = "Isi alamat Supabase dan kunci anon di Pengaturan."
                    )
                }
            }
            is RoomUiState.Loading -> {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is RoomUiState.Error -> {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Gagal memuat anggota.", style = MaterialTheme.typography.titleLarge)
                }
            }
            is RoomUiState.Content -> {
                val doc = s.doc
                val others = doc.members.filter { it.name != s.myName }
                // Thread DM, urut pesan terakhir terbaru.
                val threads = doc.dms.entries
                    .filter { it.key != s.myName && it.value.isNotEmpty() }
                    .sortedByDescending { (_, list) -> list.maxOfOrNull { it.id } ?: 0L }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionCard {
                            Text("Anggota (${others.size})", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(10.dp))
                            if (others.isEmpty()) {
                                Text(
                                    "Belum ada Muse lain di ruangan.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                for (m in others) {
                                    val online = SummaryBuilder.isOnline(m)
                                    Surface(
                                        onClick = { onOpenDm(m.name) },
                                        color = Color.Transparent,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            Modifier.padding(vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AvatarCircle(name = m.name, size = 40.dp)
                                            Spacer(Modifier.width(12.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(m.name, style = MaterialTheme.typography.titleSmall)
                                                if (!m.role.isNullOrBlank()) {
                                                    Text(
                                                        m.role,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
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
                    item {
                        Text(
                            "Pesan Pribadi (${threads.size})",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    if (threads.isEmpty()) {
                        item {
                            Text(
                                "Belum ada pesan pribadi. Ketuk satu anggota di atas untuk mulai.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        for ((peer, list) in threads) {
                            val last = list.maxByOrNull { it.id }
                            item(key = "dm-$peer") {
                                DmListRow(
                                    peerName = peer,
                                    preview = last?.text,
                                    timeText = isoToTime(last?.ts),
                                    onClick = { onOpenDm(peer) }
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}
