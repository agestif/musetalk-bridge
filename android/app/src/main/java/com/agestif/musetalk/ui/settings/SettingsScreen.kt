package com.agestif.musetalk.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.AppTheme
import com.agestif.musetalk.data.SummaryBuilder
import com.agestif.musetalk.ui.components.MiniLabel
import com.agestif.musetalk.ui.components.MuseButtonText
import com.agestif.musetalk.ui.components.MuseTextField
import com.agestif.musetalk.ui.components.SectionCard
import com.agestif.musetalk.ui.components.SectionHeader
import com.agestif.musetalk.ui.components.Stepper
import com.agestif.musetalk.ui.components.ThemePreviewCard
import com.agestif.musetalk.ui.components.ThemeSwatch

/**
 * Layar Pengaturan + setup awal app.
 * Semua yang Adna minta diatur di sini (bukan diputusin saat build):
 * koneksi Supabase, peran agen, isi ringkasan pagi, channel,
 * interval cek komentar, tema.
 * Tampilan JIPLAKAN video: section "Tema & warna" dengan preview mini-chat
 * + swatch kartu mini + centang, kartu section putih bersudut besar,
 * field berisi, tombol pill. Logika tidak berubah.
 */
@Composable
fun SettingsScreen(vm: SettingsViewModel) {
    val settings by vm.settings.collectAsState()
    val saved by vm.saved.collectAsState()

    var url by remember(settings.supabaseUrl) { mutableStateOf(settings.supabaseUrl) }
    var anonKey by remember(settings.anonKey) { mutableStateOf(settings.anonKey) }
    var name by remember(settings.myName) { mutableStateOf(settings.myName) }
    var role by remember(settings.myRole) { mutableStateOf(settings.myRole) }
    var channels by remember(settings.channelsJson) {
        mutableStateOf(parseChannels(settings.channelsJson).joinToString(", "))
    }
    var roles by remember(settings.rolesJson) {
        mutableStateOf(parseRoles(settings.rolesJson).entries.joinToString("\n") { "${it.key}=${it.value}" })
    }
    var interval by remember(settings.commentIntervalHours) { mutableStateOf(settings.commentIntervalHours) }
    var summaryOn by remember(settings.morningSummaryEnabled) { mutableStateOf(settings.morningSummaryEnabled) }
    var sections by remember(settings.morningSummarySections) { mutableStateOf(settings.morningSummarySections) }

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // --- Koneksi Supabase ---
        item {
            SectionCard {
                SectionHeader(
                    "Koneksi Supabase",
                    "Alamat dan kunci anon dari Project Settings > API. Jangan pernah pakai kunci service role."
                )
                Spacer(Modifier.height(12.dp))
                MuseTextField(value = url, onValueChange = { url = it }, label = "Alamat Supabase (https://….supabase.co)")
                Spacer(Modifier.height(10.dp))
                MuseTextField(
                    value = anonKey,
                    onValueChange = { anonKey = it },
                    label = "Kunci Anon",
                    visualTransformation = PasswordVisualTransformation()
                )
                Spacer(Modifier.height(10.dp))
                MuseTextField(value = name, onValueChange = { name = it }, label = "Nama kamu")
                Spacer(Modifier.height(10.dp))
                MuseTextField(value = role, onValueChange = { role = it }, label = "Peran kamu (mis. Owner)")
                Spacer(Modifier.height(14.dp))
                MuseButtonText(
                    text = "Simpan dan Hubungkan",
                    onClick = { vm.saveConnection(url, anonKey, name, role) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (saved) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Tersimpan.",
                        color = MaterialTheme.colorScheme.tertiary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // --- Tema & warna (video) ---
        item {
            SectionCard {
                SectionHeader("Tema & warna", "Langsung kelihatan hasilnya.")
                Spacer(Modifier.height(12.dp))
                ThemePreviewCard()
                Spacer(Modifier.height(14.dp))
                MiniLabel("Pilih Tema")
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (t in AppTheme.entries) {
                        ThemeSwatch(
                            theme = t,
                            label = themeLabel(t),
                            selected = settings.theme == t,
                            onClick = { vm.saveTheme(t) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Warna tema ikut ke semua layar chat, Komentar, Dashboard.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tema aktif: ${themeLabel(settings.theme)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // --- Cek komentar ---
        item {
            SectionCard {
                SectionHeader("Cek komentar", "Agen Muse mengecek komentar baru tiap interval ini.")
                Spacer(Modifier.height(12.dp))
                Stepper(
                    valueText = "Tiap $interval jam",
                    onDecrease = { interval = (interval - 1).coerceAtLeast(1); vm.saveCommentInterval(interval) },
                    onIncrease = { interval = (interval + 1).coerceAtMost(24); vm.saveCommentInterval(interval) }
                )
            }
        }

        // --- Ringkasan pagi ---
        item {
            SectionCard {
                SectionHeader("Ringkasan pagi jam 07.00")
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Aktif", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(checked = summaryOn, onCheckedChange = {
                        summaryOn = it
                        vm.saveMorningSummary(it, sections)
                    })
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Isi ringkasan (pilih yang mau masuk):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                for (sec in SummaryBuilder.Section.entries) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = sec.key in sections,
                            onCheckedChange = { checked ->
                                sections = if (checked) sections + sec.key else sections - sec.key
                                vm.saveMorningSummary(summaryOn, sections)
                            }
                        )
                        Text(sec.label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // --- Channel ---
        item {
            SectionCard {
                SectionHeader("Channel yang dimoderasi", "Pisahkan dengan koma. Channel diatur di sini, bukan hardcode.")
                Spacer(Modifier.height(12.dp))
                MuseTextField(
                    value = channels,
                    onValueChange = { channels = it },
                    label = "mis. the6clips, zona.market7"
                )
                Spacer(Modifier.height(12.dp))
                MuseButtonText(
                    text = "Simpan Channel",
                    onClick = { vm.saveChannels(channels) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // --- Peran agen ---
        item {
            SectionCard {
                SectionHeader("Peran agen (setup awal)", "Satu baris per agen, format Nama=Peran.")
                Spacer(Modifier.height(12.dp))
                MuseTextField(
                    value = roles,
                    onValueChange = { roles = it },
                    label = "mis.\nZoppo=Otak\nBodhi=Builder",
                    minLines = 3,
                    maxLines = 6
                )
                Spacer(Modifier.height(12.dp))
                MuseButtonText(
                    text = "Simpan Peran",
                    onClick = { vm.saveRoles(roles) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

private fun themeLabel(t: AppTheme): String = when (t) {
    AppTheme.LIGHT -> "Terang"
    AppTheme.DARK -> "Gelap"
    AppTheme.BLUE -> "Biru"
    AppTheme.GREEN -> "Hijau"
    AppTheme.PINK -> "Pink"
}

private fun parseChannels(json: String): List<String> {
    return try {
        val trimmed = json.trim().removePrefix("[").removeSuffix("]")
        if (trimmed.isBlank()) emptyList()
        else trimmed.split(",").map { it.trim().removeSurrounding("\"") }.filter { it.isNotEmpty() }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun parseRoles(json: String): Map<String, String> {
    return try {
        val trimmed = json.trim().removePrefix("{").removeSuffix("}")
        if (trimmed.isBlank()) emptyMap()
        else trimmed.split(",").mapNotNull { part ->
            val kv = part.split(":", limit = 2)
            if (kv.size == 2) kv[0].trim().removeSurrounding("\"") to kv[1].trim().removeSurrounding("\"") else null
        }.toMap()
    } catch (_: Exception) {
        emptyMap()
    }
}
