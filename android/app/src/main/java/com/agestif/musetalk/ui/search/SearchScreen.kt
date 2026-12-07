package com.agestif.musetalk.ui.search

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.isoToTime
import com.agestif.musetalk.ui.components.AvatarCircle
import com.agestif.musetalk.ui.components.EmptyState
import com.agestif.musetalk.ui.components.HighlightText
import com.agestif.musetalk.ui.components.MuseChip
import com.agestif.musetalk.ui.components.SectionCard
import com.agestif.musetalk.ui.room.RoomUiState
import com.agestif.musetalk.ui.room.RoomViewModel

/**
 * Cari global di ruangan (video: "Cari apa aja, semua room").
 * Mencari di teks pesan dan nama pengirim. Query-nya sama dengan yang
 * dipakai RoomScreen, jadi hasil konsisten di kedua layar.
 * Tampilan JIPLAKAN video: panah kembali + field pill abu, chips filter
 * (aktif = pill hitam), hasil dengan highlight kuning pada kata cocok.
 * Model hanya punya pesan (tanpa file/link), jadi chips yang tampil hanya
 * "Semua" dan "Pesan" (lihat VIDEO_DESIGN_SPEC.md). Logika tidak berubah.
 */
@Composable
fun SearchScreen(vm: RoomViewModel, onBack: () -> Unit) {
    val query by vm.query.collectAsState()
    val state by vm.state.collectAsState()
    var filter by remember { mutableStateOf("semua") }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        // Header: kembali + field pill abu.
        Row(verticalAlignment = Alignment.CenterVertically) {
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
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.weight(1f)
            ) {
                TextField(
                    value = query,
                    onValueChange = { vm.setQuery(it) },
                    placeholder = { Text("⌕  Cari di ruangan…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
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
        }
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    MuseChip(selected = filter == "semua", onClick = { filter = "semua" }) {
                        Text("Semua ${results.size}", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.width(8.dp))
                    MuseChip(selected = filter == "pesan", onClick = { filter = "pesan" }) {
                        Text("Pesan ${results.size}", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "hasil untuk \"$query\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (results.isEmpty()) {
                    EmptyState(
                        title = "Tidak ada hasil.",
                        body = "Tidak ada pesan yang cocok dengan \"$query\".",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
                    ) {
                        items(results, key = { it.id }) { msg ->
                            SectionCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AvatarCircle(name = msg.from ?: "?", size = 36.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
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
                                        Text(
                                            "Pesan",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        HighlightText(
                                            msg.text ?: "",
                                            query,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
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
