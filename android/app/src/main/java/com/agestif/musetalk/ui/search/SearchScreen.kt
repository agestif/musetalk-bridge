package com.agestif.musetalk.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.isoToTime
import com.agestif.musetalk.ui.components.AvatarCircle
import com.agestif.musetalk.ui.components.EmptyState
import com.agestif.musetalk.ui.components.MuseTextField
import com.agestif.musetalk.ui.components.SectionCard
import com.agestif.musetalk.ui.components.SectionHeader
import com.agestif.musetalk.ui.components.screenBackgroundBrush
import com.agestif.musetalk.ui.room.RoomUiState
import com.agestif.musetalk.ui.room.RoomViewModel

/**
 * Cari global di ruangan (video: "Cari apa aja, semua room").
 * Mencari di teks pesan dan nama pengirim. Query-nya sama dengan yang
 * dipakai RoomScreen, jadi hasil konsisten di kedua layar.
 * Tampilan: field pill, hasil dalam kartu, avatar huruf. Logika tidak berubah.
 */
@Composable
fun SearchScreen(vm: RoomViewModel) {
    val query by vm.query.collectAsState()
    val state by vm.state.collectAsState()

    Column(
        Modifier.fillMaxSize().background(screenBackgroundBrush()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        SectionHeader("Cari", "Cari pesan dan pengirim di ruangan.")
        Spacer(Modifier.height(12.dp))
        MuseTextField(
            value = query,
            onValueChange = { vm.setQuery(it) },
            placeholder = "Cari di ruangan…",
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        if (state is RoomUiState.Content) {
            val doc = (state as RoomUiState.Content).doc
            val results = if (query.isBlank()) {
                emptyList()
            } else {
                doc.messages.filter {
                    (it.text ?: "").contains(query, ignoreCase = true) ||
                        (it.from ?: "").contains(query, ignoreCase = true)
                }
            }
            if (query.isNotBlank()) {
                Text(
                    "${results.size} hasil untuk \"$query\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
                ) {
                    items(results, key = { it.id }) { msg ->
                        SectionCard {
                            androidx.compose.foundation.layout.Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarCircle(name = msg.from ?: "?", size = 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    androidx.compose.foundation.layout.Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            msg.from ?: "?",
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier.weight(1f)
                                        )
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
                        }
                    }
                }
            } else {
                EmptyState(
                    title = "Cari apa aja.",
                    body = "Ketik untuk mencari pesan di ruangan.",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
