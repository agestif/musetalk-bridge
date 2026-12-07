package com.agestif.musetalk.ui.schedule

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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.DAY_NAMES_ID

/**
 * Dashboard jadwal seminggu (video: "Seminggu, sekali lihat").
 * Slot kosong langsung kelihatan, supaya Adna tahu mana yang belum terisi.
 */
@Composable
fun ScheduleScreen(vm: ScheduleViewModel) {
    val slots by vm.slots.collectAsState()
    var day by remember { mutableIntStateOf(0) }
    var time by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf("") }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Jadwal minggu ini",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        items((0..6).toList(), key = { it }) { d ->
            val daySlots = slots.filter { it.day == d }.sortedBy { it.time ?: "" }
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp)
            ) {
                Text(DAY_NAMES_ID[d], style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                if (daySlots.isEmpty()) {
                    Text("Slot kosong.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    for (s in daySlots) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text("${s.time ?: "?"}  ${s.title ?: ""}${if (!s.channel.isNullOrBlank()) " [${s.channel}]" else ""}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            OutlinedButton(onClick = { vm.deleteSlot(s.id) }) { Text("Hapus") }
                        }
                    }
                }
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp)
            ) {
                Text("Tambah jadwal", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row {
                    for (d in 0..6) {
                        OutlinedButton(
                            onClick = { day = d },
                            modifier = Modifier.padding(end = 4.dp)
                        ) { Text(DAY_NAMES_ID[d].take(3)) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Jam (HH:mm)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = channel, onValueChange = { channel = it }, label = { Text("Channel (opsional)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    vm.addSlot(day, time, title, channel)
                    time = ""; title = ""; channel = ""
                }) { Text("Tambah") }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
