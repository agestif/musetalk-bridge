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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.DAY_NAMES_ID
import com.agestif.musetalk.ui.components.MuseButtonText
import com.agestif.musetalk.ui.components.MuseChip
import com.agestif.musetalk.ui.components.MuseOutlinedButtonText
import com.agestif.musetalk.ui.components.MuseTextField
import com.agestif.musetalk.ui.components.SectionCard
import com.agestif.musetalk.ui.components.SectionHeader
import com.agestif.musetalk.ui.components.screenBackgroundBrush
import java.util.Calendar

/**
 * Dashboard jadwal seminggu (video: "Seminggu, sekali lihat").
 * Slot kosong langsung kelihatan, supaya Adna tahu mana yang belum terisi.
 * Tampilan: kartu hari bersudut besar, jam dalam pill, chip hari untuk tambah
 * jadwal, tombol pill. Logika tidak berubah.
 */
@Composable
fun ScheduleScreen(vm: ScheduleViewModel) {
    val slots by vm.slots.collectAsState()
    var day by remember { mutableIntStateOf(0) }
    var time by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf("") }
    // Hari ini (0=Senin .. 6=Minggu) untuk penanda visual saja.
    val todayIndex = remember {
        (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
    }

    LazyColumn(
        Modifier.fillMaxSize().background(screenBackgroundBrush()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }
        item {
            SectionHeader("Jadwal", "Seminggu, sekali lihat. Slot kosong langsung kelihatan.")
        }
        items((0..6).toList(), key = { it }) { d ->
            val daySlots = slots.filter { it.day == d }.sortedBy { it.time ?: "" }
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(DAY_NAMES_ID[d], style = MaterialTheme.typography.titleMedium)
                    if (d == todayIndex) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                "Hari ini",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (daySlots.isEmpty()) "Kosong" else "${daySlots.size} jadwal",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (daySlots.isEmpty()) {
                    Text(
                        "Slot kosong.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    for (s in daySlots) {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    s.time ?: "?",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.title ?: "", style = MaterialTheme.typography.bodyMedium)
                                if (!s.channel.isNullOrBlank()) {
                                    Text(
                                        s.channel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            MuseOutlinedButtonText(text = "Hapus", onClick = { vm.deleteSlot(s.id) })
                        }
                    }
                }
            }
        }
        item {
            SectionCard {
                Text("Tambah jadwal", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (d in 0..6) {
                        MuseChip(
                            selected = day == d,
                            onClick = { day = d },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                DAY_NAMES_ID[d].take(3),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                MuseTextField(value = time, onValueChange = { time = it }, label = "Jam (HH:mm)", singleLine = true)
                Spacer(Modifier.height(10.dp))
                MuseTextField(value = title, onValueChange = { title = it }, label = "Judul", singleLine = true)
                Spacer(Modifier.height(10.dp))
                MuseTextField(value = channel, onValueChange = { channel = it }, label = "Channel (opsional)", singleLine = true)
                Spacer(Modifier.height(14.dp))
                MuseButtonText(
                    text = "Tambah",
                    onClick = {
                        vm.addSlot(day, time, title, channel)
                        time = ""; title = ""; channel = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
