package com.agestif.musetalk.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.DAY_NAMES_ID
import com.agestif.musetalk.data.slotStatusOf
import com.agestif.musetalk.ui.components.MemberDot
import com.agestif.musetalk.ui.components.MuseButtonText
import com.agestif.musetalk.ui.components.MuseChip
import com.agestif.musetalk.ui.components.MuseTextField
import com.agestif.musetalk.ui.components.ScreenTitle
import com.agestif.musetalk.ui.components.SectionCard
import com.agestif.musetalk.ui.theme.VideoPalette
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Dashboard jadwal seminggu (video: "Seminggu, sekali lihat").
 * JIPLAKAN video: grid per channel x 7 hari, sel status berwarna
 * (Tayang hitam, Terjadwal abu, Siap outline, Kosong outline merah,
 * Belum abu muda), tab hari, legenda, banner slot kosong besok.
 * Logika tidak berubah, kecuali tambah field status slot.
 */
@Composable
fun ScheduleScreen(vm: ScheduleViewModel, onAskInRoom: () -> Unit) {
    val slots by vm.slots.collectAsState()
    var focusedDay by remember { mutableIntStateOf(todayIndex()) }
    var formDay by remember { mutableIntStateOf(todayIndex()) }
    var time by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("terjadwal") }

    val today = remember { LocalDate.now() }
    val monday = remember(today) { today.with(DayOfWeek.MONDAY) }
    val sunday = remember(monday) { monday.plusDays(6) }
    val subtitle = "Sen ${monday.dayOfMonth} – Min ${sunday.dayOfMonth} " +
        "${MONTH_SHORT[sunday.monthValue - 1]} · semua channel"

    val channels = remember(slots) {
        slots.map { it.channel?.ifBlank { null } ?: "Tanpa channel" }.distinct().sorted()
    }
    val tomorrowIndex = (todayIndex() + 1) % 7
    val emptyTomorrow = remember(slots) {
        slots.filter { it.day == tomorrowIndex && slotStatusOf(it) == "kosong" }
    }

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(12.dp)) }
        item { ScreenTitle("Jadwal minggu ini", subtitle) }

        // Tab hari (Sen..Min), aktif = pill hitam.
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (d in 0..6) {
                    MuseChip(
                        selected = focusedDay == d,
                        onClick = { focusedDay = d },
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
        }

        if (channels.isEmpty()) {
            item {
                Text(
                    "Belum ada jadwal. Tambah jadwal di bawah, slot kosong langsung kelihatan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // Grid per channel.
            for (ch in channels) {
                val chSlots = slots.filter {
                    (it.channel?.ifBlank { null } ?: "Tanpa channel") == ch
                }
                val times = chSlots.mapNotNull { it.time }.distinct().sorted()
                item(key = "grid-$ch") {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MemberDot(name = ch, size = 9.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(ch, style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.height(8.dp))
                        // Header kolom hari.
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(Modifier.width(48.dp))
                            for (d in 0..6) {
                                Text(
                                    DAY_NAMES_ID[d].take(3),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (d == focusedDay) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        for (t in times) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 3.dp)
                            ) {
                                Text(
                                    t,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(48.dp)
                                )
                                for (d in 0..6) {
                                    val slot = chSlots.firstOrNull { it.day == d && it.time == t }
                                    val st = if (slot == null) "belum" else slotStatusOf(slot)
                                    SlotCell(
                                        status = st,
                                        focused = d == focusedDay,
                                        modifier = Modifier.weight(1f)
                                            .padding(horizontal = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            // Legenda.
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LegendItem("Tayang", MaterialTheme.colorScheme.primary, null)
                    LegendItem("Terjadwal", VideoPalette.SlotScheduled, null)
                    LegendItem(
                        "Siap",
                        MaterialTheme.colorScheme.surface,
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    )
                    LegendItem(
                        "Kosong",
                        Color.Transparent,
                        BorderStroke(1.5.dp, VideoPalette.RedBadge)
                    )
                    LegendItem("Belum", VideoPalette.SlotEmpty, null)
                }
            }
            // Banner slot kosong besok.
            if (emptyTomorrow.isNotEmpty()) {
                val first = emptyTomorrow.first()
                item(key = "empty-banner") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = VideoPalette.RedBannerBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Besok: ${emptyTomorrow.size} slot kosong",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = VideoPalette.RedText
                                )
                                Text(
                                    "${first.channel ?: "Tanpa channel"} · ${first.time ?: ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                onClick = onAskInRoom,
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ) {
                                Text(
                                    "Tanya di room",
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Form tambah jadwal.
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
                            selected = formDay == d,
                            onClick = { formDay = d },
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
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for ((key, label) in STATUS_OPTIONS) {
                        MuseChip(
                            selected = status == key,
                            onClick = { status = key },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                MuseButtonText(
                    text = "Tambah",
                    onClick = {
                        vm.addSlot(formDay, time, title, channel, status)
                        time = ""; title = ""; channel = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Satu sel grid jadwal (video: kotak kecil bersudut, warna = status). */
@Composable
private fun SlotCell(status: String, focused: Boolean, modifier: Modifier = Modifier) {
    val bg: Color
    val border: BorderStroke?
    when (status) {
        "tayang" -> { bg = MaterialTheme.colorScheme.primary; border = null }
        "terjadwal" -> { bg = VideoPalette.SlotScheduled; border = null }
        "siap" -> {
            bg = MaterialTheme.colorScheme.surface
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        }
        "kosong" -> {
            bg = Color.Transparent
            border = BorderStroke(1.5.dp, VideoPalette.RedBadge)
        }
        else -> { bg = VideoPalette.SlotEmpty; border = null } // belum
    }
    val focusBorder = if (focused) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else border
    Surface(
        color = bg,
        border = focusBorder,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier.height(28.dp)
    ) {}
}

@Composable
private fun LegendItem(label: String, bg: Color, border: BorderStroke?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(bg)
                .then(
                    if (border != null) Modifier.border(border, RoundedCornerShape(3.dp))
                    else Modifier
                )
        )
        Spacer(Modifier.width(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Hari ini (0=Senin .. 6=Minggu). */
private fun todayIndex(): Int {
    val dow = LocalDate.now().dayOfWeek.value // MONDAY=1..SUNDAY=7
    return (dow - 1) % 7
}

private val MONTH_SHORT = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

private val STATUS_OPTIONS = listOf(
    "tayang" to "Tayang",
    "terjadwal" to "Terjadwal",
    "siap" to "Siap",
    "kosong" to "Kosong"
)
