package com.agestif.musetalk.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.isoToTime
import com.agestif.musetalk.ui.room.RoomUiState
import com.agestif.musetalk.ui.room.RoomViewModel

/**
 * Cari global di ruangan (video: "Cari apa aja, semua room").
 * Mencari di teks pesan dan nama pengirim. Query-nya sama dengan yang
 * dipakai RoomScreen, jadi hasil konsisten di kedua layar.
 */
@Composable
fun SearchScreen(vm: RoomViewModel) {
    val query by vm.query.collectAsState()
    val state by vm.state.collectAsState()

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { vm.setQuery(it) },
            placeholder = { Text("Cari di ruangan…") },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))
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
                Text("${results.size} hasil untuk \"$query\"", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                LazyColumn {
                    items(results, key = { it.id }) { msg ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Text(
                                "${msg.from ?: "?"}  •  ${isoToTime(msg.ts)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(msg.text ?: "", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                Text("Ketik untuk mencari pesan di ruangan.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
