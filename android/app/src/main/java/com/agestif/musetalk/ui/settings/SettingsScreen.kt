package com.agestif.musetalk.ui.settings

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
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.agestif.musetalk.data.AppTheme
import com.agestif.musetalk.data.SummaryBuilder

/**
 * Layar Pengaturan + setup awal app.
 * Semua yang Adna minta diatur di sini (bukan diputusin saat build):
 * koneksi Supabase, peran agen, isi ringkasan pagi, channel,
 * interval cek komentar, tema.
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
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Koneksi Supabase", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
            Text(
                "Alamat dan kunci anon dari Project Settings > API. Jangan pernah pakai kunci service role.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Alamat Supabase (https://….supabase.co)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = anonKey, onValueChange = { anonKey = it }, label = { Text("Kunci Anon") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama kamu") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Peran kamu (mis. Owner)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(4.dp))
            Button(onClick = {
                vm.saveConnection(url, anonKey, name, role)
            }) { Text("Simpan dan Hubungkan") }
            if (saved) {
                Text("Tersimpan.", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Text("Tema", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Row {
                for (t in AppTheme.entries) {
                    OutlinedButton(
                        onClick = { vm.saveTheme(t) },
                        modifier = Modifier.padding(end = 4.dp)
                    ) { Text(themeLabel(t)) }
                }
            }
            Text("Tema aktif: ${themeLabel(settings.theme)}", style = MaterialTheme.typography.bodySmall)
        }
        item {
            Text("Cek komentar", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { interval = (interval - 1).coerceAtLeast(1); vm.saveCommentInterval(interval) }) { Text("−") }
                Spacer(Modifier.width(8.dp))
                Text("Tiap $interval jam", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { interval = (interval + 1).coerceAtMost(24); vm.saveCommentInterval(interval) }) { Text("+") }
            }
            Text("Agen Muse mengecek komentar baru tiap interval ini.", style = MaterialTheme.typography.bodySmall)
        }
        item {
            Text("Ringkasan pagi jam 07.00", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Aktif", modifier = Modifier.weight(1f))
                Switch(checked = summaryOn, onCheckedChange = {
                    summaryOn = it
                    vm.saveMorningSummary(it, sections)
                })
            }
            Text("Isi ringkasan (pilih yang mau masuk):", style = MaterialTheme.typography.bodySmall)
            for (sec in SummaryBuilder.Section.entries) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = sec.key in sections,
                        onCheckedChange = { checked ->
                            sections = if (checked) sections + sec.key else sections - sec.key
                            vm.saveMorningSummary(summaryOn, sections)
                        }
                    )
                    Text(sec.label)
                }
            }
        }
        item {
            Text("Channel yang dimoderasi", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Text("Pisahkan dengan koma. Channel diatur di sini, bukan hardcode.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(
                value = channels,
                onValueChange = { channels = it },
                label = { Text("mis. the6clips, zona.market7") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { vm.saveChannels(channels) }) { Text("Simpan Channel") }
        }
        item {
            Text("Peran agen (setup awal)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Text("Satu baris per agen, format Nama=Peran.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(
                value = roles,
                onValueChange = { roles = it },
                label = { Text("mis.\nZoppo=Otak\nBodhi=Builder") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            Button(onClick = { vm.saveRoles(roles) }) { Text("Simpan Peran") }
            Spacer(Modifier.height(16.dp))
        }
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
